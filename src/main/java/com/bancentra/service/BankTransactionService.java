package com.bancentra.service;

import com.bancentra.dto.BankTransactionRequest;
import com.bancentra.dto.BankTransactionResponse;
import com.bancentra.entity.BankAccount;
import com.bancentra.entity.BankTransaction;
import com.bancentra.exception.BankAccountNotFoundException;
import com.bancentra.exception.SameAccountException;
import com.bancentra.mapper.BankTransactionMapper;
import com.bancentra.repository.BankAccountRepository;
import com.bancentra.repository.BankTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestisce i trasferimenti di denaro tra conti bancari.
 */
@Service
public class BankTransactionService {

    private final BankAccountRepository bankAccountRepository;
    private final BankTransactionRepository bankTransactionRepository;
    private final BankTransactionMapper bankTransactionMapper;

    public BankTransactionService(
            BankAccountRepository bankAccountRepository,
            BankTransactionRepository bankTransactionRepository,
            BankTransactionMapper bankTransactionMapper) {

        this.bankAccountRepository = bankAccountRepository;
        this.bankTransactionRepository = bankTransactionRepository;
        this.bankTransactionMapper = bankTransactionMapper;
    }

    @Transactional
    public BankTransactionResponse transferMoney(BankTransactionRequest request) {

        BankAccount sender = bankAccountRepository
                .findById(request.senderAccountId())
                .orElseThrow(() -> new BankAccountNotFoundException(
                        request.senderAccountId()));

        BankAccount receiver = bankAccountRepository
                .findById(request.receiverAccountId())
                .orElseThrow(() -> new BankAccountNotFoundException(
                        request.receiverAccountId()));

        if (sender.getId().equals(receiver.getId())) {
            throw new SameAccountException();
        }

        sender.debit(request.amount());
        receiver.credit(request.amount());
        BankTransaction transaction = new BankTransaction(sender, receiver, request.amount());
        transaction.complete();
        BankTransaction savedTransaction = bankTransactionRepository.save(transaction);

        return bankTransactionMapper.toResponse(savedTransaction);
    }
}