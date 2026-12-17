package com.portfolio.finance.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SummaryResponseDTO(LocalDate from, LocalDate to, BigDecimal totalBalance, BigDecimal totalIncome, BigDecimal totalExpense,BigDecimal result, List<CategoryTotalDTO> expensesByCategory) {
}
