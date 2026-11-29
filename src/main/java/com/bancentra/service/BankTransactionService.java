package com.bancentra.service;

import com.bancentra.entity.OutboxEvent;
import com.bancentra.kafka.event.TransactionCompletedEvent;
import com.bancentra.repository.OutboxEventRepository;
import com.bancentra.dto.BankTransactionRequest;
import com.bancentra.dto.BankTransactionResponse;
import com.bancentra.entity.BankAccount;
import com.bancentra.entity.BankTransaction;
import com.bancentra.exception.BankAccountNotFoundException;
import com.bancentra.exception.SameAccountException;
import com.bancentra.mapper.BankTransactionMapper;
import com.bancentra.repository.BankAccountRepository;
import com.bancentra.repository.BankTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Gestisce i trasferimenti di denaro tra conti bancari.
 */
@Service
public class BankTransactionService {

    private final BankAccountRepository bankAccountRepository;
    private final BankTransactionRepository bankTransactionRepository;
    private final BankTransactionMapper bankTransactionMapper;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final BankUserService bankUserService;

    public BankTransactionService(
            BankAccountRepository bankAccountRepository,
            BankTransactionRepository bankTransactionRepository,
            BankTransactionMapper bankTransactionMapper,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper,
            BankUserService bankUserService) {

        this.bankAccountRepository = bankAccountRepository;
        this.bankTransactionRepository = bankTransactionRepository;
        this.bankTransactionMapper = bankTransactionMapper;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.bankUserService = bankUserService;
    }

    @Transactional
    public BankTransactionResponse transferMoney(BankTransactionRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("Autenticazione necessaria per effettuare un bonifico"
            );
        }

        bankUserService.verifyAccountOwnership(authentication.getName(), request.senderAccountId());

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

        TransactionCompletedEvent event = new TransactionCompletedEvent(
                savedTransaction.getId(),
                savedTransaction.getSenderAccount().getId(),
                savedTransaction.getReceiverAccount().getId(),
                savedTransaction.getAmount(),
                savedTransaction.getCreatedAt()
        );
        String payload = objectMapper.writeValueAsString(event);
        OutboxEvent outboxEvent = new OutboxEvent(
                "bancentra.transactions",
                savedTransaction.getSenderAccount().getId().toString(),
                payload
        );
        outboxEventRepository.save(outboxEvent);

        return bankTransactionMapper.toResponse(savedTransaction);
    }

    /**
     * Recupera una pagina di bonifici inviati e ricevuti da un conto.
     */
    @Transactional(readOnly = true)
    public Page<BankTransactionResponse> getAccountTransactions(Long accountId, Pageable pageable) {

        if (!bankAccountRepository.existsById(accountId)) {
            throw new BankAccountNotFoundException(accountId);
        }
        return bankTransactionRepository
                .findTransactionsByAccountId(accountId, pageable)
                .map(bankTransactionMapper::toResponse);
    }
}