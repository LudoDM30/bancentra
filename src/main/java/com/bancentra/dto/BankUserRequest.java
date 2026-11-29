package com.bancentra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Contiene le credenziali richieste per registrare un utente.
 */
public record BankUserRequest(

        @NotBlank(message = "Lo username è obbligatorio")
        @Size(min = 3, max = 50, message = "Lo username deve contenere tra 3 e 50 caratteri")
        String username,

        @NotBlank(message = "La password è obbligatoria")
        @Size(min = 8, message = "La password deve contenere almeno 8 caratteri")
        String password,

        @NotBlank
        String holderName
) {
}