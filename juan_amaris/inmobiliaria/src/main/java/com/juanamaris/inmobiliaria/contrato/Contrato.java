package com.juanamaris.inmobiliaria.contrato;

import com.juanamaris.inmobiliaria.model.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Contrato en preparación o ya generado. "datos" tiene información personal de varias personas: solo la ve quien lo creó,
 * no se escribe en logs y se borra sola (7 días sin generar, 30 días después de generado).
 */
@Entity
@Table(name = "contratos")
public class Contrato {

    public enum Estado { BORRADOR, GENERADO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Usuario usuario;

    /** Código al azar que sale en el PDF. */
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.BORRADOR;

    /** Respuestas en JSON; nulo cuando ya se borró el contenido. */
    @Column(length = 60000)
    private String datos;

    private LocalDateTime creado;
    private LocalDateTime actualizado;
    private LocalDateTime generado;
    @Column(length = 20) private String versionPlantilla;

    /** Prueba de los textos aceptados: código y huella SHA-256 de cada uno (sin IP). */
    private LocalDateTime datosAceptadosEn;
    @Column(length = 300) private String datosAceptados;
    private LocalDateTime usoAceptadoEn;
    @Column(length = 300) private String usoAceptado;

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public boolean isBorrador() { return estado == Estado.BORRADOR; }
    public String getDatos() { return datos; }
    public void setDatos(String datos) { this.datos = datos; }
    public LocalDateTime getCreado() { return creado; }
    public void setCreado(LocalDateTime creado) { this.creado = creado; }
    public LocalDateTime getActualizado() { return actualizado; }
    public void setActualizado(LocalDateTime actualizado) { this.actualizado = actualizado; }
    public LocalDateTime getGenerado() { return generado; }
    public void setGenerado(LocalDateTime generado) { this.generado = generado; }
    public String getVersionPlantilla() { return versionPlantilla; }
    public void setVersionPlantilla(String v) { this.versionPlantilla = v; }
    public LocalDateTime getDatosAceptadosEn() { return datosAceptadosEn; }
    public void setDatosAceptadosEn(LocalDateTime f) { this.datosAceptadosEn = f; }
    public String getDatosAceptados() { return datosAceptados; }
    public void setDatosAceptados(String s) { this.datosAceptados = s; }
    public LocalDateTime getUsoAceptadoEn() { return usoAceptadoEn; }
    public void setUsoAceptadoEn(LocalDateTime f) { this.usoAceptadoEn = f; }
    public String getUsoAceptado() { return usoAceptado; }
    public void setUsoAceptado(String s) { this.usoAceptado = s; }

    @Override public String toString() { return "Contrato[id=" + id + "]"; } // sin datos personales
}
