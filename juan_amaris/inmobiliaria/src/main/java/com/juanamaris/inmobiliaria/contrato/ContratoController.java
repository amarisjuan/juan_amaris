package com.juanamaris.inmobiliaria.contrato;

import com.juanamaris.inmobiliaria.model.Operacion;
import com.juanamaris.inmobiliaria.model.TipoInmueble;
import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.InmuebleRepository;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import com.juanamaris.inmobiliaria.service.GeografiaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.*;

/** Apartado "Contratos". Mientras app.contratos.abierto sea false, solo existe para el administrador. */
@Controller
@RequestMapping("/contratos")
public class ContratoController {

    private final ContratoService contratos;
    private final FormularioContrato formulario;
    private final UsuarioRepository usuarios;
    private final InmuebleRepository inmuebles;
    private final GeografiaService geografia;
    private final boolean abierto;
    private final long precio;

    public ContratoController(ContratoService contratos, FormularioContrato formulario, UsuarioRepository usuarios, InmuebleRepository inmuebles,
                              GeografiaService geografia, @Value("${app.contratos.abierto}") boolean abierto, @Value("${app.contratos.precio}") long precio) {
        this.contratos = contratos;
        this.formulario = formulario;
        this.usuarios = usuarios;
        this.inmuebles = inmuebles;
        this.geografia = geografia;
        this.abierto = abierto;
        this.precio = precio;
    }

    private static boolean admin(Usuario u) { return "ADMIN".equals(u.getRol()); }

