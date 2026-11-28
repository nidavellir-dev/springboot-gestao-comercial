
package com.davidandredaniel.springbootaula01.controller;

import com.davidandredaniel.springbootaula01.dto.UsuarioActualizarRequestDTO;
import com.davidandredaniel.springbootaula01.dto.UsuarioCriarRequestDTO;
import com.davidandredaniel.springbootaula01.dto.UsuarioResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Usuario;
import com.davidandredaniel.springbootaula01.mapper.UsuarioMapper;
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

        Usuario usuario = usuarioService.criar(
                dto.nome(),
                dto.email(),
                dto.password()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioMapper.paraResponseDTO(usuario));
    }

    // 2. Listar utilizadores
    @PreAuthorize("hasAuthority('usuario:consultar')")
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {

        List<UsuarioResponseDTO> usuarios = usuarioService.listarTodos()
                .stream()
                .map(UsuarioMapper::paraResponseDTO)
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    // 3. Consultar utilizador pelo ID
    @PreAuthorize("hasAuthority('usuario:consultar')")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(
            @PathVariable Long id) {

        Usuario usuario = usuarioService.buscarPorId(id);

        return ResponseEntity.ok(
                UsuarioMapper.paraResponseDTO(usuario)
        );
    }

    // 4. Actualizar utilizador
    @PreAuthorize("hasAuthority('usuario:actualizar')")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizarRequestDTO dto) {

        Usuario usuario = usuarioService.actualizar(
                id,
                dto.nome(),
                dto.email()
        );

        return ResponseEntity.ok(
                UsuarioMapper.paraResponseDTO(usuario)
        );
    }

    // 5. Atribuir role ao utilizador
    @PreAuthorize("hasAuthority('usuario:actualizar')")
    @PutMapping("/{usuarioId}/roles/{roleId}")
    public UsuarioResponseDTO adicionarRole(
            @PathVariable Long usuarioId,
            @PathVariable Long roleId) {

        Usuario usuario = usuarioService.adicionarRole(usuarioId, roleId);

        return UsuarioMapper.paraResponseDTO(usuario);
    }

    // 6. Desactivar utilizador
    @PreAuthorize("hasAuthority('usuario:desactivar')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<UsuarioResponseDTO> desactivar(
            @PathVariable Long id) {

        Usuario usuario = usuarioService.desactivar(id);

        return ResponseEntity.ok(
                UsuarioMapper.paraResponseDTO(usuario)
        );
    }
}
