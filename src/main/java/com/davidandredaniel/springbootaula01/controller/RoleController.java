
package com.davidandredaniel.springbootaula01.controller;

import com.davidandredaniel.springbootaula01.mapper.RoleMapper.RoleResponseDTO;
import com.davidandredaniel.springbootaula01.service.RoleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    // Criar role
    @PreAuthorize("hasAuthority('role:criar')")
    @PostMapping
    public ResponseEntity<RoleResponseDTO> criar(
            @Valid @RequestBody RoleRequestDTO dto) {

        RoleResponseDTO resposta = roleService.criar(
                dto.nome(),
                dto.descricao()
        );

        return ResponseEntity.status(201).body(resposta);
    }

    // Listar todas as roles
    @PreAuthorize("hasAuthority('role:consultar')")
    @GetMapping
    public ResponseEntity<List<RoleResponseDTO>> listarTodos() {

        return ResponseEntity.ok(roleService.listarTodos());
    }

    // Consultar role pelo ID
    @PreAuthorize("hasAuthority('role:consultar')")
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(roleService.buscarPorId(id));
    }

    // Actualizar dados da role
    @PreAuthorize("hasAuthority('role:actualizar')")
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RoleRequestDTO dto) {

        RoleResponseDTO resposta = roleService.actualizar(
                id,
                dto.nome(),
                dto.descricao()
        );

        return ResponseEntity.ok(resposta);
    }

    // Adicionar permissão à role
    @PreAuthorize("hasAuthority('role:gerir_permissoes')")
    @PutMapping("/{id}/permissoes/{codigoPermissao}")
    public ResponseEntity<RoleResponseDTO> adicionarPermissao(
            @PathVariable Long id,
            @PathVariable String codigoPermissao) {

        RoleResponseDTO resposta = roleService.adicionarPermissao(
                id,
                codigoPermissao
        );

        return ResponseEntity.ok(resposta);
    }

    // Remover permissão da role
    @PreAuthorize("hasAuthority('role:gerir_permissoes')")
    @DeleteMapping("/{id}/permissoes/{codigoPermissao}")
    public ResponseEntity<RoleResponseDTO> removerPermissao(
            @PathVariable Long id,
            @PathVariable String codigoPermissao) {

        RoleResponseDTO resposta = roleService.removerPermissao(
                id,
                codigoPermissao
        );

        return ResponseEntity.ok(resposta);
    }

    // Desactivar role
    @PreAuthorize("hasAuthority('role:desactivar')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<RoleResponseDTO> desactivar(
            @PathVariable Long id) {

        return ResponseEntity.ok(roleService.desactivar(id));
    }
}
