package com.bancentra.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Rappresenta un utente che può autenticarsi a Bancentra.
 */
@Entity
@Table(name = "bank_users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BankUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Column
    private String pinHash;

    /**
     * Numero di tentativi consecutivi di verifica PIN falliti.
     */
    @Column(nullable = false)
    private int failedPinAttempts = 0;

    /**
     * Data e ora fino alle quali lo sblocco tramite PIN è bloccato.
     */
    @Column
    private Instant pinLocked;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id", unique = true)
    private BankAccount bankAccount;

    /**
     * Crea un utente con le credenziali iniziali.
     */
    public BankUser(String username, String passwordHash, BankAccount bankAccount) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.bankAccount = bankAccount;
        this.createdAt = Instant.now();
    }

    /**
     * Imposta l'hash del PIN per l'accesso rapido.
     */
    public void configurePin(String pinHash) {
        this.pinHash = pinHash;
    }

    /**
     * Registra un tentativo di verifica PIN fallito.
     * Dopo 5 tentativi consecutivi, blocca
     * Il blocco del PIN dura 15 minuti.
     */
    public void registerFailedPinAttempt(Instant now) {
        failedPinAttempts++;
        if (failedPinAttempts >= 5) {
            pinLocked = now.plusSeconds(15 * 60);
            failedPinAttempts = 0;
        }
    }
    /**
     * Verifica se lo sblocco tramite PIN è temporaneamente bloccato.
     */
    public boolean isPinLocked(Instant now) {
        return pinLocked != null && now.isBefore(pinLocked);
    }

    /**
     * Azzera i tentativi falliti e rimuove
     * l'eventuale blocco temporaneo del PIN.
     * Da richiamare dopo una verifica del PIN riuscita
     * e soltanto se non è presente un blocco attivo.
     */
    public void resetFailedPinAttempts() {
        failedPinAttempts = 0;
        pinLocked = null;
    }

    /**
     * Associa un conto bancario all'utente.
     */
    public void assignBankAccount(BankAccount bankAccount) {
        if (bankAccount == null) {
            throw new IllegalArgumentException("Il conto bancario non può essere null");
        }
        if (this.bankAccount != null) {
            throw new IllegalStateException("L'utente possiede già un conto bancario");
        }
        this.bankAccount = bankAccount;
    }
}