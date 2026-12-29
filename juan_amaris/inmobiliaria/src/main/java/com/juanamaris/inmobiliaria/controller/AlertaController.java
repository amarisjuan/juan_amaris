package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.model.Operacion;
import com.juanamaris.inmobiliaria.model.TipoInmueble;
import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import com.juanamaris.inmobiliaria.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** "Mis alertas" y el enlace para dejar de recibirlas (este último sin iniciar sesión). */
@Controller
public class AlertaController {

    private final AlertaService alertas;
    private final UsuarioRepository usuarios;
    private final UniversidadService universidades;
    private final GeografiaService geografia;

    public AlertaController(AlertaService alertas, UsuarioRepository usuarios, UniversidadService universidades,
                            GeografiaService geografia) {
        this.alertas = alertas;
        this.usuarios = usuarios;
        this.universidades = universidades;
        this.geografia = geografia;
    }

    private Usuario yo(Principal p) { return usuarios.findByEmailIgnoreCase(p.getName()).orElseThrow(); }

    @GetMapping("/alertas")
    public String lista(Principal p, Model model,
                        @RequestParam(required = false) String ciudad, @RequestParam(required = false) Long universidad,
                        @RequestParam(required = false) Operacion operacion, @RequestParam(required = false) TipoInmueble tipo,
                        @RequestParam(required = false) Long precioMax) {
        Usuario u = yo(p);
        model.addAttribute("alertas", alertas.de(u));
        model.addAttribute("autorizada", AutorizacionAlertas.vigente(u));
        model.addAttribute("maximo", AlertaService.MAXIMO_POR_CUENTA);
        model.addAttribute("textoAutorizacion", AutorizacionAlertas.TEXTO);
        model.addAttribute("leerMas", AutorizacionAlertas.LEER_MAS);
        model.addAttribute("municipios", geografia.porDepartamento());
        model.addAttribute("universidadesGeo", universidades.mapaPorCiudad());
        model.addAttribute("operaciones", Operacion.values());
        model.addAttribute("tipos", TipoInmueble.values());
        // Para "Crear alerta con esta búsqueda"
        model.addAttribute("pCiudad", ciudad);
        model.addAttribute("pUniversidad", universidad);
        model.addAttribute("pOperacion", operacion);
        model.addAttribute("pTipo", tipo);
        model.addAttribute("pPrecioMax", precioMax);
        return "cuenta/alertas";
    }

    @PostMapping("/alertas")
    public String crear(Principal p, RedirectAttributes ra,
                        @RequestParam(defaultValue = "") String ciudad, @RequestParam(required = false) Long universidad,
                        @RequestParam(required = false) Operacion operacion, @RequestParam(required = false) TipoInmueble tipo,
                        @RequestParam(required = false) Long precioMax, @RequestParam(defaultValue = "false") boolean autorizo) {
        try {
            alertas.crear(yo(p).getId(), ciudad, universidad, operacion, tipo, precioMax, autorizo);
            ra.addFlashAttribute("ok", "Alerta creada. Te escribiremos cuando se publique algo que coincida.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/alertas";
    }

    @PostMapping("/alertas/{id:\\d+}/eliminar")
    public String borrar(@PathVariable Long id, Principal p, RedirectAttributes ra) {
        alertas.borrar(yo(p).getId(), id);
        ra.addFlashAttribute("ok", "Alerta borrada.");
        return "redirect:/alertas";
    }

    @PostMapping("/alertas/eliminar-todas")
    public String borrarTodas(Principal p, RedirectAttributes ra) {
        alertas.borrarTodas(yo(p).getId());
        ra.addFlashAttribute("ok", "Borramos tus alertas y retiramos tu autorización. Ya no recibirás estos correos.");
        return "redirect:/alertas";
    }

    /** Enlace del correo: primero una página con botón (los antivirus que abren enlaces no borran nada). */
    @GetMapping("/alertas/baja")
    public String bajaConfirmar(@RequestParam(name = "t", defaultValue = "") String token, Model model) {
        var a = alertas.porToken(token);
        model.addAttribute("token", token);
        model.addAttribute("valido", a.isPresent());
        model.addAttribute("resumen", a.map(x -> x.getResumen()).orElse(null));
        return "cuenta/alertas_baja";
    }

    @PostMapping("/alertas/baja")
    public String baja(@RequestParam(name = "t", defaultValue = "") String token,
                       @RequestParam(defaultValue = "false") boolean todas, Model model) {
        model.addAttribute("hecho", alertas.darDeBaja(token, todas));
        model.addAttribute("todas", todas);
        return "cuenta/alertas_baja";
    }

    /** "Entendido" del aviso de cambio de la política (no es una nueva aceptación: solo deja de mostrarlo). */
    @PostMapping("/aviso-politica")
    public String avisoVisto(Principal p, @RequestHeader(value = "Referer", required = false) String origen) {
        Usuario u = yo(p);
        u.setAvisoPoliticaVisto(AutorizacionDatos.VERSION);
        usuarios.save(u);
        // Solo se vuelve a una ruta del mismo sitio
        String ruta = "/";
        if (origen != null) {
            try {
                var uri = java.net.URI.create(origen);
                if (uri.getPath() != null && uri.getPath().startsWith("/") && !uri.getPath().startsWith("//")) ruta = uri.getPath();
            } catch (IllegalArgumentException ignored) { }
        }
        return "redirect:" + ruta;
    }
}
