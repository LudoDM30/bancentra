package com.bancentra.exception;

public class DuplicateIbanException extends RuntimeException {

    public DuplicateIbanException(String iban) {
        super("Esiste già un conto con IBAN: " + iban);
    }
}