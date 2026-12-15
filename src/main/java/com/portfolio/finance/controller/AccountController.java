package com.portfolio.finance.controller;

import com.portfolio.finance.dto.request.AccountRequestDTO;
import com.portfolio.finance.dto.response.AccountResponseDTO;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService service;


    @PostMapping
    public ResponseEntity<AccountResponseDTO> create(@RequestBody @Valid AccountRequestDTO dados,@AuthenticationPrincipal User user){
        AccountResponseDTO response = service.create(dados, user);

        return  ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponseDTO>> list(@AuthenticationPrincipal User user){
        List<AccountResponseDTO> response = service.list(user);

        return  ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> findId(@PathVariable Long id, @AuthenticationPrincipal User user) {
        AccountResponseDTO response = service.findById(id, user);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> update(@PathVariable Long id,@RequestBody @Valid AccountRequestDTO dados, @AuthenticationPrincipal User user){
        AccountResponseDTO response = service.update(id, dados, user);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,@AuthenticationPrincipal User user){
        service.delete(id, user);
        return ResponseEntity.noContent().build();
    }

}
