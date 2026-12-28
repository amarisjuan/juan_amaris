package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.config.SesionBloqueada;
import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import com.juanamaris.inmobiliaria.service.ValidadorContrasena;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

/** "Mi cuenta": ver y actualizar los datos propios y cambiar la contraseña (Ley 1581: derecho a actualizar). */
@Controller
@RequestMapping("/mi-cuenta")
public class MiCuentaController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final ValidadorContrasena validador;
    private final com.juanamaris.inmobiliaria.service.EliminacionCuentaService eliminacion;
    @org.springframework.beans.factory.annotation.Autowired
    private com.juanamaris.inmobiliaria.service.IntentosIngreso intentos;

    public MiCuentaController(UsuarioRepository usuarios, PasswordEncoder encoder, ValidadorContrasena validador,
                              com.juanamaris.inmobiliaria.service.EliminacionCuentaService eliminacion) {
        this.eliminacion = eliminacion;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.validador = validador;
    }

    private Usuario cuenta(Principal p) { return usuarios.findByEmailIgnoreCase(p.getName()).orElseThrow(); }

    @GetMapping
    public String ver(Principal p, Model model) {
        model.addAttribute("cuenta", cuenta(p));
        return "cuenta/mi_cuenta";
    }

    @PostMapping("/datos")
    @Transactional
    public String datos(Principal p, @RequestParam String nombres, @RequestParam String apellidos,
                        @RequestParam String celular, RedirectAttributes ra) {
        nombres = nombres.trim(); apellidos = apellidos.trim(); celular = celular.replaceAll("\\s", "");
        if (nombres.isEmpty() || apellidos.isEmpty() || nombres.length() > 60 || apellidos.length() > 60) {
            ra.addFlashAttribute("error", "Escribe tus nombres y apellidos (máximo 60 caracteres cada uno).");
        } else if (!celular.matches("3\\d{9}")) {
            ra.addFlashAttribute("error", "El celular debe ser colombiano de 10 dígitos, ej. 3001234567.");
        } else {
            Usuario u = cuenta(p);
            u.setNombres(nombres);
            u.setApellidos(apellidos);
            if (!u.isEmpresa()) u.setNombre(nombres + " " + apellidos);
            u.setCelular(celular);
            usuarios.save(u);
            ra.addFlashAttribute("ok", "Guardamos tus datos.");
        }
        return "redirect:/mi-cuenta";
    }

    @PostMapping("/clave")
    @Transactional
    public String clave(Principal p, @RequestParam String actual, @RequestParam String nueva,
                        HttpServletRequest req, RedirectAttributes ra) {
        Usuario u = cuenta(p);
        if (intentos.bloqueado(u.getEmail(), req.getRemoteAddr())) {
            ra.addFlashAttribute("errorClave", "Hubo demasiados intentos fallidos. Espera 15 minutos y vuelve a intentar.");
            return "redirect:/mi-cuenta#clave";
        }
        if (!encoder.matches(actual, u.getPassword())) {
            intentos.fallo(u.getEmail(), req.getRemoteAddr());
            ra.addFlashAttribute("errorClave", "La contraseña actual no es correcta.");
            return "redirect:/mi-cuenta#clave";
        }
        String problema = validador.revisar(nueva, u.getEmail());
        if (problema != null) {
            ra.addFlashAttribute("errorClave", problema);
            return "redirect:/mi-cuenta#clave";
        }
        LocalDateTime ahora = LocalDateTime.now();
        u.setPassword(encoder.encode(nueva));
        u.setCredencialesCambiadasEn(ahora);
        usuarios.save(u);
        // Esta sesión sigue abierta; las demás (otros dispositivos) se cierran.
        req.getSession().setAttribute(SesionBloqueada.INGRESO, ahora);
        ra.addFlashAttribute("okClave", "Cambiamos tu contraseña. Cerramos las sesiones abiertas en otros dispositivos.");
        return "redirect:/mi-cuenta#clave";
    }

    /** Eliminar la cuenta: hay que escribir ELIMINAR y, si la cuenta tiene contraseña propia, confirmarla. */
    @PostMapping("/eliminar")
    public String eliminar(Principal p, @RequestParam(defaultValue = "") String confirmacion,
                           @RequestParam(defaultValue = "") String clave,
                           HttpServletRequest req, RedirectAttributes ra) {
        Usuario u = cuenta(p);
        if ("ADMIN".equals(u.getRol())) {
            ra.addFlashAttribute("errorEliminar", "La cuenta de administrador no se puede eliminar desde aquí.");
            return "redirect:/mi-cuenta#eliminar";
        }
        if (!"ELIMINAR".equals(confirmacion.trim().toUpperCase(java.util.Locale.ROOT))) {
            ra.addFlashAttribute("errorEliminar", "Para confirmar, escribe la palabra ELIMINAR.");
            return "redirect:/mi-cuenta#eliminar";
        }
        if (u.getGoogleId() == null && !encoder.matches(clave, u.getPassword())) {
            ra.addFlashAttribute("errorEliminar", "La contraseña no es correcta.");
            return "redirect:/mi-cuenta#eliminar";
        }
        eliminacion.eliminar(u.getId());
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
        var sesion = req.getSession(false);
        if (sesion != null) sesion.invalidate();
        return "redirect:/login?eliminada";
    }
}
