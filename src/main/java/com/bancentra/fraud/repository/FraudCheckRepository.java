package com.bancentra.fraud.repository;

import com.bancentra.fraud.entity.FraudCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

/**
 * Gestisce l'accesso ai risultati delle analisi antifrode.
 */
public interface FraudCheckRepository extends JpaRepository<FraudCheck, Long> {

    /**
     * Salva un'analisi solo se non esiste già.
     * @return 1 se inserita, 0 se già presente
     */
    @Modifying
    @Query(value = """
            INSERT INTO fraud_checks (
                transaction_id,
                status,
                reason,
                checked_at
            )
            VALUES (
                :transactionId,
                :status,
                :reason,
                :checkedAt
            )
            ON CONFLICT (transaction_id) DO NOTHING """, nativeQuery = true)
    int insertIfAbsent(
            @Param("transactionId") Long transactionId,
            @Param("status") String status,
            @Param("reason") String reason,
            @Param("checkedAt") Instant checkedAt
    );
}