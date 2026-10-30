package com.bancentra.exception;

/**
 * Segnala che il conto bancario richiesto non esiste.
 */
public class BankAccountNotFoundException extends RuntimeException {

    public BankAccountNotFoundException(Long id) {
        super("Conto bancario non trovato con ID: " + id);
    }
}