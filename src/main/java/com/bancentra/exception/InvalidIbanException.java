package com.bancentra.exception;

public class InvalidIbanException extends RuntimeException {
    public InvalidIbanException(String iban) {
        super("IBAN non valido: " + iban);
    }
}