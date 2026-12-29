package com.juanamaris.inmobiliaria.controller;

import com.juanamaris.inmobiliaria.service.AlmacenFotosService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.concurrent.TimeUnit;

/** Sirve las fotos en /fotos/{archivo}, estén en el disco o en la nube (el bucket es privado). */
@Controller
public class FotosController {

    private final AlmacenFotosService fotos;

    public FotosController(AlmacenFotosService fotos) { this.fotos = fotos; }

    @GetMapping("/fotos/{nombre}")
    public ResponseEntity<byte[]> foto(@PathVariable String nombre) {
        return fotos.leer(nombre)
                .map(f -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(f.tipo()))
                        // El nombre es aleatorio y la foto nunca cambia: el navegador la puede guardar 30 días
                        .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic().immutable())
                        .header("X-Content-Type-Options", "nosniff")
                        .body(f.datos()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
