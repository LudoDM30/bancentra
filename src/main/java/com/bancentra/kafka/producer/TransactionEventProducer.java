package com.bancentra.kafka.producer;

import com.bancentra.kafka.event.TransactionCompletedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Pubblica su Kafka gli eventi dei trasferimenti completati.
 */
@Component
public class TransactionEventProducer {

    private static final String TOPIC = "bancentra.transactions";

    private final KafkaTemplate<String, TransactionCompletedEvent> kafkaTemplate;

    public TransactionEventProducer(KafkaTemplate<String, TransactionCompletedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, TransactionCompletedEvent>> publish(
            TransactionCompletedEvent event) {
        String key = event.senderAccountId().toString();
        return kafkaTemplate.send(TOPIC, key, event);
    }
}