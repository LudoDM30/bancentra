package com.bancentra.controller;

import com.bancentra.dto.BankAccountRequest;
import com.bancentra.dto.BankAccountResponse;
import com.bancentra.service.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Espone le API REST per creare e consultare i conti bancari.
 */
@RestController
@RequestMapping("/api/accounts")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BankAccountResponse createAccount(@Valid @RequestBody BankAccountRequest request) {
        return bankAccountService.createAccount(request);
    }

    @GetMapping("/{id}")
    public BankAccountResponse getAccountById(@PathVariable Long id) {
        return bankAccountService.getAccountById(id);
    }

}

