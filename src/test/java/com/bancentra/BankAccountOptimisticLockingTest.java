package com.bancentra;

import com.bancentra.entity.BankAccount;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di integrazione per verificare la gestione
 * delle modifiche concorrenti ai conti bancari.
 */
@SpringBootTest
@ActiveProfiles("test")
class BankAccountOptimisticLockingTest {

    @Autowired
    private EntityManagerFactory em;

    /**
     * Verifica che Hibernate rifiuti una modifica effettuata
     * utilizzando una versione obsoleta del conto bancario.
     *
     * Scenario:
     * - Viene creato un conto con saldo iniziale pari a zero.
     * - Due EntityManager leggono lo stesso conto.
     * - L'operazione A accredita 1000 euro e salva.
     * - L'operazione B tenta di accreditare 500 euro.
     * - Hibernate deve rifiutare la modifica di B.
     * - Il saldo finale deve rimanere pari a 1000 euro.
     */
    @Test
    void shouldRejectConcurrentModification() {

        EntityManager entityManagerA = em.createEntityManager();
        EntityManager entityManagerB = em.createEntityManager();

        Long accountId = null;

        try {
            // 1. Creazione del conto di test
            String testIban = "IT" + UUID.randomUUID().toString().replace("-", "").substring(0, 25);
            BankAccount account = new BankAccount(testIban, "Test Optimistic Locking");

            entityManagerA.getTransaction().begin();
            entityManagerA.persist(account);
            entityManagerA.getTransaction().commit();

            accountId = account.getId();

            // 2. Lettura del conto da due contesti indipendenti
            BankAccount accountA = entityManagerA.find(BankAccount.class, accountId);
            BankAccount accountB = entityManagerB.find(BankAccount.class, accountId);

            // 3. L'operazione A modifica il saldo
            entityManagerA.getTransaction().begin();
            accountA.credit(new BigDecimal("1000.00"));
            entityManagerA.getTransaction().commit();

            // 4. L'operazione B tenta di modificare
            // una versione ormai obsoleta del conto
            entityManagerB.getTransaction().begin();
            accountB.credit(new BigDecimal("500.00"));
            RollbackException exception = assertThrows(
                    RollbackException.class,
                    () -> entityManagerB.getTransaction().commit()
            );
            assertInstanceOf(
                    OptimisticLockException.class,
                    exception.getCause()
            );
            // 5. Annullamento dell'eventuale transazione B
            if (entityManagerB.getTransaction().isActive()) {
                entityManagerB.getTransaction().rollback();
            }

            // 6. Verifica del saldo effettivamente salvato
            EntityManager verificationManager = em.createEntityManager();

            try {
                BankAccount savedAccount = verificationManager.find(BankAccount.class, accountId);
                assertEquals(
                        0,
                        new BigDecimal("1000.00").compareTo(savedAccount.getBalance())
                );
            } finally {
                verificationManager.close();
            }

        } finally {
            // 7. Rollback delle eventuali transazioni ancora attive
            if (entityManagerA.getTransaction().isActive()) {
                entityManagerA.getTransaction().rollback();
            }
            if (entityManagerB.getTransaction().isActive()) {
                entityManagerB.getTransaction().rollback();
            }
            entityManagerA.close();
            entityManagerB.close();

            // 8. Eliminazione del conto creato per il test
            if (accountId != null) {
                EntityManager cleanupManager = em.createEntityManager();
                try {
                    cleanupManager.getTransaction().begin();
                    BankAccount accountToDelete = cleanupManager.find(BankAccount.class, accountId);
                    if (accountToDelete != null) {
                        cleanupManager.remove(accountToDelete);
                    }
                    cleanupManager.getTransaction().commit();
                } finally {
                    if (cleanupManager.getTransaction().isActive()) {
                        cleanupManager.getTransaction().rollback();
                    }
                    cleanupManager.close();
                }
            }
        }
    }
}