
package com.davidandredaniel.springbootaula01.mapper;

import com.davidandredaniel.springbootaula01.entity.Role;

import java.util.Set;
import java.util.stream.Collectors;

public class RoleMapper {

    private RoleMapper() {
    }

    public static RoleResponseDTO paraResponseDTO(Role role) {

        Set<String> permissoes = role.getPermissions()
                .stream()
                .map(permission -> permission.getCodigo())
                .collect(Collectors.toSet());

        return new RoleResponseDTO(
                role.getId(),
                role.getNome(),
                role.getDescricao(),
                role.getActivo(),
                permissoes
        );
    }

    public record RoleResponseDTO(
            Long id,
            String nome,
            String descricao,
            boolean activo,
            Set<String> permissoes
    ) {
    }
}
