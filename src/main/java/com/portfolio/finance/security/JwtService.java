package com.portfolio.finance.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.portfolio.finance.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String tokenSecret;

    @Value("${app.jwt.expiration-minutes}")
    private Long tempoExpiracao;

    public String gerarToken(User user){
        try {
            var algoritmo = Algorithm.HMAC256(tokenSecret);
            return JWT.create()
                    .withIssuer("API finance")
                    .withSubject(user.getEmail())
                    .withExpiresAt(gerarExpiracao())
                    .sign(algoritmo);
        } catch (JWTCreationException exception){
            throw new RuntimeException("erro ao gerrar token jwt", exception);
        }
    }


    public String getSubject(String tokenJWT){
        try {
            var algoritmo = Algorithm.HMAC256(tokenSecret);
            return JWT.require(algoritmo)
                    .withIssuer("API finance")
                    .build()
                    .verify(tokenJWT)
                    .getSubject();
        } catch (JWTVerificationException exception) {
            throw new RuntimeException("Token JWT inválido ou expirado!", exception);
        }
    }

    private Instant gerarExpiracao() {
        return Instant.now().plus(tempoExpiracao, ChronoUnit.MINUTES);
    }




}
