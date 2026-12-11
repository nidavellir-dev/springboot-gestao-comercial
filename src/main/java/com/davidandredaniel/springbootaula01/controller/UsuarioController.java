
package com.davidandredaniel.springbootaula01.controller;

import com.davidandredaniel.springbootaula01.dto.UsuarioActualizarRequestDTO;
import com.davidandredaniel.springbootaula01.dto.UsuarioCriarRequestDTO;
import com.davidandredaniel.springbootaula01.dto.UsuarioResponseDTO;
import com.davidandredaniel.springbootaula01.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // 1. Criar utilizador
    @PreAuthorize("hasAuthority('usuario:criar')")
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(
            @Valid @RequestBody UsuarioCriarRequestDTO dto) {

        UsuarioResponseDTO resposta = usuarioService.criarDTO(
                dto.nome(),
                dto.email(),
                dto.password()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resposta);
    }

    // 2. Listar utilizadores
    @PreAuthorize("hasAuthority('usuario:consultar')")
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {

        return ResponseEntity.ok(
                usuarioService.listarTodosDTO()
        );
    }

    // 3. Consultar utilizador pelo ID
    @PreAuthorize("hasAuthority('usuario:consultar')")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                usuarioService.buscarPorIdDTO(id)
        );
    }

    // 4. Actualizar utilizador
    @PreAuthorize("hasAuthority('usuario:actualizar')")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizarRequestDTO dto) {

        return ResponseEntity.ok(
                usuarioService.actualizarDTO(
                        id,
                        dto.nome(),
                        dto.email()
                )
        );
    }

    // 5. Atribuir role ao utilizador
    @PreAuthorize("hasAuthority('usuario:gerir_roles')")
    @PutMapping("/{usuarioId}/roles/{roleId}")
    public ResponseEntity<UsuarioResponseDTO> adicionarRole(
            @PathVariable Long usuarioId,
            @PathVariable Long roleId) {

        return ResponseEntity.ok(
                usuarioService.adicionarRoleDTO(usuarioId, roleId)
        );
    }

    // 6. Remover role do utilizador
    @PreAuthorize("hasAuthority('usuario:gerir_roles')")
    @DeleteMapping("/{usuarioId}/roles/{roleId}")
    public ResponseEntity<UsuarioResponseDTO> removerRole(
            @PathVariable Long usuarioId,
            @PathVariable Long roleId) {

        return ResponseEntity.ok(
                usuarioService.removerRoleDTO(usuarioId, roleId)
        );
    }

    // 7. Desactivar utilizador
    @PreAuthorize("hasAuthority('usuario:desactivar')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<UsuarioResponseDTO> desactivar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                usuarioService.desactivarDTO(id)
        );
    }
}
