
package com.bancentra.mapper;

import com.bancentra.dto.BankAccountResponse;
import com.bancentra.entity.BankAccount;
import org.springframework.stereotype.Component;

/**
 * Converte un conto bancario nel relativo DTO di risposta.
 */
@Component
public class BankAccountMapper {

    public BankAccountResponse toResponse(BankAccount account) {
        return new BankAccountResponse(
                account.getId(),
                account.getIban(),
                account.getHolderName(),
                account.getBalance(),
                account.getCreatedAt()
        );
    }
}

