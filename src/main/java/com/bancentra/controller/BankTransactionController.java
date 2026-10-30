package com.bancentra.controller;

import com.bancentra.dto.BankTransactionRequest;
import com.bancentra.dto.BankTransactionResponse;
import com.bancentra.service.BankTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Espone l'API REST per eseguire trasferimenti bancari.
 */
@RestController
@RequestMapping("/api/transactions")
public class BankTransactionController {

    private final BankTransactionService bankTransactionService;

    public BankTransactionController(
            BankTransactionService bankTransactionService) {
        this.bankTransactionService = bankTransactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BankTransactionResponse transferMoney(@Valid @RequestBody BankTransactionRequest request) {
        return bankTransactionService.transferMoney(request);
    }
}
