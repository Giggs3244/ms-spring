package com.ecommerce.api_gateway.config;

import com.ecommerce.api_gateway.enums.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http.csrf(ServerHttpSecurity.CsrfSpec::disable) // Se desactiva CSRF porque se trabajara con JWT a traves de headers: Stateless, CSRF cuando se trabaja con cookies: Stateful
                .authorizeExchange(exchange -> {
                    exchange
                            .pathMatchers("/eureka/**").permitAll()

                            .pathMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll()
                            .pathMatchers(HttpMethod.GET, "/api/v1/inventory/**").authenticated()
                            .pathMatchers("/api/v1/products/**").hasRole(Role.ADMIN.name())
                            .pathMatchers("/api/v1/inventory/**").hasRole(Role.ADMIN.name())

                            .pathMatchers(HttpMethod.POST, "/api/v1/order").hasRole(Role.USER.name()) // el usuario puede crear una orden

                            .pathMatchers(HttpMethod.GET, "/api/v1/order/**").hasAnyRole(Role.ADMIN.name(), Role.USER.name()) // obtener historial ordenes de un usuario u si es admin obtener todas las ordenes
                            .pathMatchers(HttpMethod.DELETE, "/api/v1/order/**").hasRole(Role.ADMIN.name()) // eliminar una orden
                            .pathMatchers(HttpMethod.PUT, "/api/v1/order/**").hasRole(Role.ADMIN.name()) // modificar una orden

                            .anyExchange().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> {
                    oauth2.jwt(jwtSpec -> jwtSpec.jwtAuthenticationConverter(reactiveJwtAuthenticationConverterAdapter()));
                });
        return http.build();
    }

    /**
     * Spring security no entiende a keycloak por ese motivo se crea un adaptador que convierte 'lenguaje' de keycloak
     * entendible para Spring
     */
    private ReactiveJwtAuthenticationConverterAdapter reactiveJwtAuthenticationConverterAdapter() {
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");

            if (realmAccess == null || realmAccess.isEmpty()) {
                return Collections.emptyList();
            }

            Collection<String> roles = (Collection<String>) realmAccess.get("roles");

            return roles.stream() // Se define el formato que entiende Spring Security
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toList());
        });

        return new ReactiveJwtAuthenticationConverterAdapter(jwtAuthenticationConverter);
    }
}
