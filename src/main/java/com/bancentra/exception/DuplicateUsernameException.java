package com.bancentra.exception;

/**
 * Eccezione lanciata quando uno username è già registrato.
 */
public class DuplicateUsernameException extends RuntimeException {

    public DuplicateUsernameException(String username) {
        super("Username già in uso: " + username);
    }
}