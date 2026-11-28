
package com.davidandredaniel.springbootaula01.controller;

import com.davidandredaniel.springbootaula01.dto.AdminBootstrapRequestDTO;
import com.davidandredaniel.springbootaula01.mapper.UsuarioMapper;
import com.davidandredaniel.springbootaula01.dto.UsuarioResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Usuario;
import com.davidandredaniel.springbootaula01.service.AdminBootstrapService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/usuarios")
public class AdminBootstrapController {

    private final AdminBootstrapService adminBootstrapService;

    @Value("${app.bootstrap.secret:}")
    private String bootstrapSecretConfigurado;

    public AdminBootstrapController(
            AdminBootstrapService adminBootstrapService
    ) {
        this.adminBootstrapService = adminBootstrapService;
    }

    @PostMapping("/bootstrap")
    public ResponseEntity<UsuarioResponseDTO> criarPrimeiroAdministrador(
            @Valid @RequestBody AdminBootstrapRequestDTO request,
            @RequestHeader(
                    value = "X-Bootstrap-Secret",
                    required = false
            ) String bootstrapSecretRecebido
    ) {

        // 1. Verificar se o segredo está configurado
        if (bootstrapSecretConfigurado == null
                || bootstrapSecretConfigurado.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "O mecanismo de inicialização não está configurado."
            );
        }

        // 2. Verificar o segredo enviado pelo cliente
        if (bootstrapSecretRecebido == null || !MessageDigest.isEqual(
                bootstrapSecretConfigurado.getBytes(StandardCharsets.UTF_8),
                bootstrapSecretRecebido.getBytes(StandardCharsets.UTF_8)
        )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Segredo de inicialização inválido."
            );
        }

        // 3. Criar o primeiro administrador
        Usuario administrador = adminBootstrapService
                .criarPrimeiroAdministrador(
                        request.nome(),
                        request.email(),
                        request.password()
                );

        // 4. Converter para DTO de resposta
        UsuarioResponseDTO resposta =
                UsuarioMapper.paraResponseDTO(administrador);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }
}
