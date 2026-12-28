package com.juanamaris.inmobiliaria.service;

import com.juanamaris.inmobiliaria.config.SesionBloqueada;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Inicia la sesión de una cuenta del portal sin contraseña (después de Google). La sesión queda igual que con el
 * formulario: mismo tipo de usuario, mismos permisos, hora de ingreso y nuevo identificador de sesión.
 */
@Service
public class SesionService {

    private final UsuarioService usuarios;
    private final Clock reloj;
    private final HttpSessionSecurityContextRepository repo = new HttpSessionSecurityContextRepository();

    public SesionService(UsuarioService usuarios, Clock reloj) {
        this.usuarios = usuarios;
        this.reloj = reloj;
    }

    /** Devuelve false si la cuenta está bloqueada. */
    public boolean iniciar(String email, HttpServletRequest req, HttpServletResponse res) {
        UserDetails ud = usuarios.loadUserByUsername(email);
        if (!ud.isEnabled()) return false;
        req.getSession(true);
        req.changeSessionId(); // contra la fijación de sesión
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(ud, null, ud.getAuthorities()));
        SecurityContextHolder.setContext(ctx);
        repo.saveContext(ctx, req, res);
        req.getSession().setAttribute(SesionBloqueada.INGRESO, LocalDateTime.now(reloj));
        return true;
    }
}
