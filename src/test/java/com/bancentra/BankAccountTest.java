package com.bancentra;

import com.bancentra.entity.BankAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifica il comportamento delle operazioni sul conto bancario.
 */
class BankAccountTest {

    /**
     * Verifica che un addebito riduca correttamente il saldo.
     */
    @Test
    void shouldDebitAccountCorrectly() {

        BankAccount account = new BankAccount("IT60X0542811101000000123456", "Mario Rossi"
        );
        account.credit(new BigDecimal("1000.00"));
        account.debit(new BigDecimal("100.00"));
        assertEquals(0, new BigDecimal("900.00").compareTo(account.getBalance())
        );
    }
}