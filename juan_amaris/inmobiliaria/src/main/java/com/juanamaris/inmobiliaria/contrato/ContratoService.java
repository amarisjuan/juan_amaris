package com.juanamaris.inmobiliaria.contrato;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.juanamaris.inmobiliaria.model.*;
import com.juanamaris.inmobiliaria.repository.*;
import com.juanamaris.inmobiliaria.service.GeografiaService;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.*;
import java.util.*;

/** Generador de contratos de arriendo de vivienda: borradores por pasos, vista previa y PDF. */
@Service
public class ContratoService {

    static final int MAX_BORRADORES = 10, DIAS_BORRADOR = 7, DIAS_GENERADO = 30;
    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // sin 0/O ni 1/I

    private final ContratoRepository repo;
    private final UsuarioRepository usuarios;
    private final InmuebleRepository inmuebles;
    private final RegistroAnuncianteRepository registros;
    private final GeografiaService geografia;
    private final FormularioContrato formulario;
    private final CalculoContrato calculo;
    private final PlantillaContrato plantilla;
    private final PdfContrato pdf;
    private final ObjectMapper json;
    private final Clock reloj;
    private final SecureRandom azar = new SecureRandom();

    public ContratoService(ContratoRepository repo, UsuarioRepository usuarios, InmuebleRepository inmuebles, RegistroAnuncianteRepository registros,
                           GeografiaService geografia, FormularioContrato formulario, CalculoContrato calculo, PlantillaContrato plantilla,
                           PdfContrato pdf, ObjectMapper json, Clock reloj) {
        this.repo = repo;
        this.usuarios = usuarios;
        this.inmuebles = inmuebles;
        this.registros = registros;
        this.geografia = geografia;
        this.formulario = formulario;
        this.calculo = calculo;
        this.plantilla = plantilla;
        this.pdf = pdf;
        this.json = json;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<Contrato> de(Usuario u) { return repo.findByUsuarioOrderByActualizadoDesc(u); }

    @Transactional(readOnly = true)
    public Contrato obtener(Long usuarioId, Long id) {
        return repo.findByIdAndUsuarioId(id, usuarioId).filter(c -> c.getDatos() != null).orElseThrow(ContratoService::noExiste);
    }

    private static ResponseStatusException noExiste() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Este contrato no existe o ya se borró.");
    }

