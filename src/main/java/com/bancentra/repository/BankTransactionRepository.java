package com.bancentra.repository;

import com.bancentra.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Gestisce la persistenza dei trasferimenti bancari.
 */
public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
}