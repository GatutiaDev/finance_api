package com.portfolio.finance.repository;

import com.portfolio.finance.dto.response.CategoryTotalDTO;
import com.portfolio.finance.entity.Transaction;
import com.portfolio.finance.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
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

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.user.id = :userId AND t.type = :type
          AND t.transactionDate BETWEEN :from AND :to
        """)
    BigDecimal sumByType(@Param("userId") Long userId, @Param("type") TransactionType type,
                         @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
        SELECT new com.portfolio.finance.dto.response.CategoryTotalDTO(c.id, c.name, SUM(t.amount))
        FROM Transaction t JOIN t.category c
        WHERE t.user.id = :userId AND t.type = com.portfolio.finance.enums.TransactionType.EXPENSE
          AND t.transactionDate BETWEEN :from AND :to
        GROUP BY c.id, c.name
        ORDER BY SUM(t.amount) DESC
        """)
    List<CategoryTotalDTO> expensesByCategory(@Param("userId") Long userId,
                                              @Param("from") LocalDate from, @Param("to") LocalDate to);


    @Query("""
        SELECT COALESCE(SUM(CASE WHEN t.type = com.portfolio.finance.enums.TransactionType.INCOME
                                 THEN t.amount ELSE -t.amount END), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.transactionDate <= CURRENT_DATE
        """)
    BigDecimal sumBMovimentByUserId(@Param("userId") Long userId);
}
