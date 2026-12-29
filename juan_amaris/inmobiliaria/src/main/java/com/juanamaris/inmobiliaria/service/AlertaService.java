package com.juanamaris.inmobiliaria.service;

import com.juanamaris.inmobiliaria.model.*;
import com.juanamaris.inmobiliaria.repository.AlertaRepository;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Alertas por correo: "avísame cuando publiquen algo así". Cada hora se revisan; a cada alerta le llega a lo sumo un
 * correo al día con los inmuebles nuevos que coinciden. Solo se envía con la autorización aparte vigente.
 */
@Service
public class AlertaService {

    private static final Logger log = LoggerFactory.getLogger(AlertaService.class);
    public static final int MAXIMO_POR_CUENTA = 5;
    static final int MAXIMO_POR_CORREO = 10;
    private static final SecureRandom AZAR = new SecureRandom();

    private final AlertaRepository repo;
    private final UsuarioRepository usuarios;
    private final UniversidadService universidades;
    private final AutorizacionAlertas autorizacion;
    private final CorreoService correo;
    private final EntityManager em;
    private final Clock reloj;
    @Value("${app.url-base}") private String urlBase;

    public AlertaService(AlertaRepository repo, UsuarioRepository usuarios, UniversidadService universidades,
                         AutorizacionAlertas autorizacion, CorreoService correo, EntityManager em, Clock reloj) {
        this.repo = repo;
        this.usuarios = usuarios;
        this.universidades = universidades;
        this.autorizacion = autorizacion;
        this.correo = correo;
        this.em = em;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<Alerta> de(Usuario u) { return repo.findByUsuarioOrderByCreadaDesc(u); }

    /** Crea la alerta. Si la persona aún no tiene la autorización vigente, debe venir marcada la casilla. */
    @Transactional
    public Alerta crear(Long usuarioId, String ciudad, Long universidadId, Operacion operacion, TipoInmueble tipo,
                        Long precioMax, boolean autoriza) {
        Usuario u = usuarios.findById(usuarioId).orElseThrow();
        if (!AutorizacionAlertas.vigente(u)) {
            if (!autoriza) throw new IllegalArgumentException(AutorizacionAlertas.MENSAJE_FALTA);
            autorizacion.anotar(u);
        }
        if (ciudad == null || ciudad.isBlank()) throw new IllegalArgumentException("Elige la ciudad de la alerta.");
        if (repo.countByUsuario(u) >= MAXIMO_POR_CUENTA) {
            throw new IllegalArgumentException("Puedes tener hasta " + MAXIMO_POR_CUENTA + " alertas. Borra alguna para crear otra.");
        }
        if (precioMax != null && precioMax <= 0) precioMax = null;
        Universidad uni = universidadId == null ? null : universidades.buscar(universidadId);
        if (uni != null && !uni.getCiudad().equalsIgnoreCase(ciudad.trim())) {
            throw new IllegalArgumentException("La universidad debe estar en la ciudad de la alerta.");
        }
        Alerta a = new Alerta();
        a.setUsuario(u);
        a.setCiudad(ciudad.trim());
        a.setUniversidad(uni);
        a.setOperacion(operacion);
        a.setTipo(tipo);
        a.setPrecioMax(precioMax);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        a.setCreada(ahora);
        a.setRevisadaHasta(ahora);
        a.setTokenHash(AutorizacionDatos.hash(nuevoToken()));  // se reemplaza en cada envío
        return repo.save(a);
    }

    /** Borra una alerta propia. Si era la última, se entiende retirada la autorización (política 1.1, sección 10). */
    @Transactional
    public void borrar(Long usuarioId, Long alertaId) {
        Usuario u = usuarios.findById(usuarioId).orElseThrow();
        repo.findById(alertaId).filter(a -> a.getUsuario().getId().equals(usuarioId)).ifPresent(repo::delete);
        repo.flush();
        if (repo.countByUsuario(u) == 0) autorizacion.revocar(u, AutorizacionAlertas.Medio.BORRAR_ULTIMA);
    }

    /** "Dejar de recibir todas" desde Mis alertas. */
    @Transactional
    public void borrarTodas(Long usuarioId) {
        Usuario u = usuarios.findById(usuarioId).orElseThrow();
        repo.borrarDeUsuario(u);
        autorizacion.revocar(u, AutorizacionAlertas.Medio.MIS_ALERTAS);
    }

    /** Al eliminar la cuenta. */
    @Transactional
    public void borrarPorEliminacion(Usuario u) {
        repo.borrarDeUsuario(u);
        Usuario x = usuarios.findById(u.getId()).orElseThrow();
        autorizacion.revocar(x, AutorizacionAlertas.Medio.ELIMINAR_CUENTA);
    }

    @Transactional(readOnly = true)
    public Optional<Alerta> porToken(String token) {
        if (token == null || token.isBlank() || token.length() > 100) return Optional.empty();
        return repo.findByTokenHash(AutorizacionDatos.hash(token));
    }

    /** Enlace del correo: borra esa alerta (y, si "todas", todas las de la persona). Sin iniciar sesión. */
    @Transactional
    public boolean darDeBaja(String token, boolean todas) {
        Optional<Alerta> a = porToken(token);
        if (a.isEmpty()) return false;
        Usuario u = usuarios.findById(a.get().getUsuario().getId()).orElseThrow();
        if (todas) repo.borrarDeUsuario(u);
        else repo.delete(a.get());
        repo.flush();
        if (todas || repo.countByUsuario(u) == 0) autorizacion.revocar(u, AutorizacionAlertas.Medio.ENLACE_CORREO);
        return true;
    }

    /** Inmuebles visibles publicados después de {@code desde} que cumplen la alerta (sin los de la misma persona). */
    @Transactional(readOnly = true)
    public List<Inmueble> coincidencias(Alerta a, LocalDateTime desde) {
        StringBuilder q = new StringBuilder("select i from Inmueble i "
                + "where i.activo = true and i.enRevision = false and i.propietario.bloqueado = false "
                + "and i.fechaPublicacion > :desde and lower(i.ciudad) = lower(:ciudad) and i.propietario.id <> :yo");
        if (a.getOperacion() != null) q.append(" and i.operacion = :op");
        if (a.getTipo() != null) q.append(" and i.tipo = :tipo");
        if (a.getPrecioMax() != null) q.append(" and i.precio <= :precio");
        if (a.getUniversidad() != null) q.append(" and i.universidadCercana.id = :uni");
        q.append(" order by i.fechaPublicacion desc");
        var query = em.createQuery(q.toString(), Inmueble.class)
                .setParameter("desde", desde).setParameter("ciudad", a.getCiudad()).setParameter("yo", a.getUsuario().getId());
        if (a.getOperacion() != null) query.setParameter("op", a.getOperacion());
        if (a.getTipo() != null) query.setParameter("tipo", a.getTipo());
        if (a.getPrecioMax() != null) query.setParameter("precio", a.getPrecioMax());
        if (a.getUniversidad() != null) query.setParameter("uni", a.getUniversidad().getId());
        return query.setMaxResults(MAXIMO_POR_CORREO).getResultList();
    }

    /** Cada hora (minuto 7). A cada alerta, máximo un correo cada 24 horas. */
    @Scheduled(cron = "0 7 * * * *")
    @Transactional
    public void revisar() {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        int enviados = 0;
        for (Alerta a : repo.todasConUsuario()) {
            Usuario u = a.getUsuario();
            if (!AutorizacionAlertas.vigente(u) || u.isBloqueado() || u.getEliminadaEn() != null) continue;
            if (a.getUltimoEnvio() != null && a.getUltimoEnvio().isAfter(ahora.minusHours(24))) continue;
            List<Inmueble> nuevos = coincidencias(a, a.getRevisadaHasta());
            if (nuevos.isEmpty()) continue;
            // Enlace nuevo en cada correo: el anterior deja de servir (solo se guarda su huella)
            String token = nuevoToken();
            a.setTokenHash(AutorizacionDatos.hash(token));
            a.setUltimoEnvio(ahora);
            a.setRevisadaHasta(ahora);
            enviar(u, a, nuevos, token);
            enviados++;
        }
        if (enviados > 0) log.info("Alertas enviadas: {}", enviados);
    }

    private void enviar(Usuario u, Alerta a, List<Inmueble> nuevos, String token) {
        String base = urlBase.replaceAll("/+$", "");
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Inmueble i : nuevos) {
            Map<String, Object> m = new HashMap<>();
            m.put("titulo", i.getTitulo());
            m.put("lugar", i.getBarrio() != null ? i.getBarrio() + ", " + i.getCiudad() : i.getCiudad());
            m.put("precio", "$" + String.format(new Locale("es", "CO"), "%,d", i.getPrecio()).replace(',', '.')
                    + (i.getOperacion() == Operacion.ARRIENDO ? " al mes" : ""));
            m.put("enlace", base + "/inmuebles/" + i.getId());
            lista.add(m);
        }
        String asunto = nuevos.size() == 1 ? "Nuevo inmueble para tu alerta" : nuevos.size() + " inmuebles nuevos para tu alerta";
        correo.enviar(u.getEmail(), asunto, "alerta", Map.of(
                "nombre", u.getNombres() == null ? "" : u.getNombres(),
                "resumen", a.getResumen(),
                "inmuebles", lista,
                "enlace", base + "/alertas",
                "baja", base + "/alertas/baja?t=" + token,
                "politica", base + "/politica-de-datos#alertas"));
    }

    private static String nuevoToken() {
        byte[] b = new byte[32];
        AZAR.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
