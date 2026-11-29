package com.bancentra.repository;

import com.bancentra.entity.BankUser;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Gestisce l'accesso ai dati degli utenti bancari.
 */
public interface BankUserRepository extends JpaRepository<BankUser, Long> {
    /**
     * Cerca un utente tramite il suo username.
     */
    Optional<BankUser> findByUsername(String username);

    /**
     * Verifica se un conto bancario è già associato a un utente.
     */
    boolean existsByBankAccount_Id(Long bankAccountId);

    /**
     * Recupera un utente bloccando temporaneamente
     * il relativo record durante la transazione.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM BankUser u WHERE u.username = :username")
    Optional<BankUser> findByUsernameForUpdate(@Param("username") String username);
}