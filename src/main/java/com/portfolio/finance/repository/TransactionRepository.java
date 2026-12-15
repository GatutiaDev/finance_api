package com.portfolio.finance.repository;

import com.portfolio.finance.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    /**
     * Usado junto com TransactionSpecifications para aplicar filtros dinâmicos
     * (conta, categoria, tipo, período) combinados com paginação.
     */

    boolean existsByAccountId(Long accountId);

    boolean existsByCategoryId(Long categoryId);

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    Page<Transaction> findAllByUserId(Long userId, Pageable pageable);

    @Query("""
        SELECT COALESCE(SUM(CASE WHEN t.type = com.portfolio.finance.enums.TransactionType.INCOME
                                 THEN t.amount ELSE -t.amount END), 0)
        FROM Transaction t
        WHERE t.account.id = :accountId
          AND t.transactionDate <= CURRENT_DATE
        """)
    BigDecimal sumByAccountId(@Param("accountId") Long accountId);
}
