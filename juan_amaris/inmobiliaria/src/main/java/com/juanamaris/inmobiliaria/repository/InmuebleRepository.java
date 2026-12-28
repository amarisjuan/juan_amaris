package com.juanamaris.inmobiliaria.repository;

import com.juanamaris.inmobiliaria.model.Inmueble;
import com.juanamaris.inmobiliaria.model.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface InmuebleRepository extends JpaRepository<Inmueble, Long>, JpaSpecificationExecutor<Inmueble> {

    List<Inmueble> findByPropietarioOrderByFechaPublicacionDesc(Usuario propietario);

    long countByActivoTrue();

    /** Para "Mis guardados": con todo lo que usa la tarjeta. */
    @EntityGraph(attributePaths = {"fotos", "propietario", "universidadCercana"})
    @org.springframework.data.jpa.repository.Query("select distinct i from Inmueble i where i.id in :ids")
    List<Inmueble> conDetalle(java.util.Collection<Long> ids);

    /** Cuántos inmuebles tiene cada propietario: [usuarioId, total]. Para la lista de usuarios del administrador. */
    @org.springframework.data.jpa.repository.Query("select i.propietario.id, count(i) from Inmueble i group by i.propietario.id")
    List<Object[]> contarPorPropietario();

    /** Inmuebles visibles de un anunciante (perfil público). */
    List<Inmueble> findByPropietarioAndActivoTrueAndEnRevisionFalseOrderByFechaPublicacionDesc(Usuario propietario);

    long countByEnRevisionTrue();

    @EntityGraph(attributePaths = {"fotos", "propietario", "universidadCercana"})
    @Query("select i from Inmueble i where i.id = :id")
    Optional<Inmueble> findDetalleById(Long id);

    @Query("select distinct i.ciudad from Inmueble i where i.activo = true order by i.ciudad")
    List<String> ciudadesConInmuebles();
}
