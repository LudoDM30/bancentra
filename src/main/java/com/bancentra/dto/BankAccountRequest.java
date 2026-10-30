
package com.bancentra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Contiene i dati richiesti per creare un conto bancario.
 */
public record BankAccountRequest(

        @NotBlank
        @Size(max = 34)
        @Pattern(regexp = "^IT[0-9]{2}[A-Z][0-9]{10}[A-Z0-9]{12}$",message = "Formato IBAN italiano non valido")
        String iban,

        @NotBlank
        String holderName

) {

}
