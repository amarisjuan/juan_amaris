package com.juanamaris.inmobiliaria.service;

import com.juanamaris.inmobiliaria.model.Usuario;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * Autorización de tratamiento de datos (Ley 1581 de 2012, art. 9; Decreto 1377 de 2013, arts. 7 y 8).
 * Textos del borrador de Argenis (legal/.tmp/autorizacion_registro.md), versión 1.0. Si se cambia un texto,
 * subir VERSION: la prueba guarda la versión y el hash del texto exacto que vio la persona.
 */
@Service
public class AutorizacionDatos {

    /** Versión publicada de la política (la que acepta quien se registra hoy). */
    public static final String VERSION = "1.1";
    /**
     * Versiones cuya aceptación sigue vigente. La 1.1 solo agregó una finalidad opcional (alertas) que tiene su propia
     * autorización aparte (AutorizacionAlertas), así que quien aceptó la 1.0 no tiene que aceptar de nuevo (Argenis,
     * legal/.tmp/alertas_autorizacion.md, sección 3). Si un cambio futuro sí lo exige, quitar la versión vieja de aquí.
     */
    public static final java.util.Set<String> VIGENTES = java.util.Set.of("1.0", "1.1");
    public static final String CORREO_DATOS = "nidalinmuebles@gmail.com";

    private static final String FINAL = " para crear mi cuenta, publicar lo que yo decida, que otros usuarios me contacten, "
            + "prevenir fraudes y las demás finalidades de la Política de tratamiento de datos (versión " + VERSION
            + "), que leí. Autorizo que mis datos se guarden con proveedores fuera de Colombia (alojamiento y correo). "
            + "Sé que puedo conocer, actualizar, rectificar y suprimir mis datos y revocar esta autorización escribiendo a "
            + CORREO_DATOS + ".";

    public static final String TEXTO_CORREO = "Soy mayor de 18 años y autorizo a Nidal Inmuebles a tratar mis datos "
            + "personales (nombre, correo, celular y los que publique)" + FINAL;

    public static final String TEXTO_GOOGLE = "Soy mayor de 18 años y autorizo a Nidal Inmuebles a tratar los datos que "
            + "me entregó Google (nombre, apellido, correo e identificador de la cuenta), mi celular y los que publique" + FINAL;

    public static final String MENSAJE_FALTA = "Para continuar debes aceptar la Política de tratamiento de datos.";

    public enum Canal { REGISTRO_CORREO, GOOGLE, REAUTORIZACION, DEMO }

    private final Clock reloj;

    public AutorizacionDatos(Clock reloj) { this.reloj = reloj; }

    /** Anota en la cuenta la prueba de la autorización (no la guarda: lo hace quien llama, en su transacción). */
    public void anotar(Usuario u, Canal canal) {
        String texto = canal == Canal.GOOGLE ? TEXTO_GOOGLE : TEXTO_CORREO;
        u.setFechaAutorizacion(LocalDateTime.now(reloj));
        u.setVersionPolitica(VERSION);
        u.setCanalAutorizacion(canal.name());
        u.setTextoAutorizacionHash(hash(texto));
        u.setFechaRevocacion(null);
    }

    public static boolean vigente(Usuario u) {
        return u.getFechaAutorizacion() != null && u.getFechaRevocacion() == null && VIGENTES.contains(u.getVersionPolitica());
    }

    public static String hash(String texto) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
