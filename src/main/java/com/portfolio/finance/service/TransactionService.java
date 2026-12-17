package com.portfolio.finance.service;

import com.portfolio.finance.dto.request.TransactionFilterDTO;
import com.portfolio.finance.dto.request.TransactionRequestDTO;
import com.portfolio.finance.dto.response.TransactionResponseDTO;
import com.portfolio.finance.entity.Account;
import com.portfolio.finance.entity.Category;
import com.portfolio.finance.entity.Transaction;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.enums.TransactionType;
import com.portfolio.finance.exception.ResourceNotFoundException;
import com.portfolio.finance.repository.AccountRepository;
import com.portfolio.finance.repository.CategoryRepository;
import com.portfolio.finance.repository.TransactionRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static com.portfolio.finance.repository.TransactionSpecification.*;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;

    private final AccountRepository accountRepository;

    private final CategoryRepository categoryRepository;

    @Transactional
    public TransactionResponseDTO createTransaction(TransactionRequestDTO dados, User user){
        Account account = verificationAccount(dados.accountId(), user.getId());
        Category category = verificationCategory(dados.categoryId(), user.getId());

        Transaction transaction = Transaction.builder().description(dados.description()).amount(dados.amount()).type(category.getType()).transactionDate(dados.transactionDate()).account(account).category(category).user(user).build();
        repository.save(transaction);

        return TransactionResponseDTO.from(transaction);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponseDTO> listTransaction(Pageable pageable, User user, TransactionFilterDTO filterDTO){
        var spec = Specification.where(doUsuario(user.getId()))
                .and(daConta(filterDTO.accountId()))
                .and(daCategoria(filterDTO.categoryId()))
                .and(doType(filterDTO.type()))
                .and(aPartirDe(filterDTO.from()))
                .and(ate(filterDTO.to()));

        return repository.findAll(spec, pageable).map(TransactionResponseDTO::from);
    }

    @Transactional(readOnly = true)
    public TransactionResponseDTO findTransactionByid(Long id, User user){
        return TransactionResponseDTO.from(repository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("id nao encontrado")));
    }

    @Transactional
    public TransactionResponseDTO updateTransaction(Long id,TransactionRequestDTO dados, User user){
        Account account = verificationAccount(dados.accountId(), user.getId());
        Category category = verificationCategory(dados.categoryId(), user.getId());

        Transaction transaction = repository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("transacao nao encontrada"));

        transaction.setDescription(dados.description());
        transaction.setAmount(dados.amount());
        transaction.setType(category.getType());
        transaction.setAccount(account);
        transaction.setCategory(category);
        transaction.setTransactionDate(dados.transactionDate());

        repository.save(transaction);

        return TransactionResponseDTO.from(transaction);
    }

    @Transactional
    public void deleteTransaction(Long id, User user){
       var delete =  repository.findByIdAndUserId(id, user.getId())
                       .orElseThrow(() -> new ResourceNotFoundException("transacao nao encontrada"));
        repository.delete(delete);
    }



    private Account verificationAccount(@NotNull Long accountId, Long userId) {
        return accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("conta não encontrada"));
    }

    private Category verificationCategory(@NotNull Long  categoryId, Long userId) {
        return categoryRepository.findVisible(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("categoria não encontrada"));
    }

}
