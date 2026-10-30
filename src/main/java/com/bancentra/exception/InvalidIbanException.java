package com.bancentra.exception;

/**
 * Segnala che un IBAN non supera la validazione.
 */
public class InvalidIbanException extends RuntimeException {
    public InvalidIbanException(String iban) {
        super("IBAN non valido: " + iban);
    }
}