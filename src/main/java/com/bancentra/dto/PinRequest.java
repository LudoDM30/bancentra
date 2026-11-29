package com.bancentra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Rappresenta la richiesta di configurazione
 * del PIN personale di accesso al'app.
 */
public record PinRequest(
        @NotBlank(message = "Il PIN è obbligatorio")
        @Pattern(
                regexp = "\\d{4}",
                message = "Il PIN deve contenere 4 cifre"
        )
        String pin
) {
}