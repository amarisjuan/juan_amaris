package com.juanamaris.inmobiliaria.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Candado temporal para todo el sitio mientras no se abra al público (falta la política de datos).
 * Si APP_ACCESO_CLAVE tiene valor, el navegador pide usuario y contraseña antes de mostrar cualquier página.
 * Sin esa variable no hace nada.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AccesoPrivado extends OncePerRequestFilter {

    @Value("${APP_ACCESO_USUARIO:nidal}") private String usuario;
    @Value("${APP_ACCESO_CLAVE:}") private String clave;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        return clave.isBlank() || "/salud".equals(req.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain cadena)
            throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Basic ")) {
            try {
                String dado = new String(Base64.getDecoder().decode(h.substring(6)), StandardCharsets.UTF_8);
                byte[] esperado = (usuario + ":" + clave).getBytes(StandardCharsets.UTF_8);
                if (MessageDigest.isEqual(esperado, dado.getBytes(StandardCharsets.UTF_8))) {
                    cadena.doFilter(req, res);
                    return;
                }
            } catch (IllegalArgumentException ignorada) { /* encabezado mal formado: se pide de nuevo */ }
        }
        res.setHeader("WWW-Authenticate", "Basic realm=\"Nidal Inmuebles (acceso privado)\", charset=\"UTF-8\"");
        res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
