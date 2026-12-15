package com.portfolio.finance.repository;

import com.portfolio.finance.entity.Category;
import com.portfolio.finance.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Categorias do usuário + categorias padrão do sistema (user_id nulo). */
    List<Category> findAllByUserIdOrUserIdIsNull(Long userId);

    List<Category> findAllByUserIdAndType(Long userId, TransactionType type);

    @Query("SELECT c FROM Category c WHERE c.id = :id AND (c.user.id = :userId OR c.user IS NULL)")
    Optional<Category> findVisible(@Param("id") Long id, @Param("userId") Long userId);

    Optional<Category> findByIdAndUserId(Long id, Long userID);

}
