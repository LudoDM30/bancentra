package com.bancentra.mapper;

import com.bancentra.dto.BankTransactionResponse;
import com.bancentra.entity.BankTransaction;
import org.springframework.stereotype.Component;

/**
 * Converte un trasferimento nel relativo DTO di risposta.
 */
@Component
public class BankTransactionMapper {

    public BankTransactionResponse toResponse(BankTransaction transaction) {
        return new BankTransactionResponse(
                transaction.getId(),
                transaction.getSenderAccount().getId(),
                transaction.getReceiverAccount().getId(),
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getCreatedAt()
        );
    }
}