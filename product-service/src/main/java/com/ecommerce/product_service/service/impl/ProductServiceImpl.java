package com.ecommerce.product_service.service.impl;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.exception.ResourceNotFoundException;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import com.ecommerce.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO) {
        Product product = productMapper.toProduct(productRequestDTO);

        var savedProduct = productRepository.save(product);
        log.info("Saved product {}", savedProduct.getName());

        return productMapper.toProductResponseDTO(savedProduct);
    }

    @Override
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll().stream().map(productMapper::toProductResponseDTO).toList();
    }

    @Override
    public ProductResponseDTO getProductById(String id) {
        var product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        return productMapper.toProductResponseDTO(product);
    }

    @Override
    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto", "id", id);
        }

        productRepository.deleteById(id);
        log.info("Deleted product with id: {}", id);
    }

    @Override
    public ProductResponseDTO updateProduct(String id, ProductRequestDTO productRequestDTO) {
        var product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        productMapper.updateProduct(productRequestDTO, product);

        var updatedProduct = productRepository.save(product);
        log.info("Updated product {}", updatedProduct.getName());

        return productMapper.toProductResponseDTO(updatedProduct);
    }
}
