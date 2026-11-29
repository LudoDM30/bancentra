package com.bancentra.repository;

import com.bancentra.entity.OutboxEvent;
import com.bancentra.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Gestisce la persistenza degli eventi in attesa di pubblicazione su Kafka.
 */
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}