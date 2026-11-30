package com.ecommerce.order_service.config;

import com.ecommerce.order_service.service.client.InventoryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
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
     *
     *
     * @LoadBalanced anotacion que se usa por la dependencia
     * <dependency>
     *             <groupId>org.springframework.cloud</groupId>
     *             <artifactId>spring-cloud-starter-loadbalancer</artifactId>
     *         </dependency>
     * esta anotacion sirve para que el WebClient no interprete la ruta http://INVENTORY-SERVICE como una direccion en internet
     * sino como una ruta (logica) del servidor de Eureka (le pregunta cual es la ip y puerto) y la reemplaza en la solicitud
     * Ademas distribuye la carga entre las instancias del microservicio en la ruta http://INVENTORY-SERVICE
     */
    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    /**
     * Desde aqui hacia abajo se agregan beans para la configuracion y uso de Http Interfaces
     * Se comento el bean de WebClient ya que este se utilizaba cuando no se tenia el balanceador de carga
     * ni el api gateway ni el servidor de descubrimiento. Se hacia referencia siempre al puerto 8082. Ya no se
     * puede hacer referencia a un puerto especifico porque ya se ejecutan multiples instancias y cada una con un puerto aleatorio
     */
    /*
    @Bean
    public WebClient webClient() {
        return WebClient.builder().baseUrl("http://localhost:8082").build();
    }
    */

    @Bean
    public InventoryClient inventoryClient(WebClient.Builder builder) {
        WebClient webClient = builder // http://INVENTORY-SERVICE corresponde a las instancias del microservicio inventory-service
                .baseUrl("http://INVENTORY-SERVICE") // se hace referencia al identificador del ms en el servidor de Eureka (discovery-server)
                .build();

        WebClientAdapter adapter = WebClientAdapter.create(webClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();

        return factory.createClient(InventoryClient.class);
    }
}
