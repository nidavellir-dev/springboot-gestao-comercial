
package com.davidandredaniel.springbootaula01.controller;

import com.davidandredaniel.springbootaula01.entity.Permission;
import com.davidandredaniel.springbootaula01.entity.Role;
import com.davidandredaniel.springbootaula01.service.RoleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    // DTO para criação e actualização
    public record RoleRequestDTO(
            @NotBlank(message = "O nome da role é obrigatório.")
            String nome,
            String descricao
    ) {
    }

    // DTO de resposta
    public record RoleResponseDTO(
            Long id,
            String nome,
            String descricao,
            boolean activo,
            Set<String> permissoes
    ) {
    }

    // Converter entidade para DTO
    private RoleResponseDTO converterParaDTO(Role role) {

        Set<String> permissoes = role.getPermissions()
                .stream()
                .map(Permission::getCodigo)
                .collect(Collectors.toSet());

        return new RoleResponseDTO(
                role.getId(),
                role.getNome(),
                role.getDescricao(),
                role.getActivo(),
                permissoes
        );
    }

    // 1. Criar role
    @PreAuthorize("hasAuthority('role:criar')")
    @PostMapping
    public ResponseEntity<RoleResponseDTO> criar(
            @Valid @RequestBody RoleRequestDTO dto) {

        Role role = roleService.criar(
                dto.nome(),
                dto.descricao()
        );

        return ResponseEntity.status(201)
                .body(converterParaDTO(role));
    }

    // 2. Listar todas as roles
    @PreAuthorize("hasAuthority('role:consultar')")
    @GetMapping
    public ResponseEntity<List<RoleResponseDTO>> listarTodos() {

        List<RoleResponseDTO> roles = roleService.listarTodos()
                .stream()
                .map(this::converterParaDTO)
                .toList();

        return ResponseEntity.ok(roles);
    }

    // 3. Consultar role pelo ID
    @PreAuthorize("hasAuthority('role:consultar')")
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> buscarPorId(
            @PathVariable Long id) {

        Role role = roleService.buscarPorId(id);

        return ResponseEntity.ok(converterParaDTO(role));
    }

    // 4. Actualizar role
    @PreAuthorize("hasAuthority('role:actualizar')")
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RoleRequestDTO dto) {

        Role role = roleService.actualizar(
                id,
                dto.nome(),
                dto.descricao()
        );

        return ResponseEntity.ok(converterParaDTO(role));
    }

    // 5. Adicionar permissão à role
    @PreAuthorize("hasAuthority('role:actualizar')")
    @PutMapping("/{id}/permissoes/{codigoPermissao}")
    public ResponseEntity<RoleResponseDTO> adicionarPermissao(
            @PathVariable Long id,
            @PathVariable String codigoPermissao) {

        Role role = roleService.adicionarPermissao(
                id,
                codigoPermissao
        );

        return ResponseEntity.ok(converterParaDTO(role));
    }

    // 6. Remover permissão da role
    @PreAuthorize("hasAuthority('role:actualizar')")
    @DeleteMapping("/{id}/permissoes/{codigoPermissao}")
    public ResponseEntity<RoleResponseDTO> removerPermissao(
            @PathVariable Long id,
            @PathVariable String codigoPermissao) {

        Role role = roleService.removerPermissao(
                id,
                codigoPermissao
        );

        return ResponseEntity.ok(converterParaDTO(role));
    }

    // 7. Desactivar role
    @PreAuthorize("hasAuthority('role:desactivar')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<RoleResponseDTO> desactivar(
            @PathVariable Long id) {

        Role role = roleService.desactivar(id);

        return ResponseEntity.ok(converterParaDTO(role));
    }
}
