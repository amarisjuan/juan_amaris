package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.service.BloqueoService;
import com.juanamaris.inmobiliaria.service.IngresoGoogleService;
import com.juanamaris.inmobiliaria.service.IngresoGoogleService.PerfilGoogle;
import com.juanamaris.inmobiliaria.service.SesionService;
import com.juanamaris.inmobiliaria.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** Último paso para quien entra con Google por primera vez: celular y apellidos. */
@Controller
public class GoogleController {

    public static final String PENDIENTE = "nidal.google.pendiente";

    private final IngresoGoogleService google;
    private final UsuarioService usuarios;
    private final BloqueoService bloqueos;
    private final SesionService sesion;

    public GoogleController(IngresoGoogleService google, UsuarioService usuarios, BloqueoService bloqueos, SesionService sesion) {
        this.google = google;
        this.usuarios = usuarios;
        this.bloqueos = bloqueos;
        this.sesion = sesion;
    }

    @GetMapping("/completar-registro")
    public String formulario(HttpSession s, Model model) {
        if (!(s.getAttribute(PENDIENTE) instanceof PerfilGoogle p)) return "redirect:/login";
        model.addAttribute("perfil", p);
        model.addAttribute("textoAutorizacion", com.juanamaris.inmobiliaria.service.AutorizacionDatos.TEXTO_GOOGLE);
        model.addAttribute("nombres", p.nombres());
        model.addAttribute("apellidos", p.apellidos());
        return "auth/completar_registro";
    }

    @PostMapping("/completar-registro")
    public String guardar(@RequestParam(defaultValue = "") String nombres, @RequestParam(defaultValue = "") String apellidos,
                          @RequestParam(defaultValue = "") String celular, @RequestParam(defaultValue = "false") boolean autorizo,
                          HttpSession s, Model model,
                          HttpServletRequest req, HttpServletResponse res) {
        if (!(s.getAttribute(PENDIENTE) instanceof PerfilGoogle p)) return "redirect:/login";
        nombres = nombres.trim();
        apellidos = apellidos.trim();
        celular = celular.replaceAll("[\\s-]", "");
        String error = null;
        if (nombres.isEmpty() || nombres.length() > 60) error = "Escribe tu nombre.";
        else if (apellidos.isEmpty() || apellidos.length() > 60) error = "Escribe tus apellidos.";
        else if (!celular.matches("3\\d{9}")) error = "Celular colombiano de 10 dígitos, ej. 3001234567.";
        else if (bloqueos.correoBloqueado(p.email())) error = "No es posible crear una cuenta con este correo.";
        else if (!autorizo) error = com.juanamaris.inmobiliaria.service.AutorizacionDatos.MENSAJE_FALTA;
        else if (usuarios.existeEmail(p.email())) error = "Ya existe una cuenta con este correo. Ingresa con Google o con tu contraseña.";
        if (error != null) {
            model.addAttribute("perfil", p);
            model.addAttribute("nombres", nombres);
            model.addAttribute("apellidos", apellidos);
            model.addAttribute("celular", celular);
            model.addAttribute("error", error);
            model.addAttribute("textoAutorizacion", com.juanamaris.inmobiliaria.service.AutorizacionDatos.TEXTO_GOOGLE);
            return "auth/completar_registro";
        }
        google.crear(p, nombres, apellidos, celular);
        s.removeAttribute(PENDIENTE);
        sesion.iniciar(p.email(), req, res);
        return "redirect:/mis-inmuebles";
    }
}
