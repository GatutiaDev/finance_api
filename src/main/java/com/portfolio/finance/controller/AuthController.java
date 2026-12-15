package com.portfolio.finance.controller;

import com.portfolio.finance.dto.request.LoginRequestDTO;
import com.portfolio.finance.dto.request.RegisterRequestDTO;
import com.portfolio.finance.dto.response.TokenResponse;
import com.portfolio.finance.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> registrar(@RequestBody @Valid RegisterRequestDTO dados) {

        var token = service.register(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(token);

    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequestDTO dados) {

        var token = service.login(dados);
        return ResponseEntity.ok().body(token);

    }


}
