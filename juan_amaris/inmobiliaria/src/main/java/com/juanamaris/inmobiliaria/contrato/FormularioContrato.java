package com.juanamaris.inmobiliaria.contrato;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.juanamaris.inmobiliaria.service.GeografiaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.time.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Preguntas del contrato de vivienda y sus validaciones (V1 a V15 de Argenis, legal/.tmp/contratos/formulario.md).
 * Las preguntas están en datos/contratos/formulario-vivienda-1.json; los nombres son los mismos de la plantilla.
 */
@Component
public class FormularioContrato {

    /** si: condición para mostrarlo. "a=x|y" (una de), "a!=x", "&" (y), ";" (o), "@sismo" (regla temporal). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Campo(String nombre, String etiqueta, String tipo, List<List<String>> opciones, boolean obligatorio, String si,
                        Integer min, Integer max, String ayuda, String inicial) {
        public boolean ancho() { return Set.of("parrafo", "tabla", "casilla").contains(tipo); }
    }
    public record Paso(String titulo, String intro, List<Campo> campos) {}

    static final String FILA = "\n", CELDA = "\t";
    static final int MAX_FILAS = 100;
    private static final LocalDate FIN_TOPE_SISMO = LocalDate.of(2027, 3, 18);
    /** Departamentos de la emergencia por el sismo del 10 de agosto de 2026 (Decreto Legislativo 1423 de 2026). */
    private static final Set<String> DEPARTAMENTOS_SISMO = Set.of("antioquia", "caldas", "cauca", "choco", "quindio", "cundinamarca",
            "risaralda", "huila", "valle del cauca", "tolima", "norte de santander", "bolivar", "narino", "sucre", "caqueta", "santander");
    private static final Pattern CORREO = Pattern.compile("[^\\s@<>\"]+@[^\\s@<>\"]+\\.[^\\s@<>\"]{2,}");
    private static final List<String> TEXTOS_LIBRES = List.of("mascotasCondiciones", "visitasReglas", "subarriendoCondiciones", "otrasReglas", "acuerdosAdicionales");
    private static final Pattern DEPOSITO_CON_VALOR = Pattern.compile("(deposito|caucion)[^.]{0,60}(\\$|\\d{4,}|\\d[.,]\\d{3}|pesos|\\bmes(es)?\\b|canon)");
    private static final Pattern GARANTIA_PROHIBIDA = Pattern.compile("deposito|caucion|\\bprenda\\b|garantia en dinero|mes(es)? de garantia|dinero en garantia|(letra|pagare) en blanco");
    private static final Pattern REGLA_ILEGAL = Pattern.compile("\\braza|negr[oa]s\\b|venezolan|extranjer|nacionalidad|homosexual|\\bgay|lesbian|\\btrans\\b|orientacion sexual"
            + "|religi|discapaci|embaraz|(sin|no)[^.]{0,20}(hijos|ninos)|chapa|cerradura|cortar[^.]{0,20}(luz|agua|gas|servicio|energia)|renuncia|sin (previo )?(aviso|permiso)|desaloj|sacar[^.]{0,30}(inmediat|sin juez)");
    private static final Charset LATINO = Charset.forName("windows-1252");

    private final List<Paso> pasos;
    private final GeografiaService geografia;
    private final Clock reloj;
    private final double ipc;

    public FormularioContrato(ObjectMapper json, GeografiaService geografia, Clock reloj,
                              @Value("${app.contratos.ipc-anterior}") double ipc) throws java.io.IOException {
        try (var in = new ClassPathResource("datos/contratos/formulario-vivienda-1.json").getInputStream()) {
            this.pasos = json.readValue(in, new TypeReference<>() {});
        }
        this.geografia = geografia;
        this.reloj = reloj;
        this.ipc = ipc;
    }

    public List<Paso> pasos() { return pasos; }

    LocalDate hoy() { return LocalDate.now(reloj.withZone(ZoneId.of("America/Bogota"))); }

    // ---------- Condiciones ----------

