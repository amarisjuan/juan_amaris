package com.juanamaris.inmobiliaria.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre completo (nombres + apellidos). Solo para uso interno y del administrador: no se publica. */
    @Size(max = 160)
    private String nombre;

    @NotBlank(message = "Escribe tu nombre")
    @Size(max = 60)
    private String nombres;

    @NotBlank(message = "Escribe tus apellidos")
    @Size(max = 60)
    private String apellidos;

    /** Si es empresa (registró NIT), se muestra la razón social completa. */
    @org.hibernate.annotations.ColumnDefault("false")
    private boolean empresa;

    /** Cuenta bloqueada por el administrador: no puede ingresar y sus anuncios no se muestran. */
    @org.hibernate.annotations.ColumnDefault("false")
    private boolean bloqueado;

    @NotBlank(message = "Escribe tu correo")
    @Email(message = "Correo no válido")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Escribe tu celular")
    @Pattern(regexp = "3\\d{9}", message = "Celular colombiano de 10 dígitos, ej. 3001234567")
    private String celular;

    @Column(nullable = false)
    private String password;

    private String rol = "USER";

    private java.time.LocalDateTime fechaRegistro;

    /** Identificador de la cuenta de Google unida ("sub" de Google). Nunca se muestra. */
    @Column(unique = true, length = 64)
    private String googleId;

    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }

    /** Última vez que se cambió la contraseña: las sesiones abiertas antes de esa hora se cierran. */
    private java.time.LocalDateTime credencialesCambiadasEn;

    // Prueba de la autorización de datos (Decreto 1377 de 2013, art. 8). Sin IP.
    private java.time.LocalDateTime fechaAutorizacion;
    @Column(length = 10) private String versionPolitica;
    @Column(length = 20) private String canalAutorizacion;
    @Column(length = 64) private String textoAutorizacionHash;
    private java.time.LocalDateTime fechaRevocacion;

    /** Cuando la persona eliminó su cuenta desde "Mi cuenta" (los datos quedan anonimizados). */
    private java.time.LocalDateTime eliminadaEn;
    public java.time.LocalDateTime getEliminadaEn() { return eliminadaEn; }
    public void setEliminadaEn(java.time.LocalDateTime v) { this.eliminadaEn = v; }

    // Prueba de la autorización APARTE para alertas por correo (AutorizacionAlertas). Sin IP.
    private java.time.LocalDateTime alertasAutorizadasEn;
    private String alertasVersionPolitica;
    private String alertasVersionTexto;
    private String alertasTextoHash;
    private java.time.LocalDateTime alertasRevocadasEn;
    private String alertasMedioRevocacion;
    /** Versión de la política cuyo aviso de cambio ya vio (para no repetirlo). */
    private String avisoPoliticaVisto;
    public String getAvisoPoliticaVisto() { return avisoPoliticaVisto; }
    public void setAvisoPoliticaVisto(String v) { this.avisoPoliticaVisto = v; }
    public java.time.LocalDateTime getAlertasAutorizadasEn() { return alertasAutorizadasEn; }
    public void setAlertasAutorizadasEn(java.time.LocalDateTime v) { this.alertasAutorizadasEn = v; }
    public String getAlertasVersionPolitica() { return alertasVersionPolitica; }
    public void setAlertasVersionPolitica(String v) { this.alertasVersionPolitica = v; }
    public String getAlertasVersionTexto() { return alertasVersionTexto; }
    public void setAlertasVersionTexto(String v) { this.alertasVersionTexto = v; }
    public String getAlertasTextoHash() { return alertasTextoHash; }
    public void setAlertasTextoHash(String v) { this.alertasTextoHash = v; }
    public java.time.LocalDateTime getAlertasRevocadasEn() { return alertasRevocadasEn; }
    public void setAlertasRevocadasEn(java.time.LocalDateTime v) { this.alertasRevocadasEn = v; }
    public String getAlertasMedioRevocacion() { return alertasMedioRevocacion; }
    public void setAlertasMedioRevocacion(String v) { this.alertasMedioRevocacion = v; }

    public java.time.LocalDateTime getFechaAutorizacion() { return fechaAutorizacion; }
    public void setFechaAutorizacion(java.time.LocalDateTime v) { this.fechaAutorizacion = v; }
    public String getVersionPolitica() { return versionPolitica; }
    public void setVersionPolitica(String v) { this.versionPolitica = v; }
    public String getCanalAutorizacion() { return canalAutorizacion; }
    public void setCanalAutorizacion(String v) { this.canalAutorizacion = v; }
    public String getTextoAutorizacionHash() { return textoAutorizacionHash; }
    public void setTextoAutorizacionHash(String v) { this.textoAutorizacionHash = v; }
    public java.time.LocalDateTime getFechaRevocacion() { return fechaRevocacion; }
    public void setFechaRevocacion(java.time.LocalDateTime v) { this.fechaRevocacion = v; }

    public java.time.LocalDateTime getCredencialesCambiadasEn() { return credencialesCambiadasEn; }
    public void setCredencialesCambiadasEn(java.time.LocalDateTime v) { this.credencialesCambiadasEn = v; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres == null ? null : nombres.trim(); }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos == null ? null : apellidos.trim(); }
    public boolean isEmpresa() { return empresa; }
    public void setEmpresa(boolean empresa) { this.empresa = empresa; }
    public boolean isBloqueado() { return bloqueado; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }

    /**
     * Lo único que se publica del nombre (consulta legal 003): primer nombre + inicial del primer apellido ("Laura M.").
     * Las empresas muestran su razón social. Las cuentas antiguas sin nombres separados usan el nombre guardado.
     */
    public String getNombrePublico() {
        if (empresa) return nombre;
        String n = nombres, a = apellidos;
        if ((n == null || n.isBlank()) && nombre != null) {
            String[] partes = nombre.trim().split("\\s+");
            n = partes[0];
            a = partes.length > 1 ? partes[1] : null;
        }
        if (n == null || n.isBlank()) return "Anunciante";
        String primerNombre = n.trim().split("\\s+")[0];
        // Inicial = primera letra real del apellido (las cuentas antiguas sin apellido tienen "-")
        if (a != null) {
            for (char c : a.toCharArray()) {
                if (Character.isLetter(c)) return primerNombre + " " + Character.toUpperCase(c) + ".";
            }
        }
        return primerNombre;
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public java.time.LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(java.time.LocalDateTime f) { this.fechaRegistro = f; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
