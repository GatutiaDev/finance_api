package com.portfolio.finance.controller;

import com.portfolio.finance.dto.request.TransactionFilterDTO;
import com.portfolio.finance.dto.request.TransactionRequestDTO;
import com.portfolio.finance.dto.response.TransactionResponseDTO;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {


    private final TransactionService service;


    @PostMapping
    public ResponseEntity<TransactionResponseDTO> create(@RequestBody @Valid TransactionRequestDTO dados, @AuthenticationPrincipal User user){

        var transaction = service.createTransaction(dados, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);

    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponseDTO>> listaTransaction(
            @PageableDefault(size = 20, sort = "transactionDate", direction = Sort.Direction.DESC) Pageable pageable, @AuthenticationPrincipal User user,
            @ParameterObject TransactionFilterDTO filtro
            ){
        return ResponseEntity.ok(service.listTransaction(pageable, user, filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> findTransactionById(@PathVariable Long id, @AuthenticationPrincipal User user){
        return ResponseEntity.ok(service.findTransactionByid(id, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> update(@PathVariable Long id, @RequestBody @Valid TransactionRequestDTO dados, @AuthenticationPrincipal User user){

        return ResponseEntity.ok(service.updateTransaction(id, dados, user));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal User user){

        service.deleteTransaction(id, user);

        return ResponseEntity.noContent().build();
    }

}
