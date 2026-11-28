package com.davidandredaniel.springbootaula01.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record UsuarioResponseDTO(Long id,
                                 String nome,
                                 String email,
                                 boolean activo,
                                 LocalDateTime dataCriacao,
                                 Set<String> roles) {
}