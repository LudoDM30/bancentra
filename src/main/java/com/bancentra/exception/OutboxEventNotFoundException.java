package com.bancentra.exception;

/**
 * Segnala che un evento Outbox non è presente nel database.
 */
public class OutboxEventNotFoundException extends RuntimeException {

    public OutboxEventNotFoundException(Long eventId) {
        super("Evento Outbox non trovato: " + eventId);
    }
}