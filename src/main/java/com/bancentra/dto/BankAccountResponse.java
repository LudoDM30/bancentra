package com.bancentra.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record BankAccountResponse(
        Long id,
        String iban,
        String holderName,
        BigDecimal balance,
        Instant createdAt
) {


}