    private Usuario yo(Principal p) {
        Usuario u = usuarios.findByEmailIgnoreCase(p.getName()).orElseThrow();
        if (!abierto && !admin(u)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Esta página no está disponible.");
        return u;
    }

    @ModelAttribute
    void comunes(Model model) {
        model.addAttribute("avisoCorto", AvisosContrato.CORTO);
        model.addAttribute("precio", CalculoContrato.miles(precio));
        model.addAttribute("contratosAbierto", abierto);
    }

    @GetMapping
    public String lista(Principal p, Model model) {
        model.addAttribute("contratos", contratos.de(yo(p)));
        return "contratos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Principal p, Model model, @RequestParam(required = false) Long inmueble) {
        Usuario u = yo(p);
        var deVivienda = Set.of(TipoInmueble.APARTAMENTO, TipoInmueble.CASA, TipoInmueble.APARTAESTUDIO, TipoInmueble.HABITACION);
        model.addAttribute("misInmuebles", inmuebles.findByPropietarioOrderByFechaPublicacionDesc(u).stream()
                .filter(i -> i.getOperacion() == Operacion.ARRIENDO && deVivienda.contains(i.getTipo())).toList());
        model.addAttribute("elegido", inmueble);
        model.addAttribute("textoDatos", AvisosContrato.DATOS);
        model.addAttribute("textoTerceros", AvisosContrato.TERCEROS);
        model.addAttribute("mensajeTerceros", AvisosContrato.MENSAJE);
        return "contratos/nuevo";
    }

    @PostMapping
    public String crear(Principal p, RedirectAttributes ra, @RequestParam(required = false) Long inmueble,
                        @RequestParam(defaultValue = "false") boolean autoriza, @RequestParam(defaultValue = "false") boolean declara) {
        try {
            return "redirect:/contratos/" + contratos.crear(yo(p).getId(), inmueble, autoriza, declara) + "/paso/1";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/contratos/nuevo";
        }
    }

    @GetMapping("/{id:\\d+}/paso/{n:\\d+}")
    public String paso(@PathVariable Long id, @PathVariable int n, Principal p, Model model) {
        Contrato c = contratos.obtener(yo(p).getId(), id);
        if (!c.isBorrador()) return "redirect:/contratos/" + id;
        Map<String, String> v = contratos.datos(c);
        int falta = formulario.primerPasoIncompleto(v);
        if (n < 1 || n > formulario.pasos().size() || (falta != 0 && n > falta)) return "redirect:/contratos/" + id + "/paso/" + Math.max(1, falta);
        return vistaPaso(c, n, v, Map.of(), model);
    }

    private String vistaPaso(Contrato c, int n, Map<String, String> v, Map<String, String> errores, Model model) {
        var paso = formulario.pasos().get(n - 1);
        // Preguntas que dependen de otro paso y no aplican: no se muestran. Las que dependen de este paso las muestra el navegador.
        Set<String> delPaso = new HashSet<>();
        paso.campos().forEach(x -> delPaso.add(x.nombre()));
        Map<String, String> valores = new LinkedHashMap<>(v);
        for (var x : paso.campos()) if (x.inicial() != null && errores.isEmpty()) valores.putIfAbsent(x.nombre(), x.inicial());
        List<FormularioContrato.Campo> campos = paso.campos().stream().filter(x -> x.si() == null || formulario.aplica(x, valores)
                || Arrays.stream(x.si().split("[;&]")).anyMatch(t -> delPaso.contains(t.split("!?=")[0]))).toList();
        boolean sismo = formulario.sismo(v);
        if (!sismo) campos = campos.stream().filter(x -> x.si() == null || !x.si().contains("@sismo")).toList();
        model.addAttribute("contrato", c);
        model.addAttribute("n", n);
        model.addAttribute("paso", paso);
        model.addAttribute("campos", campos);
        model.addAttribute("pasos", formulario.pasos());
        int falta = formulario.primerPasoIncompleto(contratos.datos(c));
        model.addAttribute("hasta", falta == 0 ? formulario.pasos().size() : falta);
        model.addAttribute("valores", valores);
        model.addAttribute("errores", errores);
        model.addAttribute("filas", FormularioContrato.filas(valores.get("inventarioItems")));
        model.addAttribute("municipios", geografia.porDepartamento());
        return "contratos/paso";
    }

    @PostMapping("/{id:\\d+}/paso/{n:\\d+}")
    public String guardar(@PathVariable Long id, @PathVariable int n, Principal p, Model model, WebRequest req) {
        Long yo = yo(p).getId();
        if (n < 1 || n > formulario.pasos().size()) return "redirect:/contratos/" + id + "/paso/1";
        ContratoService.Resultado r;
        try {
            r = contratos.guardarPaso(yo, id, n, req.getParameterMap());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return vistaPaso(contratos.obtener(yo, id), n, contratos.datos(contratos.obtener(yo, id)), Map.of(), model);
        }
        if (!r.errores().isEmpty()) return vistaPaso(contratos.obtener(yo, id), n, r.valores(), r.errores(), model);
        return "redirect:/contratos/" + id + (n < formulario.pasos().size() ? "/paso/" + (n + 1) : "");
    }

    /** Vista previa (borrador) o descarga (generado). */
    @GetMapping("/{id:\\d+}")
    public String ver(@PathVariable Long id, Principal p, Model model) {
        Usuario u = yo(p);
        Contrato c = contratos.obtener(u.getId(), id);
        model.addAttribute("contrato", c);
        if (!c.isBorrador()) {
            model.addAttribute("vence", c.getGenerado().plusDays(ContratoService.DIAS_GENERADO));
            return "contratos/listo";
        }
        Map<String, String> v = contratos.datos(c);
        int falta = formulario.primerPasoIncompleto(v);
        if (falta != 0) return "redirect:/contratos/" + id + "/paso/" + falta;
        model.addAttribute("doc", contratos.documento(c));
        model.addAttribute("advertencias", formulario.advertencias(v));
        model.addAttribute("textoUso", AvisosContrato.USO);
        model.addAttribute("pasos", formulario.pasos());
        model.addAttribute("puedeProbar", admin(u));
        return "contratos/revisar";
    }

    @PostMapping("/{id:\\d+}/generar")
    public String generar(@PathVariable Long id, Principal p, RedirectAttributes ra, @RequestParam(defaultValue = "false") boolean acepta) {
        Usuario u = yo(p);
        // Sin pago solo el administrador, para probar. Los demás pasarán por la pasarela.
        if (!admin(u)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El pago todavía no está disponible.");
        try {
            contratos.generar(u.getId(), id, acepta);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contratos/" + id;
    }

    @GetMapping("/{id:\\d+}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id, Principal p) {
        byte[] b = contratos.descargar(yo(p).getId(), id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"contrato-arriendo-nidal.pdf\"").body(b);
    }

    @PostMapping("/{id:\\d+}/eliminar")
    public String eliminar(@PathVariable Long id, Principal p, RedirectAttributes ra) {
        contratos.borrar(yo(p).getId(), id);
        ra.addFlashAttribute("ok", "Contrato borrado.");
        return "redirect:/contratos";
    }
}
