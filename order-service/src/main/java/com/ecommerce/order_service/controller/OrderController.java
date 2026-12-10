package com.ecommerce.order_service.controller;

import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/order") // Versionado v1
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * @AuthenticationPrincipal requiere la dependencia
     * <dependency>
     * 			<groupId>org.springframework.boot</groupId>
     * 			<artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
     * 		</dependency>
     *
     * 	Nos permite acceder a la informacion del jwt que pertenece al usuario autenticado
     * 	accedemos a su userId y a los roles para comprobar si es admin o user
     */
    @PostMapping("/other/path")
    @ResponseStatus(HttpStatus.CREATED)
    public CompletableFuture<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest orderRequest,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return orderService.placeOrder(orderRequest, jwt.getSubject());
    }

    /**
     * Integracion con RabbitMQ
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse setOrder(@Valid @RequestBody OrderRequest orderRequest,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return orderService.setOrder(orderRequest, jwt.getSubject());
    }

    /**
     * Se creo para no eliminar el metodo placeOrder usado como documentacion del uso Time Limiter (Timeout pattern)
     */
    @PostMapping("/another/path")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody OrderRequest orderRequest,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return orderService.createOrder(orderRequest, jwt.getSubject());
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<OrderResponse> getOrders(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        boolean isAdmin = false;
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            List<String> roles = (List<String>) realmAccess.get("roles");
            isAdmin = roles.stream().anyMatch(role -> role.equalsIgnoreCase("ADMIN"));
        }
        return orderService.getOrders(userId, isAdmin);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponse getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
    }
}
