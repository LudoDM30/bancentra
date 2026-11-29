package com.bancentra.controller;

import com.bancentra.dto.BankAccountResponse;
import com.bancentra.dto.BankTransactionResponse;
import com.bancentra.service.BankAccountService;
import com.bancentra.service.BankTransactionService;
import com.bancentra.service.BankUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


/**
 * Espone le API REST per consultare i conti bancari e i relativi movimenti.
 */
@RestController
@RequestMapping("/api/accounts")
public class BankAccountController {

    private final BankAccountService bankAccountService;
    private final BankTransactionService bankTransactionService;
    private final BankUserService bankUserService;

    public BankAccountController(
            BankAccountService bankAccountService,
            BankTransactionService bankTransactionService,
            BankUserService bankUserService) {
        this.bankAccountService = bankAccountService;
        this.bankTransactionService = bankTransactionService;
        this.bankUserService = bankUserService;
    }


    /**
     * Recupera un conto bancario soltanto se appartiene all'utente autenticato.
     */
    @GetMapping("/{id}")
    public BankAccountResponse getAccountById(@PathVariable Long id, Authentication authentication) {
        bankUserService.verifyAccountOwnership(authentication.getName(), id);
        return bankAccountService.getAccountById(id);
    }


    /**
     * Restituisce lo storico dei bonifici soltanto al proprietario del conto.
     */
    @GetMapping("/{id}/transactions")
    public Page<BankTransactionResponse> getAccountTransactions(@PathVariable Long id, @PageableDefault(size = 10) Pageable pageable, Authentication authentication) {
        bankUserService.verifyAccountOwnership(authentication.getName(), id);
        return bankTransactionService.getAccountTransactions(id, pageable);
    }


}

