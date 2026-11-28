
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.entity.Permission;
import com.davidandredaniel.springbootaula01.entity.Role;
import com.davidandredaniel.springbootaula01.repository.PermissionRepository;
import com.davidandredaniel.springbootaula01.repository.RoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository) {

        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    // Criar papel
    public Role criar(String nome, String descricao) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do papel é obrigatório."
            );
        }

        nome = nome.trim();

        if (roleRepository.existsByNome(nome)) {
            throw new IllegalArgumentException(
                    "Já existe um papel com este nome."
            );
        }

        Role role = new Role(nome, descricao);

        return roleRepository.save(role);
    }

    // Listar todos os papéis
    @Transactional(readOnly = true)
    public List<Role> listarTodos() {
        return roleRepository.findAll();
    }

    // Procurar papel pelo ID
    @Transactional(readOnly = true)
    public Role buscarPorId(Long id) {

        return roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Papel não encontrado."
                ));
    }

    // Actualizar papel
    public Role actualizar(
            Long id,
            String nome,
            String descricao) {

        Role role = buscarPorId(id);

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do papel é obrigatório."
            );
        }

        nome = nome.trim();

        boolean nomeEmUso = roleRepository.findByNome(nome)
                .filter(existente ->
                        !existente.getId().equals(role.getId()))
                .isPresent();

        if (nomeEmUso) {
            throw new IllegalArgumentException(
                    "Já existe outro papel com este nome."
            );
        }

        role.setNome(nome);
        role.setDescricao(descricao);

        return roleRepository.save(role);
    }

    // Atribuir permissão ao papel
    public Role adicionarPermissao(
            Long roleId,
            String codigoPermissao) {

        Role role = buscarPorId(roleId);

        Permission permission = permissionRepository
                .findByCodigo(codigoPermissao)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Permissão não encontrada."
                ));

        boolean jaAssociada = role.getPermissions()
                .stream()
                .anyMatch(p -> p.getId().equals(permission.getId()));

        if (!jaAssociada) {
            role.adicionarPermission(permission);
        }

        return roleRepository.save(role);
    }

    // Remover permissão do papel
    public Role removerPermissao(
            Long roleId,
            String codigoPermissao) {

        Role role = buscarPorId(roleId);

        Permission permission = permissionRepository
                .findByCodigo(codigoPermissao)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Permissão não encontrada."
                ));

        role.getPermissions().removeIf(
                p -> p.getId().equals(permission.getId())
        );

        return roleRepository.save(role);
    }

    // Desactivar papel
    public Role desactivar(Long id) {

        Role role = buscarPorId(id);

        role.setActivo(false);

        return roleRepository.save(role);
    }
}
