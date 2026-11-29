package com.bancentra.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Contiene le credenziali richieste per il login.
 */
public record LoginRequest(

        @NotBlank(message = "Lo username è obbligatorio")
        String username,
        @NotBlank(message = "La password è obbligatoria")
        String password

) {
}