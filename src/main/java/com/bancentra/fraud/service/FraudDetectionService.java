package com.bancentra.fraud.service;

import com.bancentra.enums.TransactionStatus;
import com.bancentra.fraud.model.FraudStatus;
import com.bancentra.fraud.repository.FraudCheckRepository;
import com.bancentra.kafka.event.TransactionCompletedEvent;
import com.bancentra.repository.BankTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Analizza le transazioni bancarie e salva gli esiti antifrode.
 */
@Service
public class FraudDetectionService {

    private static final Logger log = LoggerFactory.getLogger(FraudDetectionService.class);

    private static final BigDecimal FRAUD_THRESHOLD = new BigDecimal("5000.00");
    private static final int MAX_TRANSACTIONS_IN_WINDOW = 3;
    private static final Duration FRAUD_TIME_WINDOW = Duration.ofMinutes(5);

    private final FraudCheckRepository fraudCheckRepository;
    private final BankTransactionRepository bankTransactionRepository;

    public FraudDetectionService(
            FraudCheckRepository fraudCheckRepository,
            BankTransactionRepository bankTransactionRepository
    ) {
        this.fraudCheckRepository = fraudCheckRepository;
        this.bankTransactionRepository = bankTransactionRepository;
    }

    /**
     * Analizza una transazione e ne registra il risultato.
     */
    @Transactional
    public void analyze(TransactionCompletedEvent event) {

        List<String> reasons = new ArrayList<>();

        if (event.amount().compareTo(FRAUD_THRESHOLD) > 0) {
            reasons.add("Importo superiore alla soglia di 5000 euro");
        }

        Instant endTime = event.createdAt();
        Instant startTime = endTime.minus(FRAUD_TIME_WINDOW);

        long transactionCount = bankTransactionRepository.countCompletedTransactionsInWindow(
                event.senderAccountId(),
                TransactionStatus.COMPLETED,
                startTime,
                endTime,
                event.transactionId()
        );

        if (transactionCount >= MAX_TRANSACTIONS_IN_WINDOW) {
            reasons.add("Almeno 3 bonifici effettuati negli ultimi 5 minuti");
        }

        FraudStatus status = reasons.isEmpty() ? FraudStatus.REGULAR : FraudStatus.SUSPICIOUS;

        String reason = reasons.isEmpty() ? null : String.join("; ", reasons);

        int inserted = fraudCheckRepository.insertIfAbsent(
                event.transactionId(),
                status.name(),
                reason,
                Instant.now()
        );

        if (inserted == 0) {
            log.info("Transazione {} già analizzata, evento ignorato", event.transactionId());
            return;
        }

        if (status == FraudStatus.SUSPICIOUS) {
            log.warn("Transazione sospetta rilevata: ID={}, motivi={}", event.transactionId(), reason
            );
        } else {
            log.info("Transazione regolare: ID={}", event.transactionId());
        }
    }
}