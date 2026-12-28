package com.ecommerce.order_service.scheduler;

import com.ecommerce.order_service.event.OrderPlacedEvent;
import com.ecommerce.order_service.model.OutboxEvent;
import com.ecommerce.order_service.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class MessageRelayer {
    private final RabbitTemplate rabbitTemplate;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedRate = 10000) // Este metodo se va a ejecutar cada 10 segundos, esta anotacion funciona por colocar la anotacion @EnabledScheduling en OrderServiceApplication
    public void relayMessage() {
        List<OutboxEvent> pendingEvents = outboxService.getPendingEvents();
        if (pendingEvents.isEmpty()) {
            log.info("No pending events found");
        }

        for(OutboxEvent outboxEvent : pendingEvents) {
            try {
                OrderPlacedEvent originalEvent = objectMapper.readValue(
                        outboxEvent.getPayload(), OrderPlacedEvent.class
                );
                log.info("Event id {}", originalEvent.orderNumber());
                rabbitTemplate.convertAndSend("order-events", "order.placed",  originalEvent);
                outboxService.markAsProcessed(outboxEvent.getId());
            } catch (JacksonException e) {
                log.error("JacksonException: ", e);
                throw new RuntimeException(e);
            } catch (AmqpException e) {
                log.error("Error while sending order event", e);
                throw new RuntimeException(e);
            }
        }
    }
}
