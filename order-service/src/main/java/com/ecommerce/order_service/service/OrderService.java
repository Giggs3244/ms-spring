package com.ecommerce.order_service.service;

import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.model.OrderStatus;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface OrderService {
    CompletableFuture<OrderResponse> placeOrder(OrderRequest orderRequest, String userId); // Create Order - Integracion con estrategia timeout (TimeLimiter de resilience4j)
    OrderResponse setOrder(OrderRequest orderRequest, String userId); // Create Order - Integracion con RabbitMQ
    OrderResponse createOrder(OrderRequest orderRequest, String userId); // Create Order - Integracion servicio http
    /**
     * Se creo para no eliminar el metodo placeOrder usado como documentacion del uso Time Limiter (Timeout pattern)
     */
    List<OrderResponse> getOrders(String userId, boolean isAdmin);                  // Read All by userId
    OrderResponse getOrderById(Long id);                 // Read One
    void deleteOrder(Long id);                           // Delete
    void updateOrderStatus(String orderNumber, OrderStatus orderStatus);
}
