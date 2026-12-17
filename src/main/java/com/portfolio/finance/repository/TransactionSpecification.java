package com.portfolio.finance.repository;


import com.portfolio.finance.entity.Transaction;
import com.portfolio.finance.enums.TransactionType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class TransactionSpecification{

    public static Specification<Transaction> doUsuario(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Transaction> daConta(Long accountId) {
        return (root, query, cb) ->
                accountId == null ? null : cb.equal(root.get("account").get("id"), accountId);
    }

    public static Specification<Transaction> daCategoria(Long categoryId) {
        return (root, query, cb) ->
                categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Transaction> doType(TransactionType type) {
        return (root, query, cb) ->
                type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Transaction> aPartirDe(LocalDate from) {
        return (root, query, cb) ->
                from == null ? null : cb.greaterThanOrEqualTo(root.get("transactionDate"), from);
    }

    public static Specification<Transaction> ate(LocalDate to) {
        return (root, query, cb) ->
                to == null ? null : cb.lessThanOrEqualTo(root.get("transactionDate"), to);
    }

}
