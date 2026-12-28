package com.ecommerce.order_service.service.impl;

import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.event.OrderPlacedEvent;
import com.ecommerce.order_service.exception.ResourceNotFoundException;
import com.ecommerce.order_service.mapper.OrderMapper;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderLineItems;
import com.ecommerce.order_service.model.OrderStatus;
import com.ecommerce.order_service.repository.OrderRepository;
import com.ecommerce.order_service.service.OrderService;
import com.ecommerce.order_service.service.OutboxService;
import com.ecommerce.order_service.service.client.InventoryClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
@RefreshScope
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    // Usando WebClient
    // private final WebClient.Builder webClientBuilder;
    private final InventoryClient inventoryClient; // Ya NO se utiliza, antes de integrar rabbit mq, se utilizaba para consumir directamente el ms inventory-service
    private final RabbitTemplate rabbitTemplate;
    private final OutboxService outboxService;

    @Value("${orders.enabled:true}")
    private boolean ordersEnabled;

    /**
     * Latest implementation.
     * Aqui integracion con rabbit mq.
     */
    @Override
    @Transactional
    public OrderResponse setOrder(OrderRequest orderRequest, String userId) {
        if (!ordersEnabled) {
            log.warn("Order rejected: Order service is disabled");
            throw new RuntimeException("Order service is disabled");
        }
        log.info("Colocando nueva orden...");

        // Mapeo manual de items para asegurar la lista
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDtoList()
                .stream()
                .map(orderMapper::toOrderLineItems)
                .toList();

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setOrderLineItemsList(orderLineItems);
        order.setStatus(OrderStatus.PLACED);

        // Guardamos y capturamos la entidad persistida
        Order savedOrder = orderRepository.save(order);
        log.info("Orden guardada con éxito. ID: {}", savedOrder.getId());

        List<OrderPlacedEvent.OrderItemEvent> orderItems = order.getOrderLineItemsList().stream().map(
                item -> new OrderPlacedEvent.OrderItemEvent(item.getSku(), item.getPrice(), item.getQuantity())
        ).toList();

        var orderEvent = new OrderPlacedEvent(savedOrder.getOrderNumber(), orderRequest.getEmail(), orderItems);

        // El exchange debe ser el mismo definido en RabbitMQConfig.EXCHANGE_NAME
        // Aca se envia el mensaje (atributo orderEvent) al exchange order-events con la routingKey: order.placed
        // NO SE envia directo a una cola, rabbit se encarga de eso a traves del exchange
        boolean sentToRabbit = false;
        try {
            rabbitTemplate.convertAndSend("order-events", "order.placed", orderEvent);
            sentToRabbit = true;
        } catch (AmqpException e) {
            log.error("RabbitMQ caido {}", e.getMessage());
        }

        outboxService.saveOrderPlacedEvent(orderEvent, sentToRabbit);

        log.info("Evento enviado a RabbitMQ: {}", orderEvent.orderNumber());

        return orderMapper.toOrderResponse(savedOrder);
    }

    /**
     * El metodo de fallback del circuit breaker debe tener la misma firma que le metodo original, con el parametro adicional y final: Throwable
     */
    public CompletableFuture<OrderResponse> fallbackMethod(OrderRequest orderRequest, String userId, Throwable throwable) {
        log.error("Fallback Order Request Error", throwable);

        throw new RuntimeException("El servicio de inventario no responde. Por favor intente mas tarde.");
    }

    /**
     * El uso de la estrategia timeout (TimeLimiter) requiere que el metodo sea asincrono, por eso se agrega CompletableFuture en el tipo que retorna el metodo. Al ser
     * asincrono, resilience4j puede detener la ejecucion de un hilo que no es el principal (CompletableFuture.supplyAsync usa un hilo aparte del principal, el hilo que usa
     * por defecto lo toma del pool: ForkJoinPool.commonPool() (este crea o reutiliza hilos de acuerdo a la carga) a menos que se especifique un Executor (segundo parametro de supplyAsync)).
     * El fallback tambien requiere la misma firma.

     * NOTA: TimeLimiter funciona en un stack asincrono como Spring Webflux, en este repo se utiliza Spring MVC + Tomcat (stack sincrono)
     * por lo tanto se lanza la excepcion en la linea 106 para desencadenar el timeout.
     *
     * El Time Limiter cancela la espera del lado del cliente, pero NO mata el hilo del servidor. (Inventory sigue su ejecucion normal)
     */
    @Override
    @Transactional
    @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackMethod")
    @Retry(name = "inventory")
    @TimeLimiter(name = "inventory")
    public CompletableFuture<OrderResponse> placeOrder(OrderRequest orderRequest, String userId) {
        long startTime = System.currentTimeMillis();
        return CompletableFuture.supplyAsync(() -> {
            if (!ordersEnabled) {
                log.warn("Order rejected: Order service is disabled");
                throw new RuntimeException("Order service is disabled");
            }
            log.info("Colocando nueva orden...");

            for (var item : orderRequest.getOrderLineItemsDtoList()) {
                String sku = item.getSku();
                Integer quantity = item.getQuantity();
                try {
                    // Usando WebClient
                /*webClientBuilder.build().put()
                        .uri("http://localhost:8082/api/v1/inventory/reduce/" + sku,
                                uriBuilder -> uriBuilder.queryParam("quantity", quantity).build())
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();*/

                    // Usando Http Interfaces
                    inventoryClient.reduceStock(sku, quantity);
                } catch (Exception e) {
                    log.error("Error al reducir el stock para el producto {}: {}", sku, e.getMessage());
                    throw new IllegalArgumentException("No se pudo procesar la orden del producto: Stock insuficiente o error de inventario");
                }
            }

            // Mapeo manual de items para asegurar la lista
            List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDtoList()
                    .stream()
                    .map(orderMapper::toOrderLineItems)
                    .toList();

            Order order = new Order();
            order.setUserId(userId);
            order.setOrderNumber(UUID.randomUUID().toString());
            order.setOrderLineItemsList(orderLineItems);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            if (duration > 3000) { // mas de 3 segundos, esto para cortar la ejecucion del hilo
                /**
                 * Aca se controla el Timeout desde el servicio Order, por lo tanto se controla que la transaccion,
                 * en este caso el guardado en base de datos del servicio Order, no se realice cuando el servicio inventory
                 * tarde mas de 3 segundos en responder

                 * Al realizar una llamada sincrona al servicio de inventario, este no se entera de que la transaccion en el servicio
                 * Order se cancelo por la tardancia de Inventory ademas de que el pedido finalmente no se realizo (no se guardo)
                 * por lo tanto Inventory NO deberia descontar el stock para que no haya una inconsistencia, si lo hace porque
                 * la peticion se hizo, solo que el servicio Order, en este ejemplo, tiene una regla de negocio que espera hasta maximo
                 * 3 segundos por la respuesta (caso hipotetico).

                 * Este es un inconveniente en un sistema distribuido sincrono, para solucionarlo se puede usar una arquitectura orientada a
                 * eventos, con uso de rabbitMQ por ejemplo, en esta se tendra un coordinador de eventos como ORDER_PLACED ORDER_REJECTED
                 * INVENTORY_REDUCE_STOCK
                 *
                 *
                 */
                log.warn("Timeout detectado internamente ({} ms). Abortando guardado en BD.", duration);
                throw new RuntimeException("Timeout excedido - Rollback manual");
            }

            // Guardamos y capturamos la entidad persistida
            Order savedOrder = orderRepository.save(order);
            log.info("Orden guardada con éxito. ID: {}", savedOrder.getId());

            return orderMapper.toOrderResponse(savedOrder);
        });
    }

    public OrderResponse fallbackMethodNoAsync(OrderRequest orderRequest, String userId, Throwable throwable) {
        log.error("Fallback Order Request Error", throwable);

        throw new RuntimeException("El servicio de inventario no responde. Por favor intente mas tarde.");
    }

    /**
     * Se creo para no eliminar el metodo placeOrder usado como documentacion del uso Time Limiter (Timeout pattern)
     */
    @Override
    @Transactional
    @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackMethodNoAsync")
    @Retry(name = "inventory")
    public OrderResponse createOrder(OrderRequest orderRequest, String userId) {
        if (!ordersEnabled) {
            log.warn("Order rejected: Order service is disabled");
            throw new RuntimeException("Order service is disabled");
        }
        log.info("Colocando nueva orden...");

        for (var item : orderRequest.getOrderLineItemsDtoList()) {
            String sku = item.getSku();
            Integer quantity = item.getQuantity();
            try {
                // Usando WebClient
                /*webClientBuilder.build().put()
                        .uri("http://localhost:8082/api/v1/inventory/reduce/" + sku,
                                uriBuilder -> uriBuilder.queryParam("quantity", quantity).build())
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();*/

                // Usando Http Interfaces
                inventoryClient.reduceStock(sku, quantity);
            } catch (Exception e) {
                log.error("Error al reducir el stock para el producto {}: {}", sku, e.getMessage());
                throw new IllegalArgumentException("No se pudo procesar la orden del producto: Stock insuficiente o error de inventario");
            }
        }

        // Mapeo manual de items para asegurar la lista
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDtoList()
                .stream()
                .map(orderMapper::toOrderLineItems)
                .toList();

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setOrderLineItemsList(orderLineItems);

        // Guardamos y capturamos la entidad persistida
        Order savedOrder = orderRepository.save(order);
        log.info("Orden guardada con éxito. ID: {}", savedOrder.getId());

        return orderMapper.toOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(String userId, boolean isAdmin) {
        List<Order> orders;

        if (isAdmin) {
            orders = orderRepository.findAll();
        } else {
            orders = orderRepository.findByUserId(userId);
        }

        return orders.stream().map(orderMapper::toOrderResponse).toList();
    }

    /*
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }
    */

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", "id", id));
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Orden", "id", id);
        }
        orderRepository.deleteById(id);
        log.info("Orden eliminada. ID: {}", id);
    }

    @Override
    @Transactional
    public void updateOrderStatus(String orderNumber, OrderStatus orderStatus) {
        log.info("Order status update requested. {}: {}", orderNumber, orderStatus);
        orderRepository.findByOrderNumber(orderNumber).ifPresentOrElse(
                (order) -> {
                    order.setStatus(orderStatus);
                    orderRepository.save(order);
                    log.info("Orden actualizado. ID: {}", orderNumber);
                },
                () -> {
                    log.error("No se pudo actualizar el orden del producto: {}", orderNumber);
                }
        );
    }
}
