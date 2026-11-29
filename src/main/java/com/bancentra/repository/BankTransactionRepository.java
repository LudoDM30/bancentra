package com.bancentra.repository;

import com.bancentra.entity.BankTransaction;
import com.bancentra.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

/**
 * Gestisce la persistenza dei trasferimenti bancari.
 */
public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    /**
     * Conta i bonifici completati da un conto in un intervallo temporale,
     * fino alla transazione indicata.
     */
    @Query("""
            SELECT COUNT(t)
            FROM BankTransaction t
            WHERE t.senderAccount.id = :senderAccountId
              AND t.status = :status
              AND t.createdAt >= :startTime
              AND (
                    t.createdAt < :endTime
                    OR (t.createdAt = :endTime AND t.id <= :transactionId)
                  )
            """)
    long countCompletedTransactionsInWindow(
            @Param("senderAccountId") Long senderAccountId,
            @Param("status") TransactionStatus status,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime,
            @Param("transactionId") Long transactionId
    );

    /**
     * Recupera una pagina di bonifici inviati o ricevuti da un conto,
     * ordinati dal più recente al meno recente.
     */
    @Query("""
        SELECT t
        FROM BankTransaction t
        WHERE t.senderAccount.id = :accountId
           OR t.receiverAccount.id = :accountId
        ORDER BY t.createdAt DESC, t.id DESC
        """)
    Page<BankTransaction> findTransactionsByAccountId(
            @Param("accountId") Long accountId,
            Pageable pageable
    );
}