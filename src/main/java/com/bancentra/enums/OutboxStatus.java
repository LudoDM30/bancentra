package com.bancentra.enums;

/**
 * Indica se un evento outbox è in attesa o già pubblicato.
 */
public enum OutboxStatus {
    PENDING,
    PUBLISHED
}