    public Map<String, String> datos(Contrato c) {
        try { return json.readValue(c.getDatos(), new TypeReference<LinkedHashMap<String, String>>() {}); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Contrato " + c.getId() + " ilegible"); } // sin el contenido
    }

    private void poner(Contrato c, Map<String, String> v) {
        try { c.setDatos(json.writeValueAsString(v)); }
        catch (JsonProcessingException e) { throw new IllegalStateException("No se pudo guardar el contrato"); }
        if (c.getDatos().length() > 60000) throw new IllegalArgumentException("El contrato tiene demasiado texto. Acorta el inventario o las reglas.");
        c.setActualizado(LocalDateTime.now(reloj));
    }

    @Transactional
    public Long crear(Long usuarioId, Long inmuebleId, boolean autoriza, boolean declara) {
        if (!autoriza || !declara) throw new IllegalArgumentException("Para empezar debes marcar las dos casillas.");
        if (repo.countByUsuarioIdAndEstado(usuarioId, Contrato.Estado.BORRADOR) >= MAX_BORRADORES)
            throw new IllegalArgumentException("Tienes " + MAX_BORRADORES + " borradores. Borra alguno para empezar otro.");
        Usuario u = usuarios.findById(usuarioId).orElseThrow();
        Map<String, String> v = new LinkedHashMap<>();
        if (inmuebleId != null) inmuebles.findById(inmuebleId)
                .filter(i -> i.getPropietario() != null && i.getPropietario().getId().equals(usuarioId) && i.getOperacion() == Operacion.ARRIENDO)
                .ifPresent(i -> copiar(i, u, v));
        Contrato c = new Contrato();
        c.setUsuario(u);
        c.setCodigo("NI-" + codigo(5) + "-" + codigo(5));
        c.setVersionPlantilla(CalculoContrato.VERSION);
        c.setCreado(LocalDateTime.now(reloj));
        c.setDatosAceptadosEn(c.getCreado());
        c.setDatosAceptados(AvisosContrato.PRUEBA_DATOS);
        poner(c, v);
        return repo.save(c).getId();
    }

    private String codigo(int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(LETRAS.charAt(azar.nextInt(LETRAS.length())));
        return b.toString();
    }

    /** Lo que ya se sabe del inmueble publicado y del anunciante. Todo se puede cambiar en el formulario. */
    private void copiar(Inmueble i, Usuario u, Map<String, String> v) {
        v.put("tipoArriendo", i.getTipo() == TipoInmueble.HABITACION ? "cuarto" : "inmuebleCompleto");
        switch (i.getTipo()) {
            case APARTAMENTO -> v.put("inmuebleTipo", "Apartamento");
            case CASA -> v.put("inmuebleTipo", "Casa");
            case APARTAESTUDIO -> v.put("inmuebleTipo", "Apartaestudio");
            default -> { }
        }
        geografia.buscar(i.getCiudad()).ifPresent(m -> v.put("inmuebleCiudad", m.codigo()));
        pon(v, "inmuebleDireccion", i.getDireccionPrivada());
        pon(v, "inmuebleBarrio", i.getBarrio());
        if (i.getTipo() != TipoInmueble.HABITACION) { // en un cuarto, esos datos son del cuarto y no de la vivienda
            pon(v, "numeroHabitaciones", i.getHabitaciones());
            pon(v, "numeroBanos", i.getBanos());
            pon(v, "inmuebleArea", i.getAreaM2());
        }
        v.put("amoblado", i.isAmoblado() ? "si" : "no");
        pon(v, "canon", i.getPrecio());
        v.put("mascotas", i.isPermiteMascotas() ? "permitidas" : "prohibidas");
        v.put("fumar", i.isPermiteFumar() ? "permitido" : "prohibido");
        if (i.isPermiteVisitas()) v.put("visitas", "libres");
        pon(v, "otrasReglas", i.getOtrasReglas());
        if (i.isServiciosIncluidos()) for (String s : List.of("servicioEnergia", "servicioAcueducto", "servicioGas", "servicioInternet"))
            v.put(s, "El arrendador, incluido en el canon");
        v.put("arrendadorTipo", u.isEmpresa() ? "empresa" : "persona");
        pon(v, "arrendadorNombre", u.getNombre());
        pon(v, "arrendadorTelefono", u.getCelular());
        pon(v, "arrendadorCorreo", u.getEmail());
        registros.findByUsuario(u).ifPresent(r -> {
            v.put("arrendadorTipoDocumento", switch (r.getTipoDocumento()) {
                case CC -> "cédula de ciudadanía";
                case CE -> "cédula de extranjería";
                case PPT -> "Permiso por Protección Temporal (PPT)";
                case PASAPORTE -> "pasaporte";
                case NIT -> "NIT";
            });
            pon(v, "arrendadorNumeroDocumento", r.getNumeroDocumento().replace(".", ""));
            pon(v, "arrendadorDireccion", r.getDireccionNotificaciones());
            geografia.buscar(r.getCiudadNotificaciones()).ifPresent(m -> v.put("arrendadorCiudad", m.codigo()));
        });
    }

    private static void pon(Map<String, String> v, String k, Object o) {
        String s = FormularioContrato.texto(o == null ? "" : o.toString());
        if (!s.isEmpty()) v.put(k, s);
    }

    public record Resultado(Map<String, String> valores, Map<String, String> errores) {}

    /** Guarda el paso si está bien; si no, devuelve lo escrito y los errores sin guardar. */
    @Transactional
    public Resultado guardarPaso(Long usuarioId, Long id, int n, Map<String, String[]> enviado) {
        Contrato c = borrador(usuarioId, id);
        Map<String, String> v = formulario.leer(n, enviado, datos(c));
        Map<String, String> e = formulario.errores(n, v);
        if (e.isEmpty()) poner(c, v);
        return new Resultado(v, e);
    }

    private Contrato borrador(Long usuarioId, Long id) {
        Contrato c = obtener(usuarioId, id);
        if (!c.isBorrador()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Este contrato ya se generó y no se puede cambiar.");
        return c;
    }

    public PlantillaContrato.Documento documento(Contrato c) {
        LocalDateTime f = c.getGenerado() == null ? LocalDateTime.now(reloj) : c.getGenerado();
        LocalDate dia = f.atZone(reloj.getZone()).withZoneSameInstant(ZoneId.of("America/Bogota")).toLocalDate();
        return plantilla.llenar(calculo.calcular(datos(c), c.getCodigo(), dia));
    }

    /** Por ahora solo el administrador, para probar. Cuando haya pago, lo llamará la confirmación del pago. */
    @Transactional
    public void generar(Long usuarioId, Long id, boolean acepta) {
        Contrato c = borrador(usuarioId, id);
        if (!acepta) throw new IllegalArgumentException("Lee el contrato completo y marca la casilla para continuar.");
        if (formulario.primerPasoIncompleto(datos(c)) != 0) throw new IllegalArgumentException("Todavía faltan datos del contrato.");
        c.setUsoAceptadoEn(LocalDateTime.now(reloj));
        c.setUsoAceptado(AvisosContrato.PRUEBA_USO);
        c.setGenerado(c.getUsoAceptadoEn());
        c.setEstado(Contrato.Estado.GENERADO);
        documento(c); // si algo falta en la plantilla, falla aquí y no queda generado
    }

    @Transactional(readOnly = true)
    public byte[] descargar(Long usuarioId, Long id) {
        Contrato c = obtener(usuarioId, id);
        if (c.isBorrador()) throw noExiste();
        return pdf.crear(documento(c), c.getCodigo());
    }

    @Transactional
    public void borrar(Long usuarioId, Long id) { repo.delete(obtener(usuarioId, id)); }

    @Transactional
    public void borrarPorEliminacion(Usuario u) { repo.borrarDeUsuario(u); }

    /** Borra los borradores viejos y el contenido de los contratos vencidos, como dice la autorización. */
    @Scheduled(cron = "0 23 * * * *")
    @Transactional
    public void limpiar() {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        repo.borrarBorradores(ahora.minusDays(DIAS_BORRADOR));
        repo.vaciarGenerados(ahora.minusDays(DIAS_GENERADO));
    }
}
