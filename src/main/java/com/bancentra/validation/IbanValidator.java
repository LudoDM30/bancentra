package com.bancentra.validation;

import org.springframework.stereotype.Component;

import java.math.BigInteger;

/**
 * Verifica il formato e il codice di controllo degli IBAN italiani.
 */
@Component
public class IbanValidator {

    public boolean isValid(String iban) {
        if (iban == null || !iban.matches("IT[0-9]{2}[A-Z][0-9]{10}[A-Z0-9]{12}")) {
            return false;
        }

        String rearranged = iban.substring(4) + iban.substring(0, 4);

        StringBuilder numericIban = new StringBuilder();

        for (char character : rearranged.toCharArray()) {
            if (Character.isDigit(character)) {
                numericIban.append(character);
            } else {
                numericIban.append(character - 'A' + 10);
            }
        }

        BigInteger number = new BigInteger(numericIban.toString());

        return number.mod(BigInteger.valueOf(97)).equals(BigInteger.ONE);
    }
}
