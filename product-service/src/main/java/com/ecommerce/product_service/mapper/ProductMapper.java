package com.ecommerce.product_service.mapper;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring") // Permite inyectarlo con autowired o en el constructor
public interface ProductMapper {
    @Mapping(target = "id", ignore = true)
    Product toProduct(ProductRequestDTO productRequestDTO);

    ProductResponseDTO toProductResponseDTO(Product product);

    @Mapping(target = "id", ignore = true)
    void updateProduct(ProductRequestDTO productRequestDTO, @MappingTarget Product product);
    // Con @MappingTarget se indica el parametro al cual se le actualizara sus propiedades con los
    // valores del primer parametro, en este caso productRequestDTO

    /**
     * Con este metodo nos ahorramos, settear atributo por atributo
     *
     * Product product = ... recuperado desde la base de datos
     * product.setName(productRequestDTO.getName());
     * ...
     */
}
