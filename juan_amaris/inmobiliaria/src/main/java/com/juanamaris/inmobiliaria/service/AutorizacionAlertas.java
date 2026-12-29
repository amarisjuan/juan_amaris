package com.juanamaris.inmobiliaria.service;

import com.juanamaris.inmobiliaria.model.Usuario;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Autorización APARTE y opcional para alertas por correo (Ley 1581 de 2012, arts. 9 y 12; Decreto 1377 de 2013,
 * arts. 5, 7 y 8). Textos de Argenis (legal/.tmp/alertas_autorizacion.md), aprobados por el usuario.
 * Si cambia un texto, subir VERSION_TEXTO: la prueba guarda la versión y el hash del texto exacto que vio la persona.
 */
@Service
public class AutorizacionAlertas {

    public static final String VERSION_TEXTO = "ALERTAS-1";
    public static final String CANAL = "CREAR_ALERTA";

    public static final String TEXTO = "Autorizo a Nidal Inmuebles a usar mi correo y los criterios de esta alerta para "
            + "avisarme de inmuebles nuevos que coincidan (máximo un correo al día por alerta). Es opcional y puedo "
            + "retirarla cuando quiera.";

    public static final String LEER_MAS = "Guardamos tu correo y los criterios que elijas (ciudad, universidad, operación, "
            + "tipo y precio máximo) solo mientras la alerta esté activa. Los correos los envía Brevo, nuestro proveedor de "
            + "correo, desde servidores en la Unión Europea. Cada correo trae un enlace para dejar de recibirlos. También "
            + "puedes borrar tus alertas en \"Mis alertas\" o escribir a " + AutorizacionDatos.CORREO_DATOS + ". Si no "
            + "aceptas, tu cuenta sigue funcionando igual: solo no podrás crear alertas.";

    public static final String MENSAJE_FALTA = "Para recibir alertas por correo debes marcar la autorización. "
            + "Si no la marcas, tu cuenta sigue funcionando igual.";

    /** Medios de revocación (se guardan en la prueba). */
    public enum Medio { ENLACE_CORREO, MIS_ALERTAS, BORRAR_ULTIMA, ELIMINAR_CUENTA, RECLAMO }

    private final Clock reloj;

    public AutorizacionAlertas(Clock reloj) { this.reloj = reloj; }

    public static boolean vigente(Usuario u) {
        return u.getAlertasAutorizadasEn() != null && u.getAlertasRevocadasEn() == null
                && VERSION_TEXTO.equals(u.getAlertasVersionTexto());
    }

    /** Anota la prueba (no guarda: lo hace quien llama, dentro de su transacción). */
    public void anotar(Usuario u) {
        u.setAlertasAutorizadasEn(LocalDateTime.now(reloj));
        u.setAlertasVersionPolitica(AutorizacionDatos.VERSION);
        u.setAlertasVersionTexto(VERSION_TEXTO);
        u.setAlertasTextoHash(AutorizacionDatos.hash(TEXTO + "\n" + LEER_MAS));
        u.setAlertasRevocadasEn(null);
        u.setAlertasMedioRevocacion(null);
    }

    public void revocar(Usuario u, Medio medio) {
        if (u.getAlertasAutorizadasEn() == null || u.getAlertasRevocadasEn() != null) return;
        u.setAlertasRevocadasEn(LocalDateTime.now(reloj));
        u.setAlertasMedioRevocacion(medio.name());
    }
}
