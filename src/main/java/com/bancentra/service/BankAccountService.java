package com.bancentra.service;

import com.bancentra.dto.BankAccountRequest;
import com.bancentra.dto.BankAccountResponse;
import com.bancentra.entity.BankAccount;
import com.bancentra.exception.BankAccountNotFoundException;
import com.bancentra.exception.DuplicateIbanException;
import com.bancentra.exception.InvalidIbanException;
import com.bancentra.mapper.BankAccountMapper;
import com.bancentra.repository.BankAccountRepository;
import com.bancentra.validation.IbanValidator;
import org.springframework.stereotype.Service;

/**
 * Gestisce la creazione e il recupero dei conti bancari.
 */
@Service
public class BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final BankAccountMapper bankAccountMapper;
    private final IbanValidator ibanValidator;

    public BankAccountService(
            BankAccountRepository bankAccountRepository,
            BankAccountMapper bankAccountMapper,
            IbanValidator ibanValidator) {

        this.bankAccountRepository = bankAccountRepository;
        this.bankAccountMapper = bankAccountMapper;
        this.ibanValidator = ibanValidator;
    }

    public BankAccountResponse createAccount(BankAccountRequest request) {
        if (!ibanValidator.isValid(request.iban())) {
            throw new InvalidIbanException(request.iban());
        }
        if (bankAccountRepository.existsByIban(request.iban())) {
            throw new DuplicateIbanException(request.iban());        }
        BankAccount account = new BankAccount(
                request.iban(),
                request.holderName()
        );
        BankAccount savedAccount = bankAccountRepository.save(account);
        return bankAccountMapper.toResponse(savedAccount);
    }

    public BankAccountResponse getAccountById(Long id) {
        BankAccount account = bankAccountRepository.findById(id)
                .orElseThrow(() -> new BankAccountNotFoundException(id));

        return bankAccountMapper.toResponse(account);
    }






}

