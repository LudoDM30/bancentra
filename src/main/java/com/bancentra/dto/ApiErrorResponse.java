package com.bancentra.dto;

import java.time.Instant;

/**
 * Contiene i dettagli di un errore restituito dalle API.
 */
public record ApiErrorResponse(
        int status,
        String message,
        Instant timestamp
) {

}
