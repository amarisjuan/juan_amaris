package com.juanamaris.inmobiliaria.service;

import com.juanamaris.inmobiliaria.model.Favorito;
import com.juanamaris.inmobiliaria.model.Inmueble;
import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.FavoritoRepository;
import com.juanamaris.inmobiliaria.repository.InmuebleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** "Guardar" inmuebles para verlos después. Solo se pueden guardar inmuebles visibles al público. */
@Service
public class FavoritoService {

    public static final int MAXIMO = 100;

    private final FavoritoRepository repo;
    private final InmuebleRepository inmuebles;
    private final InmuebleService inmuebleService;

    public FavoritoService(FavoritoRepository repo, InmuebleRepository inmuebles, InmuebleService inmuebleService) {
        this.repo = repo;
        this.inmuebles = inmuebles;
        this.inmuebleService = inmuebleService;
    }

    /** Guarda o quita. Devuelve true si quedó guardado. */
    @Transactional
    public boolean alternar(Usuario u, Long inmuebleId) {
        Inmueble i = inmuebleService.detallePublico(inmuebleId);
        var existente = repo.findByUsuarioAndInmueble(u, i);
        if (existente.isPresent()) {
            repo.delete(existente.get());
            return false;
        }
        if (repo.idsDe(u).size() >= MAXIMO) throw new IllegalArgumentException("Puedes guardar hasta " + MAXIMO + " inmuebles.");
        repo.save(new Favorito(u, i));
        return true;
    }

    @Transactional(readOnly = true)
    public boolean guardado(Usuario u, Long inmuebleId) {
        return u != null && repo.existsByUsuarioIdAndInmuebleId(u.getId(), inmuebleId);
    }

    /** Los guardados que siguen visibles, del más reciente al más antiguo. */
    @Transactional(readOnly = true)
    public List<Inmueble> de(Usuario u) {
        List<Long> ids = repo.idsDe(u);
        if (ids.isEmpty()) return List.of();
        Map<Long, Inmueble> porId = new HashMap<>();
        for (Inmueble i : inmuebles.conDetalle(ids)) porId.put(i.getId(), i);
        List<Inmueble> lista = new ArrayList<>();
        for (Long id : ids) {
            Inmueble i = porId.get(id);
            if (i != null && i.isActivo() && !i.isEnRevision() && !i.getPropietario().isBloqueado()) lista.add(i);
        }
        return lista;
    }
}
