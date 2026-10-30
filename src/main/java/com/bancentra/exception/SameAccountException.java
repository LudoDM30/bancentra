package com.bancentra.exception;

/**
 * Segnala un trasferimento verso lo stesso conto mittente.
 */
public class SameAccountException extends RuntimeException {

    public SameAccountException() {
        super("Il conto mittente e destinatario non possono coincidere");
    }
}