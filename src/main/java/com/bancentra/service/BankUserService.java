package com.bancentra.service;

import com.bancentra.dto.BankUserRequest;
import com.bancentra.entity.BankAccount;
import com.bancentra.entity.BankUser;
import com.bancentra.exception.BankAccountNotFoundException;
import com.bancentra.exception.DuplicateUsernameException;
import com.bancentra.repository.BankAccountRepository;
import com.bancentra.repository.BankUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Gestisce la registrazione degli utenti Bancentra.
 */
@Service
public class BankUserService {

    private final BankUserRepository bankUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final BankAccountRepository bankAccountRepository;
    private final IbanGenerator ibanGenerator;

    public BankUserService(BankUserRepository bankUserRepository,
                           PasswordEncoder passwordEncoder,
                           BankAccountRepository bankAccountRepository,
                           IbanGenerator ibanGenerator) {
        this.bankUserRepository = bankUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.bankAccountRepository = bankAccountRepository;
        this.ibanGenerator = ibanGenerator;
    }


    /**
     * Registra un utente e apre automaticamente il suo conto bancario.
     * Entrambe le operazioni vengono eseguite nella stessa transazione.
     */
    @Transactional
    public Long registerUser(BankUserRequest request) {
        if (bankUserRepository.findByUsername(request.username()).isPresent()) {
            throw new DuplicateUsernameException(request.username());
        }
        String iban;
        do {
            iban = ibanGenerator.generate();
        } while (bankAccountRepository.existsByIban(iban));
        BankAccount bankAccount = new BankAccount(iban, request.holderName());
        BankAccount savedAccount = bankAccountRepository.save(bankAccount);
        String passwordHash = passwordEncoder.encode(request.password());
        BankUser bankUser = new BankUser(request.username(), passwordHash, savedAccount
        );
        return bankUserRepository.save(bankUser).getId();
    }


    /**
     * Associa un conto bancario esistente a un utente.
     */
    @Transactional
    public void assignBankAccount(Long userId, Long accountId) {
        BankUser user = bankUserRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException(accountId));
        if (bankUserRepository.existsByBankAccount_Id(accountId)) {
            throw new IllegalStateException("Conto bancario già associato ad un utente");
        }
        user.assignBankAccount(account);
    }

    /**
     * Recupera un utente bancario tramite username.
     */
    @Transactional(readOnly = true)
    public BankUser findByUsername(String username) {
        return bankUserRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));
    }


    /**
     * Verifica che il conto richiesto appartenga all'utente autenticato.
     */
    @Transactional(readOnly = true)
    public void verifyAccountOwnership(String username, Long accountId) {
        BankUser user = findByUsername(username);
        BankAccount account = user.getBankAccount();
        if (account == null || !account.getId().equals(accountId)) {
            throw new AccessDeniedException("Non sei autorizzato ad accedere a questo conto");
        }
    }

    /**
     * Configura il PIN personale di 4 cifre
     * per un utente già autenticato.
     */
    @Transactional
    public void configurePin(String username, String pin) {
        if (pin == null || !pin.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("Il PIN deve contenere 4 cifre");
        }
        BankUser user = findByUsername(username);
        if (user.getPinHash() != null) {
            throw new IllegalStateException("Il PIN è già stato creato");
        }
        String pinHash = passwordEncoder.encode(pin);
        user.configurePin(pinHash);
    }

    /**
     * Verifica il PIN dell'utente autenticato.
     * Registra i tentativi falliti e applica un blocco temporaneo dopo 5 errori consecutivi.
     */
    @Transactional
    public boolean verifyPin(String username, String pin) {
        BankUser user = bankUserRepository.findByUsernameForUpdate(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Utente non trovato")
                );
        Instant now = Instant.now();
        if (user.getPinHash() == null) {
            throw new IllegalStateException("L'utente non ha ancora configurato un PIN");
        }
        if (user.isPinLocked(now)) {
            return false;
        }
        boolean validPin = pin != null
                && pin.matches("[0-9]{4}")
                && passwordEncoder.matches(pin, user.getPinHash());
        if (validPin) {
            user.resetFailedPinAttempts();
            return true;
        }
        user.registerFailedPinAttempt(now);
        return false;
    }

    /**
     * Verifica se l'utente ha già configurato
     * un PIN personale per lo sblocco dell'applicazione.
     */
    @Transactional(readOnly = true)
    public boolean hasConfiguredPin(String username) {
        BankUser user = findByUsername(username);
        return user.getPinHash() != null;
    }
}