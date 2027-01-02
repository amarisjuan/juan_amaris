package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Pone la cuenta con sesión iniciada en todas las vistas (para el menú "Mi cuenta"). */
@ControllerAdvice(annotations = org.springframework.stereotype.Controller.class)
public class CuentaActual {

    private final UsuarioRepository usuarios;

    private final boolean contratosAbiertos;

    public CuentaActual(UsuarioRepository usuarios,
                        @org.springframework.beans.factory.annotation.Value("${app.contratos.abierto}") boolean contratosAbiertos) {
        this.usuarios = usuarios;
        this.contratosAbiertos = contratosAbiertos;
    }

    /** El apartado de contratos está cerrado al público: mientras tanto solo lo ve el administrador. */
    @ModelAttribute("verContratos")
    public boolean verContratos() {
        var a = SecurityContextHolder.getContext().getAuthentication();
        return contratosAbiertos || (a != null && a.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_ADMIN")));
    }

    @ModelAttribute("cuentaActual")
    public Usuario cuentaActual() {
        var a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a instanceof AnonymousAuthenticationToken) return null;
        return usuarios.findByEmailIgnoreCase(a.getName()).orElse(null);
    }
}
