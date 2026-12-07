package com.ecommerce.order_service.service;

import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface OrderService {
    CompletableFuture<OrderResponse> placeOrder(OrderRequest orderRequest, String userId); // Create
    OrderResponse createOrder(OrderRequest orderRequest, String userId);  /**
     * Se creo para no eliminar el metodo placeOrder usado como documentacion del uso Time Limiter (Timeout pattern)
     */
    List<OrderResponse> getOrders(String userId, boolean isAdmin);                  // Read All by userId
    OrderResponse getOrderById(Long id);                 // Read One
    void deleteOrder(Long id);                           // Delete

}
