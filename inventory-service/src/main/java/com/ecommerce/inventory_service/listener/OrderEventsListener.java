package com.ecommerce.inventory_service.listener;

import com.ecommerce.inventory_service.event.OrderCancelledEvent;
import com.ecommerce.inventory_service.event.OrderConfirmedEvent;
import com.ecommerce.inventory_service.event.OrderPlacedEvent;
import com.ecommerce.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventsListener {

    private final InventoryService inventoryService;
    private final RabbitTemplate rabbitTemplate;

    /**
     * Spring arranca un proceso en segundo plano (un hilo), el cual mantiene una conexion abierta con RabbitMQ (con la cola inventory-queue),
     * pendiente si llega un mensaje para ejecutar la funcion handleOrderPlacedEvent
     * <p>
     * Con este log: log.info("Listener Thread ID {}", Thread.currentThread().threadId());
     * se comprueba que el Id del hilo de ejecucion es diferente para la aplicacion de spring (clase InventoryServiceApplication)
     * y el listener (incluso en multiples ejecuciones del listener, se imprime el mismo Thread ID diferente del hilo principal)
     */
    @RabbitListener(queues = "inventory-queue")
    public void handleOrderPlacedEvent(OrderPlacedEvent orderPlacedEvent) {
        log.info("Listener Thread ID {}", Thread.currentThread().threadId());
        log.info("Order Placed Event received {}", orderPlacedEvent.orderNumber());
        try {
            boolean allProductsInStock = orderPlacedEvent.items().stream().allMatch(item ->
                    inventoryService.isInStock(item.sku(), item.quantity()));
            if (!allProductsInStock) {
                this.cancelOrder(orderPlacedEvent, "Stock insuficiente en uno o más productos");
                return;
            }

            orderPlacedEvent.items().forEach(item -> {
                inventoryService.reduceStock(item.sku(), item.quantity());
            });

            OrderConfirmedEvent confirmedEvent = new OrderConfirmedEvent(orderPlacedEvent.orderNumber(), orderPlacedEvent.email());

            rabbitTemplate.convertAndSend("order-events", "order.confirmed",  confirmedEvent);

            log.info("Stock reduced for order: {}", orderPlacedEvent.orderNumber());
        } catch (Exception e) {
            log.error("Error inesperado: {}", e.getMessage());
            this.cancelOrder(orderPlacedEvent, "Error técnico en el procesamiento de inventario");
        }
    }

    private void cancelOrder(OrderPlacedEvent orderPlacedEvent, String reason) {
        OrderCancelledEvent cancelledEvent = new OrderCancelledEvent(orderPlacedEvent.orderNumber(), orderPlacedEvent.email(), reason);

        rabbitTemplate.convertAndSend("order-events", "order.cancelled", cancelledEvent);
    }
}
