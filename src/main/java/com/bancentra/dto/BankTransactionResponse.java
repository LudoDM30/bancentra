package com.bancentra.dto;

import com.bancentra.enums.TransactionStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record BankTransactionResponse(
        Long id,
        Long senderAccountId,
        Long receiverAccountId,
        BigDecimal amount,
        TransactionStatus status,
        Instant createdAt
) {}