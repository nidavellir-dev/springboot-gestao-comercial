
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.dto.UsuarioResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Role;
import com.davidandredaniel.springbootaula01.entity.Usuario;
import com.davidandredaniel.springbootaula01.mapper.UsuarioMapper;
import com.davidandredaniel.springbootaula01.repository.RoleRepository;
import com.davidandredaniel.springbootaula01.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UsuarioService {

    private static final String ROLE_ADMIN = "ADMIN";

    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Criar utilizador
    public Usuario criar(String nome, String email, String password) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O email é obrigatório.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "A palavra-passe deve possuir pelo menos 8 caracteres."
            );
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Já existe um utilizador com este email."
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        Usuario usuario = new Usuario(
                nome.trim(),
                email,
                passwordHash
        );

        return usuarioRepository.save(usuario);
    }

    // Criar utilizador e devolver DTO
    public UsuarioResponseDTO criarDTO(
            String nome,
            String email,
            String password) {

        Usuario usuario = criar(nome, email, password);

        return UsuarioMapper.paraResponseDTO(usuario);
    }

    // Listar utilizadores
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // Listar utilizadores e devolver DTOs
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodosDTO() {

        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioMapper::paraResponseDTO)
                .toList();
    }

    // Procurar utilizador pelo ID
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizador não encontrado."
                ));
    }

    // Procurar utilizador pelo ID e devolver DTO
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorIdDTO(Long id) {

        Usuario usuario = buscarPorId(id);

        return UsuarioMapper.paraResponseDTO(usuario);
    }

    // Procurar utilizador pelo email
    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {

        return usuarioRepository.findByEmail(
                        email.trim().toLowerCase(Locale.ROOT)
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizador não encontrado."
                ));
    }

    // Actualizar dados
    public Usuario actualizar(
            Long id,
            String nome,
            String email) {

        Usuario usuario = buscarPorId(id);

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O email é obrigatório.");
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        boolean emailEmUso = usuarioRepository.findByEmail(email)
                .filter(existente ->
                        !existente.getId().equals(usuario.getId()))
                .isPresent();

        if (emailEmUso) {
            throw new IllegalArgumentException(
                    "Este email já está associado a outro utilizador."
            );
        }

        usuario.setNome(nome.trim());
        usuario.setEmail(email);

        return usuarioRepository.save(usuario);
    }

    // Actualizar dados e devolver DTO
    public UsuarioResponseDTO actualizarDTO(
            Long id,
            String nome,
            String email) {

        Usuario usuario = actualizar(id, nome, email);

        return UsuarioMapper.paraResponseDTO(usuario);
    }

    // Atribuir papel
    public Usuario adicionarRole(Long usuarioId, Long roleId) {

        bloquearRoleAdmin();

        Usuario usuario = buscarPorId(usuarioId);

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Papel não encontrado."
                ));

        if (!Boolean.TRUE.equals(role.getActivo())) {
            throw new IllegalArgumentException(
                    "Não é possível atribuir um papel inactivo."
            );
        }

        boolean jaPossuiRole = usuario.getRoles().stream()
                .anyMatch(r -> r.getId().equals(role.getId()));

        if (jaPossuiRole) {
            return usuario;
        }

        usuario.adicionarRole(role);

        return usuarioRepository.save(usuario);
    }

    // Atribuir papel e devolver DTO
    public UsuarioResponseDTO adicionarRoleDTO(
            Long usuarioId,
            Long roleId) {

        Usuario usuario = adicionarRole(usuarioId, roleId);

        return UsuarioMapper.paraResponseDTO(usuario);
    }

    // Remover papel
    public Usuario removerRole(Long usuarioId, Long roleId) {

        bloquearRoleAdmin();

        Usuario usuario = buscarPorId(usuarioId);

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Papel não encontrado."
                ));

        boolean possuiRole = usuario.getRoles().stream()
                .anyMatch(r -> r.getId().equals(role.getId()));

        if (!possuiRole) {
            return usuario;
        }

        boolean estaARemoverAdmin =
                ROLE_ADMIN.equalsIgnoreCase(role.getNome());

        if (estaARemoverAdmin
                && Boolean.TRUE.equals(usuario.getActivo())) {

            protegerUltimoAdministrador();
        }

        usuario.removerRole(role);

        return usuarioRepository.save(usuario);
    }

    // Remover papel e devolver DTO
    public UsuarioResponseDTO removerRoleDTO(
            Long usuarioId,
            Long roleId) {

        Usuario usuario = removerRole(usuarioId, roleId);

        return UsuarioMapper.paraResponseDTO(usuario);
    }

    // Desactivar utilizador
    public Usuario desactivar(Long id) {

        bloquearRoleAdmin();

        Usuario usuario = buscarPorId(id);

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            return usuario;
        }

        boolean eAdministrador = usuario.getRoles().stream()
                .anyMatch(role ->
                        ROLE_ADMIN.equalsIgnoreCase(role.getNome()));

        if (eAdministrador) {
            protegerUltimoAdministrador();
        }

        usuario.setActivo(false);

        return usuarioRepository.save(usuario);
    }

    // Desactivar utilizador e devolver DTO
    public UsuarioResponseDTO desactivarDTO(Long id) {

        Usuario usuario = desactivar(id);

        return UsuarioMapper.paraResponseDTO(usuario);
    }

    // Bloqueia a role ADMIN durante operações administrativas críticas.
    private void bloquearRoleAdmin() {

        roleRepository.findByNomeComBloqueio(ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException(
                        "A role ADMIN não está configurada no sistema."
                ));
    }

    // Impede remover ou desactivar o último administrador activo.
    private void protegerUltimoAdministrador() {

        long administradoresActivos =
                usuarioRepository.contarUtilizadoresActivosComRole(
                        ROLE_ADMIN
                );

        if (administradoresActivos <= 1) {
            throw new IllegalStateException(
                    "Não é possível realizar esta operação: "
                            + "o sistema precisa de pelo menos um "
                            + "administrador activo."
            );
        }
    }
}
