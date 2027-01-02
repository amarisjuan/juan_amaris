package com.juanamaris.inmobiliaria.contrato;

import com.juanamaris.inmobiliaria.service.GeografiaService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

/** Convierte las respuestas del formulario en los valores y bloques de la plantilla (sección 12 del formulario de Argenis). */
@Component
public class CalculoContrato {

    public static final String VERSION = "VIVIENDA-1";
    private static final String[] MESES = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
    private static final String COMPARTIDO = "Compartido entre los habitantes";

    private final FormularioContrato formulario;
    private final GeografiaService geografia;

    public CalculoContrato(FormularioContrato formulario, GeografiaService geografia) {
        this.formulario = formulario;
        this.geografia = geografia;
    }

    /** textos: lo que se imprime. bloques: partes del contrato que se incluyen. */
    public record Datos(Map<String, String> textos, Map<String, Boolean> bloques, List<String[]> inventario) {}

    static boolean esPension(Map<String, String> v) {
        return "cuarto".equals(v.get("tipoArriendo")) && FormularioContrato.largo(v, "duracionMeses") < 12
                && ("si".equals(v.get("incluyeServiciosAdicionales")) || "si".equals(v.get("amoblado")));
    }

    public Datos calcular(Map<String, String> v, String codigo, LocalDate generado) {
        Map<String, String> t = new HashMap<>();
        for (var p : formulario.pasos()) for (var c : p.campos()) {
            String s = v.get(c.nombre());
            if (s == null) continue;
            t.put(c.nombre(), switch (c.tipo()) {
                case "fecha" -> fecha(FormularioContrato.fecha(s));
                case "dinero" -> miles(Long.parseLong(s));
                case "hora" -> hora(s);
                case "municipio" -> geografia.porCodigo(s).orElseThrow().oficial();
                default -> s;
            });
        }
        Map<String, Boolean> b = new HashMap<>();
        boolean cuarto = es(v, "tipoArriendo", "cuarto"), pension = esPension(v);
        b.put("esCuarto", cuarto);
        b.put("esIndependiente", !cuarto);
        b.put("esPension", pension);
        b.put("noEsPension", !pension);
        b.put("esCompartida", cuarto && !pension);
        long arrendatarios = FormularioContrato.largo(v, "cantidadArrendatarios");
        b.put("arrendadorEsPersona", es(v, "arrendadorTipo", "persona"));
        b.put("arrendadorEsEmpresa", es(v, "arrendadorTipo", "empresa"));
        b.put("hayMatriculaArrendador", v.containsKey("arrendadorMatricula"));
        b.put("hayArrendatario2", arrendatarios >= 2);
        b.put("hayArrendatario3", arrendatarios >= 3);
        b.put("variosArrendatarios", arrendatarios >= 2);
        boolean codeudor = es(v, "garantia", "codeudor", "codeudorYPoliza");
        b.put("hayCodeudor", codeudor);
        b.put("hayPoliza", es(v, "garantia", "poliza", "codeudorYPoliza"));
        b.put("sinGarantia", es(v, "garantia", "ninguna"));
        b.put("hayGarantiaServicios", si(v, "pactaGarantiaServicios"));
        b.put("hayClausulaPenal", si(v, "pactaClausulaPenal"));
        b.put("hayInteresMora", si(v, "pactaInteresMora"));
        b.put("hayArea", v.containsKey("inmuebleArea"));
        b.put("hayMatriculaInmobiliaria", v.containsKey("inmuebleMatriculaInmobiliaria"));
        b.put("esPropiedadHorizontal", si(v, "propiedadHorizontal"));
        b.put("hayParqueadero", !es(v, "parqueadero", "ninguno"));
        b.put("sinParqueadero", es(v, "parqueadero", "ninguno"));
        b.put("hayCuartoUtil", si(v, "incluyeCuartoUtil"));
        b.put("amoblado", si(v, "amoblado"));
        b.put("hayInventario", si(v, "amoblado") || si(v, "agregaInventario"));
        b.put("aplicaTopeSismo", formulario.sismo(v) && si(v, "arrendadoAntesSismo"));
        b.put("reajusteIpc", es(v, "reajuste", "ipc"));
        b.put("sinReajuste", es(v, "reajuste", "sinReajuste"));
        b.put("hayServiciosCompartidos", List.of("servicioEnergia", "servicioAcueducto", "servicioGas", "servicioInternet").stream().anyMatch(k -> COMPARTIDO.equals(v.get(k))));
        b.put("administracionArrendador", es(v, "administracion", "arrendador"));
        b.put("administracionArrendatario", es(v, "administracion", "arrendatario"));
        b.put("sinAdministracion", !es(v, "administracion", "arrendador", "arrendatario"));
        boolean adicionales = si(v, "incluyeServiciosAdicionales");
        b.put("hayServiciosAdicionales", adicionales);
        b.put("adicionalesIncluidos", adicionales && es(v, "cobroServiciosAdicionales", "incluidos"));
        b.put("adicionalesAparte", adicionales && es(v, "cobroServiciosAdicionales", "aparte"));
        b.put("sinAdicionales", !adicionales && !si(v, "amoblado"));
        b.put("mascotasPermitidas", es(v, "mascotas", "permitidas"));
        b.put("mascotasConCondiciones", es(v, "mascotas", "conCondiciones"));
        b.put("mascotasProhibidas", es(v, "mascotas", "prohibidas"));
        b.put("fumarPermitido", es(v, "fumar", "permitido"));
        b.put("fumarEnZonas", es(v, "fumar", "enZonas"));
        b.put("fumarProhibido", es(v, "fumar", "prohibido"));
        b.put("visitasLibres", es(v, "visitas", "libres"));
        b.put("visitasConReglas", es(v, "visitas", "conReglas"));
        b.put("haySilencio", si(v, "pactaSilencio"));
        b.put("hayOtrasReglas", v.containsKey("otrasReglas"));
        b.put("subarriendoProhibido", es(v, "subarriendo", "prohibido"));
        b.put("subarriendoAutorizado", es(v, "subarriendo", "parcialAutorizado"));
        b.put("hayAcuerdosAdicionales", v.containsKey("acuerdosAdicionales"));
        b.put("aceptaNotificacionCorreo", es(v, "notificacion", "correo"));
        b.put("soloNotificacionPostal", es(v, "notificacion", "soloPostal"));
        b.put("firmaManuscrita", es(v, "tipoFirma", "manuscrita"));
        b.put("firmaElectronica", es(v, "tipoFirma", "electronica"));

        long canon = FormularioContrato.largo(v, "canon");
        t.put("canonLetras", NumerosEnLetras.pesos(canon));
        t.put("clausulaPenalValor", miles(canon * FormularioContrato.largo(v, "clausulaPenalCanones")));
        t.put("modalidadContrato", arrendatarios == 1 ? "individual" : "mancomunado");
        t.put("inmuebleDepartamento", geografia.porCodigo(v.get("inmuebleCiudad")).orElseThrow().departamento());
        t.put("fechaFin", fecha(FormularioContrato.fecha(v.get("fechaInicio")).plusMonths(FormularioContrato.largo(v, "duracionMeses")).minusDays(1)));
        t.put("numeroEjemplares", String.valueOf(1 + arrendatarios + (codeudor ? 1 : 0)));
        t.put("codigoDocumento", codigo);
        t.put("versionPlantilla", VERSION);
        t.put("fechaGeneracion", fecha(generado));
        return new Datos(t, b, FormularioContrato.filas(v.get("inventarioItems")));
    }

    private static boolean es(Map<String, String> v, String k, String... valores) { return List.of(valores).contains(v.getOrDefault(k, "")); }
    private static boolean si(Map<String, String> v, String k) { return "si".equals(v.get(k)); }

    public static String miles(long n) { return String.format(Locale.ROOT, "%,d", n).replace(',', '.'); }

    static String fecha(LocalDate f) { return f.getDayOfMonth() + " de " + MESES[f.getMonthValue() - 1] + " de " + f.getYear(); }

    private static String hora(String s) {
        int h = Integer.parseInt(s.substring(0, 2));
        return (h % 12 == 0 ? 12 : h % 12) + s.substring(2) + (h < 12 ? " a. m." : " p. m.");
    }
}
