package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.model.FiltroBusqueda;
import com.juanamaris.inmobiliaria.model.Inmueble;
import com.juanamaris.inmobiliaria.model.Operacion;
import com.juanamaris.inmobiliaria.model.PuntoMapa;
import com.juanamaris.inmobiliaria.model.Universidad;
import com.juanamaris.inmobiliaria.model.TipoInmueble;
import com.juanamaris.inmobiliaria.service.InmuebleService;
import com.juanamaris.inmobiliaria.service.ActividadService;
import com.juanamaris.inmobiliaria.model.TipoEvento;
import com.juanamaris.inmobiliaria.service.UbicacionPrivadaService;
import com.juanamaris.inmobiliaria.service.UniversidadService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BusquedaController {
    @org.springframework.beans.factory.annotation.Autowired
    private com.juanamaris.inmobiliaria.service.FavoritoService favoritos;
    @org.springframework.beans.factory.annotation.Autowired
    private com.juanamaris.inmobiliaria.repository.UsuarioRepository usuariosRepo;


    private final InmuebleService service;
    private final UniversidadService universidades;
    private final UbicacionPrivadaService ubicacion;
    private final ActividadService actividad;
    private final com.juanamaris.inmobiliaria.service.GeografiaService geografia;
    private final com.juanamaris.inmobiliaria.service.BarrioService barriosService;

    public BusquedaController(InmuebleService service, UniversidadService universidades, UbicacionPrivadaService ubicacion,
                              ActividadService actividad, com.juanamaris.inmobiliaria.service.GeografiaService geografia,
                              com.juanamaris.inmobiliaria.service.BarrioService barriosService) {
        this.geografia = geografia;
        this.barriosService = barriosService;
        this.ubicacion = ubicacion;
        this.actividad = actividad;
        this.service = service;
        this.universidades = universidades;
    }

    @GetMapping("/")
    public String buscar(@ModelAttribute("filtro") FiltroBusqueda filtro,
                         @RequestParam(defaultValue = "0") int pagina, Model model, HttpServletRequest req) {
        String query = ServletUriComponentsBuilder.fromRequest(req).replaceQueryParam("pagina").build().getQuery();
        model.addAttribute("buscando", query != null && !query.isBlank());   // con filtros: portada compacta, resultados primero
        model.addAttribute("urlPaginas", "/?" + (query == null ? "" : query + "&") + "pagina=");
        var resultados = service.buscar(filtro, pagina);
        model.addAttribute("resultados", resultados);
        model.addAttribute("puntosInmuebles",
                resultados.getContent().stream().filter(Inmueble::isZonaPublicaLista)
                        .map(i -> PuntoMapa.zona(i, ubicacion.getRadio())).toList());
        model.addAttribute("municipios", geografia.porDepartamento());
        model.addAttribute("universidadesGeo", universidades.mapaPorCiudad());
        model.addAttribute("barriosGeo", barriosService.mapaPorCiudad());
        model.addAttribute("universidadesFiltro", universidades.de(filtro.getCiudad()));
        model.addAttribute("tipos", TipoInmueble.values());
        model.addAttribute("operaciones", Operacion.values());
        model.addAttribute("convivencias", com.juanamaris.inmobiliaria.model.Convivencia.values());
        model.addAttribute("generos", com.juanamaris.inmobiliaria.model.Genero.values());
        model.addAttribute("universidadesPorCiudad", universidades.porCiudad());
        if (filtro.getUniversidad() != null) {
            Universidad u = universidades.buscar(filtro.getUniversidad());
            model.addAttribute("universidadElegida", u);
            if (u != null && u.isUbicada()) model.addAttribute("puntoUniversidad", PuntoMapa.de(u));
        }
        if (pagina == 0) {
            String descripcion = describir(filtro, (Universidad) model.getAttribute("universidadElegida"));
            if (!descripcion.isEmpty()) {
                actividad.registrar(TipoEvento.BUSQUEDA, descripcion);
                if (resultados.getTotalElements() == 0) actividad.registrar(TipoEvento.BUSQUEDA_SIN_RESULTADOS, descripcion);
            }
        }
        return "inmuebles/buscar";
    }

    /** Descripción legible de lo que se buscó (sin datos de quién buscó). Vacía si no hay filtros. */
    static String describir(FiltroBusqueda f, Universidad u) {
        java.util.List<String> partes = new java.util.ArrayList<>();
        if (f.getOperacion() != null) partes.add(f.getOperacion().getEtiqueta());
        if (f.getTipo() != null) partes.add(f.getTipo().getEtiqueta());
        if (f.getCiudad() != null && !f.getCiudad().isBlank()) partes.add(capitalizar(f.getCiudad().trim()));
        if (u != null) partes.add("cerca a " + u.getNombreCorto());
        if (f.getTexto() != null && !f.getTexto().isBlank()) partes.add("\"" + f.getTexto().trim().toLowerCase() + "\"");
        if (f.getPrecioMax() != null) partes.add("hasta $" + String.format(java.util.Locale.GERMANY, "%,d", f.getPrecioMax()));
        if (f.getHabitacionesMin() != null) partes.add(f.getHabitacionesMin() + "+ hab.");
        if (f.getPara() != null) partes.add("para " + f.getPara().getEtiqueta().toLowerCase());
        if (Boolean.TRUE.equals(f.getAmoblado())) partes.add("amoblado");
        if (Boolean.TRUE.equals(f.getMascotas())) partes.add("con mascotas");
        return String.join(" · ", partes);
    }

    private static String capitalizar(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }

    @GetMapping("/estudiantes")
    public String estudiantes(Model model) {
        model.addAttribute("universidadesPorCiudad", universidades.porCiudad());
        model.addAttribute("conteos", universidades.inmueblesCercanos());
        model.addAttribute("puntosUniversidades", universidades.puntos());
        model.addAttribute("departamentos", universidades.departamentos());
        model.addAttribute("inmueblesMapa", service.paraMapaEstudiantes(ubicacion.getRadio()));
        return "inmuebles/estudiantes";
    }

    @GetMapping("/inmuebles/{id:\\d+}")
    public String detalle(@PathVariable Long id, Model model, java.security.Principal yo) {
        Inmueble i = service.detallePublico(id);
        actividad.registrar(TipoEvento.VER_INMUEBLE, String.valueOf(id));
        model.addAttribute("inmueble", i);
        model.addAttribute("puntoInmueble", i.isZonaPublicaLista() ? PuntoMapa.zona(i, ubicacion.getRadio()) : null);
        Universidad u = i.getUniversidadCercana();
        model.addAttribute("puntoUniversidad", u != null && u.isUbicada() ? PuntoMapa.de(u) : null);
        model.addAttribute("distanciaUniversidad", ubicacion.distanciaAproximada(i, u));
        model.addAttribute("guardado", yo != null && favoritos.guardado(
                usuariosRepo.findByEmailIgnoreCase(yo.getName()).orElse(null), id));
        return "inmuebles/detalle";
    }
}
