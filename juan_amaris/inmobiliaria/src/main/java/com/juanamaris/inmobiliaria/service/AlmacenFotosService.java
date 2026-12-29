package com.juanamaris.inmobiliaria.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.*;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Guarda las fotos con un nombre aleatorio para que nadie pueda sobrescribir archivos.
 * Si hay un almacenamiento en la nube compatible con S3 configurado (FOTOS_S3_*), las fotos nuevas van ahí y las que
 * estaban en el disco se copian solas al arrancar (el disco queda como respaldo). Si no, todo queda en el disco.
 */
@Service
public class AlmacenFotosService {

    private static final Logger log = LoggerFactory.getLogger(AlmacenFotosService.class);
    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");
    private static final Map<String, String> TIPOS = Map.of(
            "jpg", "image/jpeg", "png", "image/png", "webp", "image/webp");
    /** Solo nombres generados por el portal: evita leer cualquier otro archivo. */
    public static final Pattern NOMBRE_VALIDO = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)");
    private static final String PREFIJO = "fotos/";

    private final Path carpeta;
    private final S3Client nube;
    private final String bucket;

    public AlmacenFotosService(@Value("${app.uploads.dir}") String dir,
                               @Value("${app.fotos.s3.endpoint:}") String endpoint,
                               @Value("${app.fotos.s3.bucket:}") String bucket,
                               @Value("${app.fotos.s3.region:auto}") String region,
                               @Value("${app.fotos.s3.access-key:}") String accessKey,
                               @Value("${app.fotos.s3.secret-key:}") String secretKey,
                               @Value("${app.fotos.s3.path-style:false}") boolean pathStyle) throws IOException {
        this.carpeta = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(carpeta);
        if (!bucket.isBlank() && !accessKey.isBlank() && !secretKey.isBlank()) {
            var b = S3Client.builder()
                    .httpClient(UrlConnectionHttpClient.create())
                    .region(Region.of(region.isBlank() ? "auto" : region))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                    .forcePathStyle(pathStyle);
            if (!endpoint.isBlank()) b.endpointOverride(URI.create(endpoint));
            this.nube = b.build();
            this.bucket = bucket;
            log.info("Fotos: almacenamiento en la nube activo (bucket {})", bucket);
        } else {
            this.nube = null;
            this.bucket = null;
            log.info("Fotos: se guardan en el disco ({})", carpeta);
        }
    }

    public boolean enLaNube() { return nube != null; }

    public String guardar(MultipartFile archivo) {
        String ext = EXTENSIONES.get(archivo.getContentType());
        if (ext == null) {
            throw new IllegalArgumentException("Solo se permiten fotos JPG, PNG o WEBP");
        }
        String nombre = UUID.randomUUID() + ext;
        try (InputStream in = archivo.getInputStream()) {
            // Sin metadatos: las fotos de celular traen la ubicación GPS exacta (consulta legal 001)
            byte[] limpia = LimpiadorMetadatos.limpiar(in.readAllBytes(), archivo.getContentType());
            if (nube != null) subir(nombre, limpia);
            else Files.write(carpeta.resolve(nombre), limpia);
        } catch (IOException | S3Exception e) {
            throw new IllegalStateException("No se pudo guardar la foto", e);
        }
        return nombre;
    }

    public void eliminar(String nombre) {
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) return;
        try {
            if (nube != null) nube.deleteObject(r -> r.bucket(bucket).key(PREFIJO + nombre));
        } catch (S3Exception e) {
            log.warn("No se pudo borrar la foto {} de la nube: {}", nombre, e.getMessage());
        }
        try {
            Files.deleteIfExists(carpeta.resolve(nombre));
        } catch (IOException ignored) {
            // si no se puede borrar el archivo no bloqueamos al usuario
        }
    }

    /** La foto para mostrarla: de la nube y, si no está ahí (fotos viejas), del disco. */
    public Optional<Foto> leer(String nombre) {
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) return Optional.empty();
        String tipo = TIPOS.get(nombre.substring(nombre.lastIndexOf('.') + 1));
        if (nube != null) {
            try {
                return Optional.of(new Foto(nube.getObjectAsBytes(r -> r.bucket(bucket).key(PREFIJO + nombre)).asByteArray(), tipo));
            } catch (NoSuchKeyException e) {
                // puede estar todavía solo en el disco
            } catch (S3Exception e) {
                log.warn("No se pudo leer la foto {} de la nube: {}", nombre, e.getMessage());
            }
        }
        Path archivo = carpeta.resolve(nombre);
        try {
            return Files.isRegularFile(archivo) ? Optional.of(new Foto(Files.readAllBytes(archivo), tipo)) : Optional.empty();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /** Al arrancar con la nube activa, copia las fotos del disco que aún no estén allá (no borra las del disco). */
    @EventListener(ApplicationReadyEvent.class)
    public void copiarFotosDelDisco() {
        if (nube == null) return;
        Thread hilo = new Thread(() -> {
            int copiadas = 0, fallidas = 0;
            try (Stream<Path> archivos = Files.list(carpeta)) {
                for (Path p : (Iterable<Path>) archivos::iterator) {
                    String nombre = p.getFileName().toString();
                    if (!NOMBRE_VALIDO.matcher(nombre).matches() || existe(nombre)) continue;
                    try {
                        subir(nombre, Files.readAllBytes(p));
                        copiadas++;
                    } catch (IOException | S3Exception e) {
                        fallidas++;
                    }
                }
            } catch (IOException | RuntimeException e) {
                log.warn("No se pudieron copiar las fotos del disco a la nube: {}", e.getMessage());
            }
            if (copiadas + fallidas > 0) log.info("Fotos copiadas del disco a la nube: {} (fallidas: {})", copiadas, fallidas);
        }, "copiar-fotos");
        hilo.setDaemon(true);
        hilo.start();
    }

    private boolean existe(String nombre) {
        try {
            nube.headObject(r -> r.bucket(bucket).key(PREFIJO + nombre));
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) return false;
            throw e;
        }
    }

    private void subir(String nombre, byte[] datos) {
        String tipo = TIPOS.get(nombre.substring(nombre.lastIndexOf('.') + 1));
        nube.putObject(r -> r.bucket(bucket).key(PREFIJO + nombre).contentType(tipo), RequestBody.fromBytes(datos));
    }

    public record Foto(byte[] datos, String tipo) {}
}
