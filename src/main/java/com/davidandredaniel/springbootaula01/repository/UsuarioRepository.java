
package com.davidandredaniel.springbootaula01.repository;

import com.davidandredaniel.springbootaula01.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    // Conta os utilizadores activos que possuem determinada role.
    @Query("""
            SELECT COUNT(DISTINCT u)
            FROM Usuario u
            JOIN u.roles r
            WHERE r.nome = :nomeRole
              AND u.activo = true
            """)
    long contarUtilizadoresActivosComRole(
            @Param("nomeRole") String nomeRole
    );
}

