package com.bancentra.exception;

/**
 * Segnala che l'importo di un'operazione non è valido.
 */
public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException() {
        super("L'importo deve essere maggiore di zero");
    }
}
