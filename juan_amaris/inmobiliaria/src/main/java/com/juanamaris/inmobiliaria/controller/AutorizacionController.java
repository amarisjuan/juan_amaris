package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import com.juanamaris.inmobiliaria.service.AutorizacionDatos;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** Política de datos pública y aceptación para cuentas que aún no la han aceptado (Decreto 1377 de 2013, art. 10). */
@Controller
public class AutorizacionController {

    private final UsuarioRepository usuarios;
    private final AutorizacionDatos autorizacion;

    public AutorizacionController(UsuarioRepository usuarios, AutorizacionDatos autorizacion) {
        this.usuarios = usuarios;
        this.autorizacion = autorizacion;
    }

    @GetMapping("/politica-de-datos")
    public String politica() { return "politica_datos"; }

    @GetMapping("/privacidad")
    public String privacidad() { return "redirect:/politica-de-datos"; }

    @GetMapping("/autorizacion")
    public String formulario(Model model) {
        model.addAttribute("texto", AutorizacionDatos.TEXTO_CORREO);
        return "auth/autorizacion";
    }

    @PostMapping("/autorizacion")
    @Transactional
    public String aceptar(@AuthenticationPrincipal UserDetails yo, @RequestParam(defaultValue = "false") boolean autorizo, Model model) {
        if (!autorizo) {
            model.addAttribute("texto", AutorizacionDatos.TEXTO_CORREO);
            model.addAttribute("error", AutorizacionDatos.MENSAJE_FALTA);
            return "auth/autorizacion";
        }
        var u = usuarios.findByEmailIgnoreCase(yo.getUsername()).orElseThrow();
        autorizacion.anotar(u, AutorizacionDatos.Canal.REAUTORIZACION);
        usuarios.save(u);
        return "redirect:/mis-inmuebles";
    }
}
