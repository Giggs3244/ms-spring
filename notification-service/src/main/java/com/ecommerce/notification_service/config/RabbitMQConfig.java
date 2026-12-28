package com.ecommerce.notification_service.config;

import com.ecommerce.notification_service.event.OrderCancelledEvent;
import com.ecommerce.notification_service.event.OrderConfirmedEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    /**
     * Bean que convierte los mensajes (objetos Java) en texto con formato json plano
     * sin este bean, los mensajes tendrian un formato Java que otros lenguajes no pueden entender

     * Es un interceptor, mapea los eventos recibidos en la clase OrderEventsListener a clases locales de este ms.
     *
     */
    @Bean
    public MessageConverter messageConverter() {
        // Usamos la versión moderna de Jackson para Spring Boot 4
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        DefaultClassMapper classMapper = new DefaultClassMapper();

        // Permitimos que confíe en nuestros paquetes de eventos
        classMapper.setTrustedPackages("*");

        // MAPEAREMOS LAS IDENTIDADES:
        // "Nombre de clase que viene del emisor" -> "Clase local que la recibe"
        Map<String, Class<?>> idClassMapping = new HashMap<>();

        // Si viene un 'OrderPlacedEvent' desde Inventario, lo tratamos como 'OrderConfirmedEvent' local
        idClassMapping.put("com.ecommerce.inventory_service.event.OrderConfirmedEvent", OrderConfirmedEvent.class);

        // Si viene una cancelación, la mapeamos a nuestra clase local de cancelación
        idClassMapping.put("com.ecommerce.inventory_service.event.OrderCancelledEvent", OrderCancelledEvent.class);

        classMapper.setIdClassMapping(idClassMapping);
        converter.setClassMapper(classMapper);

        return converter;
    }

    /**
     * Este bean crea la cola.
     * Con durable, la cola va a sobrevivir a un reinicio: No se va a eliminar.
     */
    @Bean
    public Queue nofiticationQueue() {
        return QueueBuilder.durable("notification-queue")
                .withArgument("x-dead-letter-exchange", "notification-dlx")
                .withArgument("x-dead-letter-routing-key", "notification.dead")
                .build();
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

    /**
     * Se usa DirectExchange ya que el mensaje fallido se enviara unicamente a una cola.
     * A la DLQ. Despues de que un mensaje falle la cantidad de reintentos configurados, se envia a la DLQ.
     */
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange("notification-dlx");
    }

    @Bean
    public Queue nofiticationDeadLetterQueue() {
        return new Queue("notification-dlq", true);
    }

    @Bean
    public Binding deadLetterBinding(Queue nofiticationDeadLetterQueue, TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(nofiticationDeadLetterQueue).to(deadLetterExchange).with("notification.dead");
    }
}
