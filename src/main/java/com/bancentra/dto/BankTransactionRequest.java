package com.bancentra.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Contiene i dati necessari per richiedere un trasferimento di denaro.
 */
public record BankTransactionRequest(

        @NotNull
        Long senderAccountId,

        @NotNull
        Long receiverAccountId,

        @NotNull
        @DecimalMin(value = "0.00", inclusive = false)
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount

) {}