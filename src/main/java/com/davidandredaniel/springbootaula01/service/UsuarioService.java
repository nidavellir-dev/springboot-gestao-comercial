
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.entity.Role;
import com.davidandredaniel.springbootaula01.entity.Usuario;
import com.davidandredaniel.springbootaula01.repository.RoleRepository;
import com.davidandredaniel.springbootaula01.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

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
    public Usuario criar(
            String nome,
            String email,
            String password) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome é obrigatório."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O email é obrigatório."
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "A palavra-passe deve possuir pelo menos 8 caracteres."
            );
        }

        email = email.trim().toLowerCase();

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

    // Listar utilizadores
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // Procurar utilizador pelo ID
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizador não encontrado."
                ));
    }

    // Procurar utilizador pelo email
    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {

        return usuarioRepository.findByEmail(email.trim().toLowerCase())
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
            throw new IllegalArgumentException(
                    "O nome é obrigatório."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O email é obrigatório."
            );
        }

        email = email.trim().toLowerCase();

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

    // Atribuir papel
    public Usuario adicionarRole(Long usuarioId, Long roleId) {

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

        usuario.adicionarRole(role);

        return usuarioRepository.save(usuario);
    }

    // Remover papel
    public Usuario removerRole(Long usuarioId, Long roleId) {

        Usuario usuario = buscarPorId(usuarioId);

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Papel não encontrado."
                ));

        usuario.removerRole(role);

        return usuarioRepository.save(usuario);
    }

    // Desactivar utilizador
    public Usuario desactivar(Long id) {

        Usuario usuario = buscarPorId(id);

        usuario.setActivo(false);

        return usuarioRepository.save(usuario);
    }
}
