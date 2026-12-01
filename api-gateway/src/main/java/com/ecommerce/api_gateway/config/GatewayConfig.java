package com.ecommerce.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

     @Bean
     public RouteLocator routeLocator(RouteLocatorBuilder builder) {
         /**
          *
          * return builder.routes()
          *                  .route("product-service",
          *                          r -> r.path("/api/v1/products/**").uri("lb://PRODUCT-SERVICE")).build();
          *
          * Con esta instruccion cuando accedamos al puerto 9000 en nuestro localhost
          * haciendo referencia a una ruta del ms product-service
          * el api gateway nos redireccionara a la direccion expuesta por el ms de product-service
          * en este caso al localhost:8080 pero accedemos a localhost:9000
          *
          * la uri lb:// es gracias al paquete: lb de load balancer
          * <dependency>
          * 			<groupId>org.springframework.cloud</groupId>
          * 			<artifactId>spring-cloud-starter-loadbalancer</artifactId>
          * 		</dependency>
          *
          * En Eureka, los nombres de los microservicios registrados quedan en mayuscula sostenida
          *
          * El api gateway enruta y guia hacia el microservicio que puede cumplir con la solicitud
          * y eureka sabe a donde enrutar, a que endpoint y puerto (tiene el registro de los microservicios disponibles)
          */
         return builder.routes()
                 .route("product-service",
                         r -> r.path("/api/v1/products/**").uri("lb://PRODUCT-SERVICE"))
                 .route("inventory-service",
                         r -> r.path("/api/v1/inventory/**").uri("lb://INVENTORY-SERVICE"))
                 .route("order-service",
                         r -> r.path("/api/v1/order/**").uri("lb://ORDER-SERVICE"))
                 .build();
     }

}
