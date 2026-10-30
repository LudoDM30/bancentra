package com.bancentra.exception;

public class BankAccountNotFoundException extends RuntimeException {

    public BankAccountNotFoundException(Long id) {
        super("Conto bancario non trovato con ID: " + id);
    }
}