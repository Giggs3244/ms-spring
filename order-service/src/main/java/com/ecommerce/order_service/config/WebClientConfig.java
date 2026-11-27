package com.ecommerce.order_service.config;

import com.ecommerce.order_service.service.client.InventoryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class WebClientConfig {
    /**
     * Esto para el uso de WebClient
     *                      webClientBuilder.build().put()
     *                         .uri("http://localhost:8082/api/v1/inventory/reduce/" + sku,
     *                                 uriBuilder -> uriBuilder.queryParam("quantity", quantity).build())
     *                         .retrieve()
     *                         .bodyToMono(String.class)
     *                         .block();
     * @return
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    /**
     * Desde aqui hacia abajo se agregan beans para la configuracion y uso de Http Interfaces
     * @return
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder().baseUrl("http://localhost:8082").build();
    }

    @Bean
    public InventoryClient inventoryClient(WebClient webClient) {
        WebClientAdapter adapter = WebClientAdapter.create(webClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();

        return factory.createClient(InventoryClient.class);
    }
}
