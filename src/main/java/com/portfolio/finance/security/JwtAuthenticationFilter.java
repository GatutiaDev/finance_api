package com.portfolio.finance.security;

import com.portfolio.finance.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService service;

    @Autowired
    private UserRepository repository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        String tokenJwt = recuperarToken(request);

        if(tokenJwt != null){
            String subject;

            try{
                subject = service.getSubject(tokenJwt);

                var user = subject != null ? repository.findByEmail(subject) : null;

                if(user != null){
                    var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
            catch (RuntimeException ex){
                SecurityContextHolder.clearContext();
            }

        }


        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
    var authenticationToken = request.getHeader("Authorization");

    if(authenticationToken != null && authenticationToken.startsWith("Bearer ")){
        return authenticationToken.substring(7);
    }
    return null;
    }
}
