package com.juanamaris.inmobiliaria.service;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Envía correos por Brevo: por su API HTTPS si hay BREVO_API_KEY (necesario en Railway, que bloquea SMTP en los planes
 * Trial y Hobby), o por SMTP si hay BREVO_SMTP_USUARIO/BREVO_SMTP_CLAVE. El envío va en segundo plano: así la respuesta tarda lo mismo exista o no la
 * cuenta, y un correo lento no bloquea la página. Sin credenciales configuradas no envía nada: deja el aviso en la
 * consola (modo desarrollo) para poder probar en local.
 */
@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);
    private final ObjectProvider<JavaMailSender> mailSender;
    private final TemplateEngine plantillas;
    private final ExecutorService cola = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "envio-correos");
        t.setDaemon(true);
        return t;
    });

    @Value("${spring.mail.username:}") private String usuarioSmtp;
    @Value("${BREVO_API_KEY:}") private String claveApi;
    private final java.net.http.HttpClient http = java.net.http.HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(10)).build();
    private final com.fasterxml.jackson.databind.ObjectMapper json = new com.fasterxml.jackson.databind.ObjectMapper();
    @Value("${app.correo.remitente}") private String remitente;
    @Value("${app.correo.nombre-remitente}") private String nombreRemitente;

    public CorreoService(ObjectProvider<JavaMailSender> mailSender, TemplateEngine plantillas) {
        this.mailSender = mailSender;
        this.plantillas = plantillas;
    }

    /** Al arrancar, dice en la consola si el correo está listo (sin mostrar la clave). */
    @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    public void avisarEstado() {
        if (porApi()) log.info("Correo: Brevo configurado (API). Remitente: {}", remitente);
        else if (configurado()) log.info("Correo: Brevo configurado (SMTP). Remitente: {}", remitente);
        else log.warn("Correo: NO configurado (falta BREVO_API_KEY, o BREVO_SMTP_USUARIO y BREVO_SMTP_CLAVE, en el .env de {}). "
                + "Los enlaces de recuperación saldrán aquí en la consola.", new java.io.File(".").getAbsoluteFile().getParent());
    }

    public boolean configurado() { return porApi() || (usuarioSmtp != null && !usuarioSmtp.isBlank()); }

    private boolean porApi() { return claveApi != null && !claveApi.isBlank(); }

    private void enviarPorApi(String para, String asunto, String html) throws Exception {
        var cuerpo = Map.of(
                "sender", Map.of("email", remitente, "name", nombreRemitente),
                "to", java.util.List.of(Map.of("email", para)),
                "subject", asunto,
                "htmlContent", html);
        var req = java.net.http.HttpRequest.newBuilder(java.net.URI.create("https://api.brevo.com/v3/smtp/email"))
                .timeout(java.time.Duration.ofSeconds(15))
                .header("api-key", claveApi)
                .header("content-type", "application/json")
                .header("accept", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(json.writeValueAsString(cuerpo)))
                .build();
        var res = http.send(req, java.net.http.HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() / 100 != 2) {
            // Brevo responde un código y un mensaje cortos, sin datos del destinatario.
            String detalle = res.body() == null ? "" : res.body();
            throw new IllegalStateException("Brevo respondió " + res.statusCode() + " "
                    + detalle.substring(0, Math.min(200, detalle.length())));
        }
    }

    /** Arma el correo con la plantilla templates/correo/{plantilla}.html y lo envía en segundo plano. */
    public void enviar(String para, String asunto, String plantilla, Map<String, Object> datos) {
        Context ctx = new Context(new java.util.Locale("es", "CO"));
        ctx.setVariables(datos);
        String html = plantillas.process("correo/" + plantilla, ctx);
        if (!configurado()) {
            log.warn("[CORREO NO ENVIADO - modo desarrollo, falta BREVO_API_KEY] Para: {} | Asunto: {} | Enlace: {}",
                    para, asunto, datos.getOrDefault("enlace", "(sin enlace)"));
            return;
        }
        cola.submit(() -> {
            try {
                if (porApi()) {
                    enviarPorApi(para, asunto, html);
                    log.info("Correo enviado: {}", asunto);
                    return;
                }
                MimeMessage m = mailSender.getObject().createMimeMessage();
                MimeMessageHelper h = new MimeMessageHelper(m, false, "UTF-8");
                h.setFrom(new InternetAddress(remitente, nombreRemitente, "UTF-8"));
                h.setTo(para);
                h.setSubject(asunto);
                h.setText(html, true);
                mailSender.getObject().send(m);
                log.info("Correo enviado: {}", asunto);
            } catch (Exception e) {
                // No se registra la dirección ni el contenido (datos personales y enlace secreto).
                log.error("No se pudo enviar el correo '{}': {}", asunto, e.getMessage());
            }
        });
    }
}
