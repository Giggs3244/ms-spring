package com.ecommerce.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequest {
    @NotEmpty(message = "La orden debe contener al menos un item")
    @Valid // Para que se valide todos los items de la lista y cumplan con las restricciones definidas en la clase OrderLineItemsRequest
    private List<OrderLineItemsRequest> orderLineItemsDtoList;
}
