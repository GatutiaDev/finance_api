package com.portfolio.finance.service;


import com.portfolio.finance.dto.request.LoginRequestDTO;
import com.portfolio.finance.dto.request.RegisterRequestDTO;
import com.portfolio.finance.dto.response.TokenResponse;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.exception.EmailAlreadyInUseException;
import com.portfolio.finance.repository.UserRepository;
import com.portfolio.finance.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    public TokenResponse register(RegisterRequestDTO dados){
        var emailExists = repository.existsByEmail(dados.email());
        if(emailExists){
            throw new EmailAlreadyInUseException("Email já cadastrado!");
        }

        var user = User.builder().name(dados.name()).email(dados.email()).passwordHash(passwordEncoder.encode(dados.password())).build();

        repository.save(user);
        return new TokenResponse(jwtService.gerarToken(user));
    }

    public TokenResponse login(LoginRequestDTO dados){
        var login = new UsernamePasswordAuthenticationToken(dados.email(), dados.password());

        var authentication = authenticationManager.authenticate(login);

        return new TokenResponse(jwtService.gerarToken((User) authentication.getPrincipal()));

    }

}
