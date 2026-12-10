package com.ecommerce.order_service.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "order-events";

    /**
     *Bean que convierte los mensajes (objetos Java) en texto con formato json plano
     *      * sin este bean, los mensajes tendrian un formato Java (serializacion - bytes) que otros lenguajes no pueden entender
     */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    /**
     * Declaracion de infraestructura, al arrancar la aplicacion
     * el bean se encarga de comprobar la conexion y crear si no existe el exchange en RabbitMQ
     *
     * el ms order_serivce no manda directamente un evento a una cola en rabbit mq
     * sino que envia el evento a un topic de rabbit mq y los consumidores (suscritos al topic exchange)
     * reciben el evento
     *
     * El mensaje es descartado, a pesar de que RabbitMQ lo reciba, esto sucede cuando no hay ninguna cola conectada al topic exchange
     */
    @Bean
    public TopicExchange orderEventExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }
}
