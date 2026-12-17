package com.portfolio.finance.dto.request;

import com.portfolio.finance.enums.TransactionType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record TransactionFilterDTO(Long accountId,
                                   Long categoryId,
                                   TransactionType type,
                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
}
