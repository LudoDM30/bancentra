
package com.bancentra.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class IbanGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String BANK_CODE = "03069";
    private static final String BRANCH_CODE = "09606";

    /**
     * Genera un IBAN italiano valido.
     */
    public String generate() {

        String accountNumber = String.format("%012d", RANDOM.nextLong(1_000_000_000_000L));
        String bbanWithoutCin = BANK_CODE + BRANCH_CODE + accountNumber;
        char cin = calculateCin(bbanWithoutCin);
        String bban = cin + bbanWithoutCin;
        String numericIban = convertToNumeric(bban + "IT00");
        int checkDigits = 98 - mod97(numericIban);
        return "IT" + String.format("%02d", checkDigits) + bban;
    }

    /**
     * Calcola il CIN nazionale italiano.
     */
    private char calculateCin(String value) {

        int[] oddValues = {
                1, 0, 5, 7, 9, 13, 15, 17, 19, 21,
                2, 4, 18, 20, 11, 3, 6, 8, 12, 14,
                16, 10, 22, 25, 24, 23
        };

        int sum = 0;
        for (int i = 0; i < value.length(); i++) {
            int digit = Character.digit(value.charAt(i), 36);
            if (i % 2 == 0) {
                sum += oddValues[digit];
            } else {
                sum += digit;
            }
        }
        return String.valueOf((char) ('A' + sum % 26)).charAt(0);
    }

    /**
     * Converte le lettere in valori numerici per il controllo IBAN.
     */
    private String convertToNumeric(String value) {
        StringBuilder result = new StringBuilder();
        for (char character : value.toCharArray()) {
            if (Character.isLetter(character)) {
                result.append(Character.toUpperCase(character) - 'A' + 10);
            } else {
                result.append(character);
            }
        }
        return result.toString();
    }

    /**
     * Calcola il resto modulo 97 senza convertire
     * l'intera stringa in un numero.
     */
    private int mod97(String value) {
        int remainder = 0;
        for (char digit : value.toCharArray()) {
            remainder = (remainder * 10 + Character.digit(digit, 10)) % 97;
        }
        return remainder;
    }
}
