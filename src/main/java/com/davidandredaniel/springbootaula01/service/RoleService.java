
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.entity.Permission;
import com.davidandredaniel.springbootaula01.entity.Role;
import com.davidandredaniel.springbootaula01.mapper.RoleMapper;
import com.davidandredaniel.springbootaula01.mapper.RoleMapper.RoleResponseDTO;
import com.davidandredaniel.springbootaula01.repository.PermissionRepository;
import com.davidandredaniel.springbootaula01.repository.RoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RoleService {

    private static final String ROLE_ADMIN = "ADMIN";

    private static final String PERMISSAO_GERIR_PERMISSOES =
            "role:gerir_permissoes";

    private static final String PERMISSAO_GERIR_ROLES_UTILIZADORES =
            "usuario:gerir_roles";

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository) {

        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    // Criar role
    public RoleResponseDTO criar(String nome, String descricao) {

        bloquearRoleAdmin();

        validarNome(nome);

        nome = nome.trim();

        if (ROLE_ADMIN.equalsIgnoreCase(nome)) {
            throw new IllegalArgumentException(
                    "O nome ADMIN está reservado."
            );
        }

        if (roleRepository.existsByNome(nome)) {
            throw new IllegalArgumentException(
                    "Já existe um papel com este nome."
            );
        }

        Role role = new Role(nome, descricao);

        return RoleMapper.paraResponseDTO(
                roleRepository.save(role)
        );
    }

    // Listar roles
    @Transactional(readOnly = true)
    public List<RoleResponseDTO> listarTodos() {

        return roleRepository.findAll()
                .stream()
                .map(RoleMapper::paraResponseDTO)
                .toList();
    }

    // Procurar entidade role pelo ID
    @Transactional(readOnly = true)
    public Role buscarEntidadePorId(Long id) {

        return roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Papel não encontrado."
                ));
    }

    // Consultar role pelo ID
    @Transactional(readOnly = true)
    public RoleResponseDTO buscarPorId(Long id) {

        Role role = buscarEntidadePorId(id);

        return RoleMapper.paraResponseDTO(role);
    }

    // Actualizar dados da role
    public RoleResponseDTO actualizar(
            Long id,
            String nome,
            String descricao) {

        bloquearRoleAdmin();

        Role role = buscarEntidadePorId(id);

        validarNome(nome);

        nome = nome.trim();

        boolean eAdmin = eRoleAdmin(role);

        if (eAdmin && !ROLE_ADMIN.equalsIgnoreCase(nome)) {
            throw new IllegalArgumentException(
                    "Não é permitido alterar o nome da role ADMIN."
            );
        }

        if (!eAdmin && ROLE_ADMIN.equalsIgnoreCase(nome)) {
            throw new IllegalArgumentException(
                    "O nome ADMIN está reservado."
            );
        }

        boolean nomeEmUso = roleRepository.findByNome(nome)
                .filter(existente ->
                        !existente.getId().equals(role.getId()))
                .isPresent();

        if (nomeEmUso) {
            throw new IllegalArgumentException(
                    "Já existe um papel com este nome."
            );
        }

        role.setNome(nome);
        role.setDescricao(descricao);

        Role roleActualizada = roleRepository.save(role);

        return RoleMapper.paraResponseDTO(roleActualizada);
    }

    // Adicionar permissão à role
    public RoleResponseDTO adicionarPermissao(
            Long roleId,
            String codigoPermissao) {

        bloquearRoleAdmin();

        Role role = buscarEntidadePorId(roleId);

        validarRoleActiva(role);

        Permission permission = permissionRepository
                .findByCodigo(codigoPermissao)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Permissão não encontrada."
                ));

        boolean jaAssociada = role.getPermissions().stream()
                .anyMatch(p ->
                        p.getId().equals(permission.getId()));

        if (!jaAssociada) {
            role.adicionarPermission(permission);
        }

        Role roleActualizada = roleRepository.save(role);

        return RoleMapper.paraResponseDTO(roleActualizada);
    }

    // Remover permissão da role
    public RoleResponseDTO removerPermissao(
            Long roleId,
            String codigoPermissao) {

        bloquearRoleAdmin();

        Role role = buscarEntidadePorId(roleId);
        validarRoleActiva(role);
        Permission permission = permissionRepository
                .findByCodigo(codigoPermissao)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Permissão não encontrada."
                ));

        if (eRoleAdmin(role)
                && ePermissaoEssencial(codigoPermissao)) {

            throw new IllegalArgumentException(
                    "Não é permitido remover esta permissão "
                            + "da role ADMIN."
            );
        }

        role.removerPermission(permission);

        Role roleActualizada = roleRepository.save(role);

        return RoleMapper.paraResponseDTO(roleActualizada);
    }

    // Desactivar role
    public RoleResponseDTO desactivar(Long id) {

        bloquearRoleAdmin();

        Role role = buscarEntidadePorId(id);

        if (eRoleAdmin(role)) {
            throw new IllegalArgumentException(
                    "Não é permitido desactivar a role ADMIN."
            );
        }

        if (!Boolean.TRUE.equals(role.getActivo())) {
            return RoleMapper.paraResponseDTO(role);
        }

        role.setActivo(false);

        Role roleDesactivada = roleRepository.save(role);

        return RoleMapper.paraResponseDTO(roleDesactivada);
    }

    // Bloqueia a role ADMIN durante operações administrativas.
    private void bloquearRoleAdmin() {

        roleRepository.findByNomeComBloqueio(ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException(
                        "A role ADMIN não está configurada no sistema."
                ));
    }

    // Verifica se a role é a ADMIN.
    private boolean eRoleAdmin(Role role) {
        return ROLE_ADMIN.equalsIgnoreCase(role.getNome());
    }

    // Identifica permissões necessárias à gestão administrativa.
    private boolean ePermissaoEssencial(String codigo) {

        return PERMISSAO_GERIR_PERMISSOES.equals(codigo)
                || PERMISSAO_GERIR_ROLES_UTILIZADORES.equals(codigo);
    }

    // Impede alterações em roles inactivas.
    private void validarRoleActiva(Role role) {

        if (!Boolean.TRUE.equals(role.getActivo())) {
            throw new IllegalArgumentException(
                    "Não é possível alterar permissões "
                            + "de uma role inactiva."
            );
        }
    }

    // Valida o nome da role.
    private void validarNome(String nome) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do papel é obrigatório."
            );
        }

        if (nome.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "O nome do papel não pode ultrapassar 100 caracteres."
            );
        }
    }
}
