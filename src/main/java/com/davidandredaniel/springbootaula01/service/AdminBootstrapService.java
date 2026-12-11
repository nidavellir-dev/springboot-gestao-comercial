
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.dto.UsuarioResponseDTO;
import com.davidandredaniel.springbootaula01.entity.Role;
import com.davidandredaniel.springbootaula01.entity.Usuario;
import com.davidandredaniel.springbootaula01.mapper.UsuarioMapper;
import com.davidandredaniel.springbootaula01.repository.PermissionRepository;
import com.davidandredaniel.springbootaula01.repository.RoleRepository;
import com.davidandredaniel.springbootaula01.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminBootstrapService {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    public AdminBootstrapService(
            PermissionRepository permissionRepository,
            RoleRepository roleRepository,
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService
    ) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
    }

    // Criar o primeiro administrador e devolver o DTO.
    @Transactional
    public UsuarioResponseDTO criarPrimeiroAdministrador(
            String nome,
            String email,
            String password
    ) {

        // 1. Obter o bloqueio exclusivo da permissão.
        permissionRepository.buscarPorCodigoComBloqueio("produto:consultar")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Permissão de controlo não encontrada."
                        )
                );

        // 2. Verificar se já existe algum utilizador.
        if (usuarioRepository.count() > 0) {
            throw new IllegalStateException(
                    "O sistema já foi inicializado."
            );
        }

        // 3. Procurar a role ADMIN criada pela V9.
        Role roleAdmin = roleRepository.findByNome("ADMIN")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "A role ADMIN não foi encontrada."
                        )
                );

        // 4. Criar o utilizador.
        Usuario administrador = usuarioService.criar(
                nome,
                email,
                password
        );

        // 5. Atribuir a role ADMIN.
        usuarioService.adicionarRole(
                administrador.getId(),
                roleAdmin.getId()
        );

        // 6. Recuperar o utilizador com as roles actualizadas.
        Usuario resultado = usuarioService.buscarPorId(
                administrador.getId()
        );

        // 7. Converter para DTO dentro da transacção.
        return UsuarioMapper.paraResponseDTO(resultado);
    }
}
