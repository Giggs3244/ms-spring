package com.ecommerce.order_service.event;

import java.util.List;

/**
 * Los record son inmmutables. Perfectos para eventos.
 * Este caso se conoce como Nested Records.
 * El record OrderItemEvent no existe por si solo, no existe fuera de OrderPlacedEvent (no es reutilizable). Entonces OrderItemEvent tiene una relacion
 * fuerte con el padre. Es una relacion de Composicion.
 * Conseguimos alta cohesion y atomicidad. En un unico archivo se tiene la definicion del esquema.
 * Quien tenga el evento tiene la estructura completa.
 */
public record OrderPlacedEvent(String orderNumber, String email, List<OrderItemEvent> items) {
    public record OrderItemEvent(String sku, String price, Integer quantity) {}

    /**
     * Ejemplo uso de records
     */
    static void main(String[] args) {
        var item1 = new OrderItemEvent("sku", "price", 1); // o OrderPlacedEvent.OrderItemEvent
        var item2 = new OrderPlacedEvent.OrderItemEvent("sku", "price", 2);

        var evento = new OrderPlacedEvent("123", "email@correo.com", List.of(item1, item2));

        System.out.println(evento);

        for (OrderItemEvent item : evento.items) {
            System.out.println(item);
        }
    }
}
