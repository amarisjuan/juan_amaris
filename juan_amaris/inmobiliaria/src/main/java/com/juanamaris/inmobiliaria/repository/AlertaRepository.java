package com.juanamaris.inmobiliaria.repository;

import com.juanamaris.inmobiliaria.model.Alerta;
import com.juanamaris.inmobiliaria.model.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    @EntityGraph(attributePaths = {"universidad"})
    List<Alerta> findByUsuarioOrderByCreadaDesc(Usuario usuario);

    long countByUsuario(Usuario usuario);

    @EntityGraph(attributePaths = {"usuario", "universidad"})
    Optional<Alerta> findByTokenHash(String tokenHash);

    @EntityGraph(attributePaths = {"usuario", "universidad"})
    @Query("select a from Alerta a")
    List<Alerta> todasConUsuario();

    @Modifying
    @Query("delete from Alerta a where a.usuario = :u")
    void borrarDeUsuario(Usuario u);
}
