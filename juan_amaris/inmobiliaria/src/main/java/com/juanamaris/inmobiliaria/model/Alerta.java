package com.juanamaris.inmobiliaria.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** "Avísame cuando haya algo así": criterios de búsqueda guardados que se revisan cada hora. */
@Entity
@Table(name = "alertas")
public class Alerta {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Usuario usuario;

    @Column(nullable = false, length = 80)
    private String ciudad;

    @ManyToOne(fetch = FetchType.LAZY)
    private Universidad universidad;

    @Enumerated(EnumType.STRING)
    private Operacion operacion;

    @Enumerated(EnumType.STRING)
    private TipoInmueble tipo;

    private Long precioMax;

    private LocalDateTime creada;
    /** Último correo enviado (máximo uno al día). */
    private LocalDateTime ultimoEnvio;
    /** Se avisa de inmuebles publicados después de esta fecha. */
    private LocalDateTime revisadaHasta;

    /** Huella SHA-256 del enlace para dejar de recibirla (el enlace no se guarda). */
    @Column(unique = true, length = 64)
    private String tokenHash;

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public Universidad getUniversidad() { return universidad; }
    public void setUniversidad(Universidad universidad) { this.universidad = universidad; }
    public Operacion getOperacion() { return operacion; }
    public void setOperacion(Operacion operacion) { this.operacion = operacion; }
    public TipoInmueble getTipo() { return tipo; }
    public void setTipo(TipoInmueble tipo) { this.tipo = tipo; }
    public Long getPrecioMax() { return precioMax; }
    public void setPrecioMax(Long precioMax) { this.precioMax = precioMax; }
    public LocalDateTime getCreada() { return creada; }
    public void setCreada(LocalDateTime creada) { this.creada = creada; }
    public LocalDateTime getUltimoEnvio() { return ultimoEnvio; }
    public void setUltimoEnvio(LocalDateTime ultimoEnvio) { this.ultimoEnvio = ultimoEnvio; }
    public LocalDateTime getRevisadaHasta() { return revisadaHasta; }
    public void setRevisadaHasta(LocalDateTime revisadaHasta) { this.revisadaHasta = revisadaHasta; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }

    /** Resumen para mostrar, ej. "Arriendo · Apartamento en Medellín, cerca de UdeA, hasta $900.000". */
    public String getResumen() {
        StringBuilder b = new StringBuilder();
        if (operacion != null) b.append(operacion.getEtiqueta());
        if (tipo != null) b.append(b.length() > 0 ? " · " : "").append(tipo.getEtiqueta());
        if (b.length() == 0) b.append("Inmuebles");
        b.append(" en ").append(ciudad);
        if (universidad != null) b.append(", cerca de ").append(universidad.getNombreCorto());
        if (precioMax != null) b.append(", hasta $").append(String.format(new java.util.Locale("es", "CO"), "%,d", precioMax).replace(',', '.'));
        return b.toString();
    }
}
