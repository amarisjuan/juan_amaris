package com.juanamaris.inmobiliaria.service;

import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

/**
 * Decide qué pasa cuando alguien vuelve de Google. Reglas (revisadas con el criterio de JDoor):
 * - Solo se acepta un correo que Google marque como verificado.
 * - Si ya hay una cuenta con ese correo, se une a ella (una sola vez); si la cuenta ya está unida a OTRA cuenta de
 *   Google, se rechaza (nadie se queda con una cuenta ajena).
 * - Cuentas y correos bloqueados no entran.
 * - Si no hay cuenta, no se crea a ciegas: se piden el celular y los apellidos en /completar-registro.
 * Datos que se guardan de Google: correo, nombre, apellido e identificador. La foto no se guarda.
 */
@Service
public class IngresoGoogleService {

    public enum Resultado { INGRESAR, COMPLETAR, BLOQUEADO, NO_VERIFICADO, CONFLICTO }

    /** Datos de Google que esperan a que la persona complete el registro (se guardan en la sesión). */
    public record PerfilGoogle(String sub, String email, String nombres, String apellidos) implements Serializable { }

    private final UsuarioRepository usuarios;
    private final BloqueoService bloqueos;
    private final PasswordEncoder encoder;
    private final Clock reloj;
    private final SecureRandom azar = new SecureRandom();
    @org.springframework.beans.factory.annotation.Autowired private AutorizacionDatos autorizacion;

    public IngresoGoogleService(UsuarioRepository usuarios, BloqueoService bloqueos, PasswordEncoder encoder, Clock reloj) {
        this.usuarios = usuarios;
        this.bloqueos = bloqueos;
        this.encoder = encoder;
        this.reloj = reloj;
    }

    @Transactional
    public Resultado resolver(PerfilGoogle p, boolean correoVerificado) {
        if (p.email() == null || p.email().isBlank() || p.sub() == null || !correoVerificado) return Resultado.NO_VERIFICADO;
        String email = p.email().trim().toLowerCase(Locale.ROOT);
        Optional<Usuario> porGoogle = usuarios.findByGoogleId(p.sub());
        Optional<Usuario> porCorreo = usuarios.findByEmailIgnoreCase(email);
        Usuario u = porGoogle.or(() -> porCorreo).orElse(null);
        if (u == null) return bloqueos.correoBloqueado(email) ? Resultado.BLOQUEADO : Resultado.COMPLETAR;
        if (u.isBloqueado()) return Resultado.BLOQUEADO;
        if (u.getGoogleId() == null) {
            u.setGoogleId(p.sub());
            usuarios.save(u);
        } else if (!u.getGoogleId().equals(p.sub())) {
            return Resultado.CONFLICTO;
        }
        return Resultado.INGRESAR;
    }

    /** Correo de la cuenta local que corresponde a este perfil (después de INGRESAR). */
    @Transactional(readOnly = true)
    public String correoDeCuenta(PerfilGoogle p) {
        return usuarios.findByGoogleId(p.sub()).map(Usuario::getEmail).orElseThrow();
    }

    /** Crea la cuenta con lo que dio Google más el celular. La contraseña es aleatoria: se entra con Google
     *  (o se crea una con "¿Olvidaste tu contraseña?"). */
    @Transactional
    public Usuario crear(PerfilGoogle p, String nombres, String apellidos, String celular) {
        Usuario u = new Usuario();
        u.setEmail(p.email().trim().toLowerCase(Locale.ROOT));
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setNombre(u.getNombres() + " " + u.getApellidos());
        u.setCelular(celular);
        u.setGoogleId(p.sub());
        byte[] b = new byte[32];
        azar.nextBytes(b);
        u.setPassword(encoder.encode(Base64.getEncoder().encodeToString(b)));
        u.setRol("USER");
        u.setFechaRegistro(LocalDateTime.now(reloj));
        autorizacion.anotar(u, AutorizacionDatos.Canal.GOOGLE); // el controlador ya verificó la casilla
        return usuarios.save(u);
    }
}
