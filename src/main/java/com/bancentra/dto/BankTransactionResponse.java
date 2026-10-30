package com.bancentra.dto;

import com.bancentra.enums.TransactionStatus;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Contiene i dettagli di un trasferimento restituiti dalle API.
 */
public record BankTransactionResponse(
        Long id,
        Long senderAccountId,
        Long receiverAccountId,
        BigDecimal amount,
        TransactionStatus status,
        Instant createdAt
) {}