package com.juanamaris.inmobiliaria.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Inmueble guardado por un usuario ("Mis guardados"). */
@Entity
@Table(name = "favoritos", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "inmueble_id"}))
public class Favorito {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Inmueble inmueble;

    private LocalDateTime fecha = LocalDateTime.now();

    protected Favorito() {}

    public Favorito(Usuario usuario, Inmueble inmueble) {
        this.usuario = usuario;
        this.inmueble = inmueble;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Inmueble getInmueble() { return inmueble; }
    public LocalDateTime getFecha() { return fecha; }
}
