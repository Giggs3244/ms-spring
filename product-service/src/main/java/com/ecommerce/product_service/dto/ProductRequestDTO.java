package com.ecommerce.product_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequestDTO(
        @Size(min = 5, max = 36, message = "El nombre no debe ser null o estar vacio")
        String name,
        // es opcional
        String description,
        @NotNull
        @Positive(message = "El precio debe ser mayor a cero")
        BigDecimal price
) {
}
