package com.juanamaris.inmobiliaria.service;

import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.CompaneroRepository;
import com.juanamaris.inmobiliaria.repository.InmuebleRepository;
import com.juanamaris.inmobiliaria.repository.TokenRecuperacionRepository;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * "Eliminar mi cuenta" (Ley 1581 de 2012 art. 8 lit. e; Decreto 1377 de 2013 art. 9).
 * Borra anuncios, fotos, publicaciones de compañeros y enlaces de recuperación, y anonimiza la cuenta.
 * Conserva solo lo que la Política de tratamiento de datos dice que se guarda por un tiempo:
 * la prueba de la autorización (5 años), el registro de anunciante (5 años desde la última publicación)
 * y los reportes (2 años).
 */
@Service
public class EliminacionCuentaService {

    private final UsuarioRepository usuarios;
    private final InmuebleRepository inmuebles;
    private final CompaneroRepository companeros;
    private final TokenRecuperacionRepository tokens;
    private final AlmacenFotosService fotos;
    private final PasswordEncoder encoder;
    @org.springframework.beans.factory.annotation.Autowired
    private com.juanamaris.inmobiliaria.repository.FavoritoRepository favoritos;
    @org.springframework.beans.factory.annotation.Autowired
    private AlertaService alertas;
    @org.springframework.beans.factory.annotation.Autowired
    private com.juanamaris.inmobiliaria.contrato.ContratoService contratos;

    public EliminacionCuentaService(UsuarioRepository usuarios, InmuebleRepository inmuebles, CompaneroRepository companeros,
                                    TokenRecuperacionRepository tokens, AlmacenFotosService fotos, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.inmuebles = inmuebles;
        this.companeros = companeros;
        this.tokens = tokens;
        this.fotos = fotos;
        this.encoder = encoder;
    }

    @Transactional
    public void eliminar(Long usuarioId) {
        Usuario u = usuarios.findById(usuarioId).orElseThrow();
        if ("ADMIN".equals(u.getRol())) throw new IllegalStateException("La cuenta de administrador no se puede eliminar desde aquí.");
        for (var i : inmuebles.findByPropietarioOrderByFechaPublicacionDesc(u)) {
            i.getFotos().forEach(fotos::eliminar);
            favoritos.borrarDeInmueble(i);
            inmuebles.delete(i);
        }
        companeros.deleteAll(companeros.findByAutorOrderByFechaPublicacionDesc(u));
        tokens.deleteByUsuario(u);
        favoritos.borrarDeUsuario(u);
        alertas.borrarPorEliminacion(u);
        contratos.borrarPorEliminacion(u);
        LocalDateTime ahora = LocalDateTime.now();
        u.setEmail("eliminada-" + u.getId() + "@cuenta-eliminada.invalid");
        u.setNombres("Cuenta");
        u.setApellidos("eliminada");
        u.setNombre("Cuenta eliminada");
        u.setCelular("3000000000"); // marcador: la validación exige un celular; la cuenta queda bloqueada y sin anuncios
        u.setGoogleId(null);
        u.setPassword(encoder.encode(UUID.randomUUID().toString()));
        u.setBloqueado(true);
        u.setFechaRevocacion(ahora);
        u.setCredencialesCambiadasEn(ahora);
        u.setEliminadaEn(ahora);
        usuarios.save(u);
    }
}
