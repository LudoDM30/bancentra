package com.bancentra.kafka.event;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionCompletedEvent(
        Long transactionId,
        Long senderAccountId,
        Long receiverAccountId,
        BigDecimal amount,
        Instant createdAt
) {
}