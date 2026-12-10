package com.ecommerce.order_service.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /**
     *Bean que convierte los mensajes (objetos Java) en texto con formato json plano
     *      * sin este bean, los mensajes tendrian un formato Java (serializacion - bytes) que otros lenguajes no pueden entender
     */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
