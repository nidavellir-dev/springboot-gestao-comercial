package com.davidandredaniel.springbootaula01.repository;

import com.davidandredaniel.springbootaula01.entity.Permission;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PermissionRepository
        extends JpaRepository<Permission, Long> {

    Optional<Permission> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM Permission p
            WHERE p.codigo = :codigo
            """)
    Optional<Permission> buscarPorCodigoComBloqueio(
            @Param("codigo") String codigo
    );
}