    public boolean aplica(Campo c, Map<String, String> v) {
        if (c.si() == null) return true;
        for (String grupo : c.si().split(";")) {
            boolean todas = true;
            for (String t : grupo.split("&")) todas &= termino(t, v);
            if (todas) return true;
        }
        return false;
    }

    private boolean termino(String t, Map<String, String> v) {
        if (t.equals("@sismo")) return sismo(v);
        boolean distinto = t.contains("!=");
        String[] p = t.split(distinto ? "!=" : "=", 2);
        String valor = v.getOrDefault(p[0], "");
        if (valor.isEmpty()) return false;
        return distinto != List.of(p[1].split("\\|")).contains(valor);
    }

    boolean sismo(Map<String, String> v) {
        return !hoy().isAfter(FIN_TOPE_SISMO) && geografia.porCodigo(v.getOrDefault("inmuebleCiudad", ""))
                .map(m -> DEPARTAMENTOS_SISMO.contains(simple(m.departamento()))).orElse(false);
    }

    /** Quita las respuestas de preguntas que ya no aplican (un campo que no aplica no se guarda). */
    void podar(Map<String, String> v) {
        boolean cambio = true;
        while (cambio) {
            cambio = false;
            for (Paso p : pasos) for (Campo c : p.campos())
                if (v.containsKey(c.nombre()) && !aplica(c, v)) { v.remove(c.nombre()); cambio = true; }
        }
    }

    // ---------- Lectura ----------

    /** Respuestas de un paso, limpias. No valida: eso lo hace {@link #errores}. */
    Map<String, String> leer(int n, Map<String, String[]> enviado, Map<String, String> actuales) {
        Map<String, String> v = new LinkedHashMap<>(actuales);
        for (Campo c : pasos.get(n - 1).campos()) {
            String valor;
            if (c.tipo().equals("tabla")) valor = tabla(enviado);
            else {
                String[] e = enviado.get(c.nombre());
                valor = limpiar(c, e == null || e.length == 0 ? "" : e[0]);
            }
            if (valor.isEmpty()) v.remove(c.nombre()); else v.put(c.nombre(), valor);
        }
        podar(v);
        return v;
    }

    private static String limpiar(Campo c, String s) {
        String t = texto(s);
        return switch (c.tipo()) {
            case "casilla" -> t.isEmpty() ? "" : "si";
            case "dinero" -> t.replaceAll("[$.\\s]", "");
            case "telefono" -> t.replaceAll("[\\s().-]", "");
            case "parrafo" -> t.replaceAll("[.\\s]+$", "");
            default -> c.nombre().endsWith("NumeroDocumento") ? t.replaceAll("[.\\s]", "").toUpperCase(Locale.ROOT) : t;
        };
    }

