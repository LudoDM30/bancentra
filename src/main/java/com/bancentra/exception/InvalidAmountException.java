package com.bancentra.exception;

public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException() {
        super("L'importo deve essere maggiore di zero");
    }
}
