
package com.davidandredaniel.springbootaula01.service;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.davidandredaniel.springbootaula01.dto.auth.LoginResponseDTO;

/**
 * Serviço responsável pela autenticação dos utilizadores.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final Duration accessTokenExpiration;

    // Inicializa as dependências e a validade do token.
    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Value("${app.jwt.access-token-expiration}")
            Duration accessTokenExpiration) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.accessTokenExpiration = accessTokenExpiration;
    }

    /**
     * Valida as credenciais e gera o token JWT.
     */
    public LoginResponseDTO autenticar(String email, String password) {

        // Solicita ao Spring Security a validação das credenciais.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        // Gera o token para o utilizador autenticado.
        String token = jwtService.gerarAccessToken(authentication.getName());

        // Devolve o token e os dados da sua validade.
        return new LoginResponseDTO(
                token,
                "Bearer",
                accessTokenExpiration.toSeconds()
        );
    }
}
