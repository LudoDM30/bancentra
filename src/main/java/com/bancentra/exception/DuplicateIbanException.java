package com.bancentra.exception;

/**
 * Segnala che un IBAN è già associato a un conto.
 */
public class DuplicateIbanException extends RuntimeException {

    public DuplicateIbanException(String iban) {
        super("Esiste già un conto con IBAN: " + iban);
    }
}