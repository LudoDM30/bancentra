package com.bancentra.exception;

/**
 * Segnala che il saldo non basta per un trasferimento.
 */
public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException() {
        super("Saldo insufficiente per completare il trasferimento");
    }
}