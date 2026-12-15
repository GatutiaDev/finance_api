package com.portfolio.finance.dto.response;

import com.portfolio.finance.entity.Transaction;
import com.portfolio.finance.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TransactionResponseDTO(Long id,
                                     String description,
                                     BigDecimal amount,
                                     TransactionType type,
                                     LocalDate transactionDate,
                                     Long accountId,
                                     Long categoryId,
                                     Instant createdAt
                                     ) {
    public static TransactionResponseDTO from(Transaction transaction){
        return new TransactionResponseDTO(transaction.getId(), transaction.getDescription(), transaction.getAmount(), transaction.getType(), transaction.getTransactionDate(), transaction.getAccount().getId(), transaction.getCategory().getId(), transaction.getCreatedAt());
    }

}
