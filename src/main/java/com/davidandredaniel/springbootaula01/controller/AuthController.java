
package com.davidandredaniel.springbootaula01.controller;

import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.davidandredaniel.springbootaula01.dto.auth.LoginRequestDTO;
import com.davidandredaniel.springbootaula01.dto.auth.LoginResponseDTO;
import com.davidandredaniel.springbootaula01.service.AuthService;

/**
 * Controller responsável pelo endpoint de autenticação.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    // Inicializa o serviço de autenticação.
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Autentica o funcionário e devolve o token JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequestDTO request) {

        try {
            LoginResponseDTO response = authService.autenticar(
                    request.getEmail(),
                    request.getPassword()
            );

            return ResponseEntity.ok(response);

        } catch (AuthenticationException exception) {

            // Devolve uma mensagem genérica para credenciais inválidas.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of(
                            "status", 401,
                            "error", "Unauthorized",
                            "mensagem", "Email ou palavra-passe inválidos."
                    )
            );
        }
    }
}
