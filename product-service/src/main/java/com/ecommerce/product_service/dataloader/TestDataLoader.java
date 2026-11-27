package com.ecommerce.product_service.dataloader;

import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class TestDataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;

    /**
     * Se ejecuta despues de que se levanta la aplicacion y spring.
     *
     * @param args incoming main method arguments
     * @throws Exception
     */
	@Override
	public void run(String... args) throws Exception {
        Product product = Product.builder().id("4").name("Product 4").description("Description 4").price(BigDecimal.ONE).build();
        productRepository.save(product);

        System.out.println("Product saved with id " + product.getId());
	}
}