    /** Una sola línea, sin caracteres de control ni de uso privado (la plantilla los usa como marcas). */
    static String texto(String s) {
        return s == null ? "" : java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFC)
                .replaceAll("[\\p{Cc}\\s\\u00A0]+", " ").replaceAll("[\\p{Co}\\p{Cf}\\p{Cn}]", "").trim();
    }

    private static String tabla(Map<String, String[]> e) {
        String[] cant = e.getOrDefault("inventarioCantidad", new String[0]), elem = e.getOrDefault("inventarioElemento", new String[0]),
                est = e.getOrDefault("inventarioEstado", new String[0]);
        List<String> filas = new ArrayList<>();
        for (int i = 0; i < Math.min(elem.length, MAX_FILAS + 1); i++) {
            String a = i < cant.length ? texto(cant[i]) : "", b = texto(elem[i]), d = i < est.length ? texto(est[i]) : "";
            if (!b.isEmpty() || !d.isEmpty()) filas.add(a + CELDA + b + CELDA + d);
        }
        return String.join(FILA, filas);
    }

    public static List<String[]> filas(String tabla) {
        if (tabla == null || tabla.isEmpty()) return List.of();
        return Arrays.stream(tabla.split(FILA)).map(f -> f.split(CELDA, -1)).toList();
    }

    // ---------- Validación ----------

    /** Errores del paso n (1..): campo y mensaje. Vacío = se puede continuar. */
    public Map<String, String> errores(int n, Map<String, String> v) {
        Map<String, String> e = new LinkedHashMap<>();
        Map<String, String> reglas = reglas(v);
        for (Campo c : pasos.get(n - 1).campos()) {
            if (!aplica(c, v)) continue;
            String valor = v.getOrDefault(c.nombre(), "");
            String m = valor.isEmpty() ? (c.obligatorio() ? falta(c) : null) : formato(c, valor, v);
            if (m == null) m = reglas.get(c.nombre());
            if (m != null) e.put(c.nombre(), m);
        }
        return e;
    }

    /** Primer paso con algo por completar, o 0 si todo está listo. */
    public int primerPasoIncompleto(Map<String, String> v) {
        for (int i = 1; i <= pasos.size(); i++) if (!errores(i, v).isEmpty()) return i;
        return 0;
    }

    private static String falta(Campo c) {
        return switch (c.tipo()) {
            case "lista", "sino", "municipio" -> "Elige una opción";
            case "casilla" -> "Un menor de edad no puede firmar solo este contrato. Debe firmar como arrendatario su padre, madre o "
                    + "representante legal. No escribas datos del menor.";
            case "tabla" -> "Agrega al menos un elemento";
            default -> "Este dato es necesario";
        };
    }

    private String formato(Campo c, String s, Map<String, String> v) {
        // El PDF usa el alfabeto latino: mejor avisar que imprimir un nombre incompleto
        if (!LATINO.newEncoder().canEncode(s.replace(FILA, " ").replace(CELDA, " "))) return "Hay un carácter que no se puede imprimir. Usa letras, números y signos comunes.";
        if (c.nombre().endsWith("NumeroDocumento")) return documento(v.getOrDefault(c.nombre().replace("Numero", "Tipo"), ""), s);
        switch (c.tipo()) {
            case "lista": return c.opciones().stream().anyMatch(o -> o.get(0).equals(s)) ? null : "Elige una opción";
            case "sino": return s.equals("si") || s.equals("no") ? null : "Elige una opción";
            case "municipio": return geografia.porCodigo(s).isPresent() ? null : "Elige una ciudad de la lista";
            case "correo": return s.length() <= 120 && CORREO.matcher(s).matches() ? null : "Revisa el correo";
            case "telefono": return s.matches("\\+?\\d{7,15}") ? null : "Escribe entre 7 y 15 números";
            case "fecha": return fecha(s) == null ? "Revisa la fecha" : null;
            case "hora": return s.matches("([01]\\d|2[0-3]):[0-5]\\d") ? null : "Revisa la hora";
            case "entero", "dinero": {
                if (!s.matches("\\d{1,13}")) return "Escribe solo números";
                long x = Long.parseLong(s);
                long min = c.min() == null ? 1 : c.min(), max = c.max() == null ? 999_999_999_999L : c.max();
                return x < min ? "El mínimo es " + CalculoContrato.miles(min) : x > max ? "El máximo es " + CalculoContrato.miles(max) : null;
            }
            case "tabla": {
                var filas = filas(s);
                if (filas.size() > MAX_FILAS) return "Máximo " + MAX_FILAS + " elementos";
                for (String[] f : filas) {
                    if (!f[0].matches("[1-9]\\d{0,3}")) return "Revisa la cantidad de cada elemento";
                    if (f[1].isEmpty() || f[2].isEmpty()) return "Escribe el elemento y su estado en cada fila";
                    if (f[1].length() > 100 || f[2].length() > 100) return "Cada texto del inventario puede tener hasta 100 letras";
                }
                return null;
            }
            default:
                if (c.min() != null && s.length() < c.min()) return "Escribe al menos " + c.min() + " letras";
                return s.length() > (c.max() == null ? 200 : c.max()) ? "Máximo " + c.max() + " letras" : null;
        }
    }

    /** V4. */
    private static String documento(String tipo, String n) {
        boolean bien = switch (tipo) {
            case "cédula de ciudadanía" -> n.matches("\\d{5,10}");
            case "cédula de extranjería" -> n.matches("[A-Z0-9]{4,10}");
            case "pasaporte" -> n.matches("[A-Z0-9]{5,20}");
            case "Permiso por Protección Temporal (PPT)" -> n.matches("\\d{5,15}");
            case "NIT" -> nit(n);
            default -> true; // falta el tipo: el error sale en ese campo
        };
        return bien ? null : tipo.equals("NIT") ? "Escribe el NIT con su dígito de verificación, por ejemplo 900123456-8" : "Revisa el número de documento";
    }

    static boolean nit(String n) {
        if (!n.matches("\\d{9}-?\\d")) return false;
        String d = n.replace("-", "");
        int[] peso = {41, 37, 29, 23, 19, 17, 13, 7, 3};
        int suma = 0;
        for (int i = 0; i < 9; i++) suma += (d.charAt(i) - '0') * peso[i];
        int r = suma % 11;
        return d.charAt(9) - '0' == (r > 1 ? 11 - r : r);
    }

    /** Reglas legales que bloquean: campo donde se muestran y mensaje. */
    private Map<String, String> reglas(Map<String, String> v) {
        Map<String, String> e = new HashMap<>();
        if (!v.getOrDefault("usoInmueble", "vivienda").equals("vivienda")) // V1
            e.put("usoInmueble", "Este contrato es solo para vivienda. Los locales, oficinas, bodegas y el alojamiento por días tienen otras reglas.");
        if ("si".equals(v.get("pideDeposito"))) // V3
            e.put("pideDeposito", "En vivienda urbana no se puede pedir depósito ni dinero de garantía, aunque se llame de otra forma o se ponga en otro "
                    + "documento. Puedes pactar un codeudor o una póliza de arrendamiento.");
        boolean empresa = "empresa".equals(v.get("arrendadorTipo"));
        String td = v.get("arrendadorTipoDocumento");
        if (td != null && empresa != td.equals("NIT"))
            e.put("arrendadorTipoDocumento", empresa ? "Para una empresa elige NIT" : "El NIT es solo para empresas");
        // Documentos repetidos entre las partes
        Map<String, String> vistos = new HashMap<>();
        for (String k : List.of("arrendador", "arrendatario1", "arrendatario2", "arrendatario3", "codeudor")) {
            String n = v.get(k + "NumeroDocumento");
            if (n != null && vistos.put(v.get(k + "TipoDocumento") + n, k) != null)
                e.put(k + "NumeroDocumento", "Este documento ya está en otra de las partes");
        }
        long firman = largo(v, "cantidadArrendatarios");
        if (v.containsKey("numeroOcupantes") && largo(v, "numeroOcupantes") < firman)
            e.put("numeroOcupantes", "No puede ser menor que las " + firman + " personas que firman");
        long canon = largo(v, "canon");
        long comercial = largo(v, "valorComercial"), catastral = largo(v, "avaluoCatastral");
        if (canon > 0 && comercial > 0 && !"cuarto".equals(v.get("tipoArriendo"))) { // V8
            long base = catastral > 0 ? Math.min(comercial, 2 * catastral) : comercial;
            if (canon > base / 100) e.put("canon", "El canon pasa el máximo legal: 1 % del valor comercial, que no puede ser mayor a 2 veces el avalúo "
                    + "catastral. El máximo aquí es $" + CalculoContrato.miles(base / 100) + ".");
        }
        if (canon > 0 && largo(v, "valorServiciosAdicionales") * 2 > canon) // V12
            e.put("valorServiciosAdicionales", "Los servicios adicionales no pueden costar más de la mitad del canon.");
        LocalDate inicio = fecha(v.get("fechaInicio")), hoy = hoy();
        if (inicio != null && (inicio.isBefore(hoy.minusDays(30)) || inicio.isAfter(hoy.plusMonths(12))))
            e.put("fechaInicio", "Debe estar entre hace 30 días y dentro de 12 meses");
        for (String k : List.of("fechaEntrega", "fechaPrimerPago", "fechaFirma")) {
            LocalDate f = fecha(v.get(k));
            if (f != null && (f.isBefore(hoy.minusDays(60)) || f.isAfter(hoy.plusMonths(14)))) e.put(k, "Revisa el año de la fecha");
        }
        for (String k : TEXTOS_LIBRES) // V3b
            if (DEPOSITO_CON_VALOR.matcher(simple(v.get(k))).find())
                e.put(k, "Parece un depósito en dinero, y la ley lo prohíbe en vivienda. Quítalo para continuar.");
        return e;
    }

    /** Avisos que no bloquean: se muestran antes de generar. */
    public List<String> advertencias(Map<String, String> v) {
        List<String> a = new ArrayList<>();
        if (CalculoContrato.esPension(v)) // V13
            a.add("Por ser un cuarto con servicios o muebles y durar menos de un año, la ley lo trata como pensión: cualquiera puede terminarlo con "
                    + "10 días de aviso y sin indemnización.");
        if (!v.getOrDefault("arrendadorCalidad", "propietario").equals("propietario")) // V5
            a.add("Ten a mano el poder, el contrato de administración o la autorización escrita. La otra parte puede pedírtelo.");
        if ("si".equals(v.get("masDeCincoContratos")) && !v.containsKey("arrendadorMatricula")) // V6
            a.add("Si arriendas más de 5 veces o te dedicas a arrendar, debes tener matrícula de arrendador ante la alcaldía y ponerla en el contrato.");
        if (!v.containsKey("valorComercial") || !v.containsKey("avaluoCatastral") || "cuarto".equals(v.get("tipoArriendo"))) // V8b
            a.add("No pudimos revisar el tope del canon. Recuerda: máximo 1 % del valor comercial del inmueble o de la parte arrendada.");
        if (sismo(v) && "si".equals(v.get("arrendadoAntesSismo")) && largo(v, "canon") > largo(v, "ultimoCanonAntesSismo") * (1 + ipc / 100)) // V9
            a.add("Hasta el 18 de marzo de 2027, en los municipios afectados por el sismo del 10 de agosto de 2026 el canon de un contrato nuevo no puede "
                    + "pasar el último canon anterior al sismo más el IPC. Confirma si tu municipio y tu inmueble están cubiertos.");
        LocalDate firma = fecha(v.get("fechaFirma")), pago = fecha(v.get("fechaPrimerPago")), entrega = fecha(v.get("fechaEntrega")), inicio = fecha(v.get("fechaInicio"));
        if (firma != null && ((pago != null && pago.isBefore(firma)) || (entrega != null && entrega.isBefore(firma)))) // V10
            a.add("No es recomendable pagar ni entregar antes de firmar. Revisa las fechas.");
        if (entrega != null && inicio != null && entrega.isAfter(inicio))
            a.add("El inmueble se entregaría después de empezar el contrato. ¿Es correcto?");
        if (largo(v, "valorAdministracion") > largo(v, "canon")) a.add("Revisa el valor de la administración: es mayor que el canon."); // V11
        for (String k : TEXTOS_LIBRES) {
            String t = simple(v.get(k));
            if (GARANTIA_PROHIBIDA.matcher(t).find()) a.add("Parece que escribiste un depósito o garantía prohibida en «" + etiqueta(k) + "». Revisa el texto.");
            if (REGLA_ILEGAL.matcher(t).find()) a.add("Lo que escribiste en «" + etiqueta(k) + "» puede ser ilegal o no tener efecto. Revísalo y cámbialo."); // V14
        }
        if ("electronica".equals(v.get("tipoFirma"))) // V15
            a.add("El portal no firma por ustedes. Usen un servicio de firma que identifique a cada persona y detecte cambios. Pegar la foto de una firma "
                    + "no es suficiente prueba.");
        return a;
    }

    private String etiqueta(String nombre) {
        return pasos.stream().flatMap(p -> p.campos().stream()).filter(c -> c.nombre().equals(nombre)).findFirst().map(Campo::etiqueta).orElse(nombre);
    }

    static LocalDate fecha(String s) {
        try { return s == null ? null : LocalDate.parse(s); } catch (DateTimeException e) { return null; }
    }

    static long largo(Map<String, String> v, String k) {
        String s = v.get(k);
        return s != null && s.matches("\\d{1,13}") ? Long.parseLong(s) : 0;
    }

    private static String simple(String s) {
        return java.text.Normalizer.normalize(s == null ? "" : s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
