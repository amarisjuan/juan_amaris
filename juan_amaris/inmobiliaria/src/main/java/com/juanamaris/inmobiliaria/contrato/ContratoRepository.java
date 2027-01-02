package com.juanamaris.inmobiliaria.contrato;

import com.juanamaris.inmobiliaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {

    List<Contrato> findByUsuarioOrderByActualizadoDesc(Usuario usuario);

    /** Siempre con el dueño: nadie puede abrir el contrato de otra cuenta cambiando el número. */
    Optional<Contrato> findByIdAndUsuarioId(Long id, Long usuarioId);

    long countByUsuarioIdAndEstado(Long usuarioId, Contrato.Estado estado);

    @Modifying
    @Query("delete from Contrato c where c.estado = com.juanamaris.inmobiliaria.contrato.Contrato.Estado.BORRADOR and c.actualizado < :limite")
    int borrarBorradores(LocalDateTime limite);

    @Modifying
    @Query("update Contrato c set c.datos = null where c.datos is not null and c.generado < :limite")
    int vaciarGenerados(LocalDateTime limite);

    @Modifying
    @Query("delete from Contrato c where c.usuario = :u")
    void borrarDeUsuario(Usuario u);
}
