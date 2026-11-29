package com.bancentra.kafka.publisher;

import com.bancentra.entity.OutboxEvent;
import com.bancentra.exception.OutboxEventNotFoundException;
import com.bancentra.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Aggiorna lo stato degli eventi pubblicati su Kafka.
 */
@Service
public class OutboxEventStatusService {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxEventStatusService(
            OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional
    public void markAsPublished(Long eventId) {
        OutboxEvent outboxEvent = outboxEventRepository.findById(eventId)
                .orElseThrow(() -> new OutboxEventNotFoundException(eventId));
        outboxEvent.markAsPublished();
    }
}