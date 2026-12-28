package com.ecommerce.order_service.repository;

import com.ecommerce.order_service.model.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {
    // Se buscan los eventos que aun no han sido enviados a rabbitmq
    List<OutboxEvent> findByProcessedFalse();
}
