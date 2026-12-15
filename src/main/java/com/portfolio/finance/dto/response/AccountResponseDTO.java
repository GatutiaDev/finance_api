package com.portfolio.finance.dto.response;

import com.portfolio.finance.entity.Account;
import com.portfolio.finance.enums.AccountType;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponseDTO(Long id, String name, AccountType type, BigDecimal initialBalance, Instant createdAt, BigDecimal currentBalance) {

    public static AccountResponseDTO from(Account account, BigDecimal movimento) {
        return new AccountResponseDTO(account.getId(), account.getName(), account.getType(), account.getInitialBalance(), account.getCreatedAt(), account.getInitialBalance().add(movimento));
    }


}
