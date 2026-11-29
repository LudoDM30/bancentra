package com.bancentra.fraud.entity;

import com.bancentra.fraud.model.FraudStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Rappresenta il risultato dell'analisi antifrode di una transazione.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "fraud_checks",
        uniqueConstraints = @UniqueConstraint(columnNames = "transaction_id")
)
public class FraudCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_id", nullable = false)
    private Long transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FraudStatus status;

    @Column
    private String reason;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;

    /**
     * Crea il risultato di un'analisi antifrode.
     */
    public FraudCheck(Long transactionId, FraudStatus status, String reason) {
        this.transactionId = transactionId;
        this.status = status;
        this.reason = reason;
        this.checkedAt = Instant.now();
    }
}