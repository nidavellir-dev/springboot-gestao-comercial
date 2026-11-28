package com.davidandredaniel.springbootaula01.mapper;

import com.davidandredaniel.springbootaula01.dto.UsuarioResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Usuario;

import java.util.stream.Collectors;

public class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponseDTO paraResponseDTO(Usuario usuario) {

        var roles = usuario.getRoles()
                .stream()
                .map(role -> role.getNome())
                .collect(Collectors.toSet());

        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getActivo(),
                usuario.getDataCriacao(),
                roles
        );
    }
}