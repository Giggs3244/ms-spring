package com.ecommerce.order_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "order-events";

    /**
     * Bean que convierte los mensajes (objetos Java) en texto con formato json plano
     * * sin este bean, los mensajes tendrian un formato Java (serializacion - bytes) que otros lenguajes no pueden entender
     */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    /**
     * Declaracion de infraestructura, al arrancar la aplicacion
     * el bean se encarga de comprobar la conexion y crear si no existe el exchange en RabbitMQ
     * <p>
     * el ms order_serivce no manda directamente un evento a una cola en rabbit mq
     * sino que envia el evento a un topic de rabbit mq y los consumidores (suscritos al topic exchange)
     * reciben el evento
     * <p>
     * El mensaje es descartado, a pesar de que RabbitMQ lo reciba, esto sucede cuando no hay ninguna cola conectada al topic exchange
     */
    @Bean
    public TopicExchange orderEventExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue orderEventQueue() {
        return new Queue("order-confirmed-queue", true);
    }

    @Bean
    public Binding orderEventBinding(Queue orderEventQueue, TopicExchange orderEventExchange) {
        return BindingBuilder.bind(orderEventQueue).to(orderEventExchange).with("order.confirmed");
    }

    @Bean
    public Queue orderCancelledEventQueue() {
        return new Queue("order-cancelled-queue", true);
    }

    @Bean
    public Binding orderCancelledEventBinding(Queue orderCancelledEventQueue, TopicExchange orderEventExchange) {
        return BindingBuilder.bind(orderCancelledEventQueue).to(orderEventExchange).with("order.cancelled");
    }
}
