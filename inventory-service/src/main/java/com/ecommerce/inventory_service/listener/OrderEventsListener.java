package com.ecommerce.inventory_service.listener;

import com.ecommerce.inventory_service.event.OrderPlacedEvent;
import com.ecommerce.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventsListener {

    private final InventoryService inventoryService;

    /**
     * Spring arranca un proceso en segundo plano (un hilo), el cual mantiene una conexion abierta con RabbitMQ (con la cola inventory-queue),
     * pendiente si llega un mensaje para ejecutar la funcion handleOrderPlacedEvent
     *
     * Con este log: log.info("Listener Thread ID {}", Thread.currentThread().threadId());
     * se comprueba que el Id del hilo de ejecucion es diferente para la aplicacion de spring (clase InventoryServiceApplication)
     * y el listener (incluso en multiples ejecuciones del listener, se imprime el mismo Thread ID diferente del hilo principal)
     */
    @RabbitListener(queues = "inventory-queue")
    public void handleOrderPlacedEvent(OrderPlacedEvent orderPlacedEvent) {
        log.info("Listener Thread ID {}", Thread.currentThread().threadId());
        log.info("Order Placed Event received {}", orderPlacedEvent.orderNumber());
        orderPlacedEvent.items().forEach(item -> {
            try {
                inventoryService.reduceStock(item.sku(), item.quantity());
                log.info("Stock reduced {}: {}", item.sku(), item.quantity());
            } catch (Exception e) {
                log.error("Error al descontar stock para SKU {}: {}", item.sku(), e.getMessage());
            }
        });
    }
}
