package com.bancentra.repository;

import com.bancentra.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Gestisce la persistenza e la ricerca dei conti bancari.
 */
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    Optional<BankAccount> findByIban(String iban);

    boolean existsByIban(String iban);
}