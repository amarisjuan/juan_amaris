package com.juanamaris.inmobiliaria.repository;

import com.juanamaris.inmobiliaria.model.Favorito;
import com.juanamaris.inmobiliaria.model.Inmueble;
import com.juanamaris.inmobiliaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    Optional<Favorito> findByUsuarioAndInmueble(Usuario usuario, Inmueble inmueble);

    boolean existsByUsuarioIdAndInmuebleId(Long usuarioId, Long inmuebleId);

    @Query("select f.inmueble.id from Favorito f where f.usuario = :u order by f.fecha desc")
    List<Long> idsDe(Usuario u);

    @Modifying
    @Query("delete from Favorito f where f.inmueble = :i")
    void borrarDeInmueble(Inmueble i);

    @Modifying
    @Query("delete from Favorito f where f.usuario = :u")
    void borrarDeUsuario(Usuario u);
}
