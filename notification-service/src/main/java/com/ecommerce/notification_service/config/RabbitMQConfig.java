package com.ecommerce.notification_service.config;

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

    /**
     * Bean que convierte los mensajes (objetos Java) en texto con formato json plano
     * sin este bean, los mensajes tendrian un formato Java que otros lenguajes no pueden entender
     */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    /**
     * Este bean crea la cola.
     * Con durable true, la cola va a sobrevivir a un reinicio: No se va a eliminar
     */
    @Bean
    public Queue nofiticationQueue() {
        return new Queue("notification-queue", true);
    }

    /**
     * Recibe el mensaje y lo distribuye a las colas conectadas. Si no hay colas descarta el mensaje.
     */
    @Bean
    public TopicExchange orderEventExchange() {
        return new TopicExchange("order-events");
    }

    /**
     * Conecta la cola nofiticationQueue con el exchange de order-events. Cuando llegue un mensaje con el routingKey order.confirmed,
     * el exchange envia una copia del mensaje a la cola nofiticationQueue
     */
    @Bean
    public Binding binding(Queue nofiticationQueue, TopicExchange orderEventExchange) {
        return BindingBuilder.bind(nofiticationQueue).to(orderEventExchange).with("order.confirmed");
    }

    @Bean
    public Binding cancelledBinding(Queue nofiticationQueue, TopicExchange orderEventExchange) {
        return BindingBuilder.bind(nofiticationQueue).to(orderEventExchange).with("order.cancelled");
    }
}
