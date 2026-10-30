package com.bancentra.exception;

public class SameAccountException extends RuntimeException {

    public SameAccountException() {
        super("Il conto mittente e destinatario non possono coincidere");
    }
}