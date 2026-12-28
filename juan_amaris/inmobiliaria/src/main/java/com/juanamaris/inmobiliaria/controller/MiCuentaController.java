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

    public MiCuentaController(UsuarioRepository usuarios, PasswordEncoder encoder, ValidadorContrasena validador) {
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
        if (!encoder.matches(actual, u.getPassword())) {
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
}
