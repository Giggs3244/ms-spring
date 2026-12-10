package com.ecommerce.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
    // @Valid // Antes se usaba en el List porque no se podia anotar los genericos, ahora se usa en el tipo del List. Sirve para que se valide todos los items de la lista y cumplan con las restricciones definidas en la clase OrderLineItemsRequest, sin este @Valid no se valida cada elemento de la List.
    private List<@Valid OrderLineItemsRequest> orderLineItemsDtoList;

    @NotBlank(message = "El email es requerido")
    @Email(message = "El formato del email no es valido")
    private String email;
}
