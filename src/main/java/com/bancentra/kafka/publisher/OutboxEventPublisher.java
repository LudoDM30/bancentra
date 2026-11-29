package com.bancentra.kafka.publisher;

import com.bancentra.entity.OutboxEvent;
import com.bancentra.enums.OutboxStatus;
import com.bancentra.kafka.event.TransactionCompletedEvent;
import com.bancentra.kafka.producer.TransactionEventProducer;
import com.bancentra.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.concurrent.CompletionException;

/**
 * Pubblica su Kafka gli eventi salvati nella tabella outbox.
 */
@Component
public class OutboxEventPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final TransactionEventProducer transactionEventProducer;
    private final ObjectMapper objectMapper;
    private final OutboxEventStatusService outboxEventStatusService;

    private static final Logger log = LoggerFactory.getLogger(OutboxEventPublisher.class);

    public OutboxEventPublisher(
            OutboxEventRepository outboxEventRepository,
            TransactionEventProducer transactionEventProducer,
            ObjectMapper objectMapper,
            OutboxEventStatusService outboxEventStatusService) {

        this.outboxEventRepository = outboxEventRepository;
        this.transactionEventProducer = transactionEventProducer;
        this.objectMapper = objectMapper;
        this.outboxEventStatusService = outboxEventStatusService;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        List<OutboxEvent> pendingEvents =
                outboxEventRepository.findByStatusOrderByCreatedAtAsc(
                        OutboxStatus.PENDING
                );
        for (OutboxEvent outboxEvent : pendingEvents) {
            try {
                TransactionCompletedEvent event = objectMapper.readValue(
                        outboxEvent.getPayload(),
                        TransactionCompletedEvent.class
                );

                transactionEventProducer.publish(event).join();
                outboxEventStatusService.markAsPublished(outboxEvent.getId());
            } catch (CompletionException e) {
                log.error("Errore durante la pubblicazione dell'evento Outbox con ID {}", outboxEvent.getId(), e);
            } catch (RuntimeException e) {
                log.error("Errore durante l'elaborazione dell'evento Outbox con ID {}", outboxEvent.getId(), e
                );
            }
        }
    }
}