package com.bancentra.exception;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException() {
        super("Saldo insufficiente per completare il trasferimento");
    }
}