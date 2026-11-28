
package com.davidandredaniel.springbootaula01.service;

import com.davidandredaniel.springbootaula01.entity.Permission;
import com.davidandredaniel.springbootaula01.repository.PermissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    public List<Permission> listarTodas() {
        return permissionRepository.findAll();
    }

    public Optional<Permission> buscarPorCodigo(String codigo) {
        return permissionRepository.findByCodigo(codigo);
    }
}
