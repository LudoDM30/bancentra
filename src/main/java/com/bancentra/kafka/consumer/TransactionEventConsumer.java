package com.bancentra.kafka.consumer;


import com.bancentra.fraud.service.FraudDetectionService;
import com.bancentra.kafka.event.TransactionCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Riceve gli eventi delle transazioni bancarie da Kafka
 * per la successiva analisi antifrode.
 */
@Component
public class TransactionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventConsumer.class);
    private final FraudDetectionService fraudDetectionService;

    public TransactionEventConsumer(FraudDetectionService fraudDetectionService) {
        this.fraudDetectionService = fraudDetectionService;
    }

    @KafkaListener(
            topics = "bancentra.transactions",
            groupId = "bancentra-fraud-detection"
    )
    public void consume(TransactionCompletedEvent event) {
        log.info("Evento ricevuto da Kafka: {}", event);
        fraudDetectionService.analyze(event);
    }
}