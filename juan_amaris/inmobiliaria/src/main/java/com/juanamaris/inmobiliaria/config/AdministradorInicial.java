package com.juanamaris.inmobiliaria.config;

import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import com.juanamaris.inmobiliaria.service.ValidadorContrasena;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * En producción no hay cuenta "admin123": el primer administrador se crea con las variables APP_ADMIN_EMAIL y
 * APP_ADMIN_CLAVE (mínimo 12 caracteres), solo si todavía no existe ninguna cuenta con ese correo.
 * Después de crearlo conviene borrar APP_ADMIN_CLAVE de Railway.
 */
@Component
@Order(3)
public class AdministradorInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdministradorInicial.class);
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final ValidadorContrasena validador;
    private final Clock reloj;

    @Value("${APP_ADMIN_EMAIL:}") private String email;
    @Value("${APP_ADMIN_CLAVE:}") private String clave;

    public AdministradorInicial(UsuarioRepository usuarios, PasswordEncoder encoder, ValidadorContrasena validador, Clock reloj) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.validador = validador;
        this.reloj = reloj;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank()) return;
        String correo = email.trim().toLowerCase();
        if (usuarios.findByEmailIgnoreCase(correo).isPresent()) return;
        String problema = clave.length() < 12 ? "debe tener mínimo 12 caracteres" : validador.revisar(clave, correo);
        if (problema != null) {
            log.error("No se creó el administrador inicial: la clave de APP_ADMIN_CLAVE no sirve ({}).", problema);
            return;
        }
        Usuario u = new Usuario();
        u.setNombres("Administrador");
        u.setApellidos("Nidal");
        u.setNombre("Administrador Nidal");
        u.setEmail(correo);
        u.setCelular("3000000000");
        u.setPassword(encoder.encode(clave));
        u.setRol("ADMIN");
        u.setFechaRegistro(LocalDateTime.now(reloj));
        usuarios.save(u);
        log.warn("Administrador inicial creado. Ya puedes borrar la variable APP_ADMIN_CLAVE en Railway.");
    }
}
