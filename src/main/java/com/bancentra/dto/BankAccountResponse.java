package com.bancentra.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Contiene i dati di un conto restituiti dalle API.
 */
public record BankAccountResponse(
        Long id,
        String iban,
        String holderName,
        BigDecimal balance,
        Instant createdAt
) {


}
