package com.portfolio.finance.service;

import com.portfolio.finance.dto.response.SummaryResponseDTO;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.enums.TransactionType;
import com.portfolio.finance.exception.BadRequestException;
import com.portfolio.finance.repository.AccountRepository;
import com.portfolio.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionRepository transactionRepository;

    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public SummaryResponseDTO summary(LocalDate from, LocalDate to, User user){
        if(from == null){
            from = YearMonth.now().atDay(1);
        }
        if(to == null){
            to = YearMonth.now().atEndOfMonth();
        }
        if(from.isAfter(to)){
            throw new BadRequestException("A data inicial não pode ser posterior à final");
        }

        var totalIncome = transactionRepository.sumByType(user.getId(), TransactionType.INCOME, from, to);

        var totalExpense = transactionRepository.sumByType(user.getId(), TransactionType.EXPENSE, from, to);

        var result = totalIncome.subtract(totalExpense);

        var totalBalance = accountRepository.sumInitialBalance(user.getId()).add(transactionRepository.sumBMovimentByUserId(user.getId()));

        var lista = transactionRepository.expensesByCategory(user.getId(), from, to);

        return new SummaryResponseDTO(from, to, totalBalance, totalIncome, totalExpense, result, lista);
    }

}
