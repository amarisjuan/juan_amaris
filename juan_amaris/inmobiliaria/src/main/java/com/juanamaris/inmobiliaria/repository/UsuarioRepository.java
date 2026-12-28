package com.juanamaris.inmobiliaria.repository;

import com.juanamaris.inmobiliaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByFechaRegistroAfter(java.time.LocalDateTime desde);
    java.util.Optional<com.juanamaris.inmobiliaria.model.Usuario> findByGoogleId(String googleId);
}
