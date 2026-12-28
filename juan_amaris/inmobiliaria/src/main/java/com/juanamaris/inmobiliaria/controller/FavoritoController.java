package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import com.juanamaris.inmobiliaria.service.FavoritoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** "Mis guardados": inmuebles que el usuario quiere ver después. */
@Controller
public class FavoritoController {

    private final FavoritoService favoritos;
    private final UsuarioRepository usuarios;

    public FavoritoController(FavoritoService favoritos, UsuarioRepository usuarios) {
        this.favoritos = favoritos;
        this.usuarios = usuarios;
    }

    @GetMapping("/guardados")
    public String lista(Principal p, Model model) {
        model.addAttribute("inmuebles", favoritos.de(usuarios.findByEmailIgnoreCase(p.getName()).orElseThrow()));
        return "inmuebles/guardados";
    }

    @PostMapping("/guardados/{id:\\d+}")
    public String alternar(@PathVariable Long id, @RequestParam(defaultValue = "") String volver,
                           Principal p, RedirectAttributes ra) {
        try {
            boolean guardado = favoritos.alternar(usuarios.findByEmailIgnoreCase(p.getName()).orElseThrow(), id);
            ra.addFlashAttribute("ok", guardado ? "Guardado. Lo encuentras en Mis guardados." : "Lo quitamos de tus guardados.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "guardados".equals(volver) ? "redirect:/guardados" : "redirect:/inmuebles/" + id;
    }
}
