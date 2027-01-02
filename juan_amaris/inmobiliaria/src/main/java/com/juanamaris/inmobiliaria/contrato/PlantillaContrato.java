package com.juanamaris.inmobiliaria.contrato;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Llena la plantilla del contrato. Lo que escribe la persona entra siempre como texto: primero se pone una marca interna y
 * se interpreta el formato; los valores se colocan al final, así nunca pueden crear títulos, tablas ni otros marcadores.
 */
@Component
public class PlantillaContrato {

    public enum Tipo { TITULO, SUBTITULO, PARRAFO, VINETA, NUMERAL, FIRMA, TABLA }
    public record Trozo(String texto, boolean negrita, boolean cursiva) {}
    /** lineas: texto normal (FIRMA tiene varias). filas: solo TABLA; la primera es el encabezado. separado: deja espacio antes. */
    public record Bloque(Tipo tipo, List<List<Trozo>> lineas, List<List<List<Trozo>>> filas, boolean separado) {}
    public record Documento(List<Bloque> cuerpo, String pie) {}

    private static final Pattern SI = Pattern.compile("\\{\\{#si (\\w+)}}(.*?)\\{\\{/si}}", Pattern.DOTALL);
    private static final Pattern PLURAL = Pattern.compile("\\{\\{(\\w+)}}((?: [a-záéíóúñ]+\\((?:s|es)\\))+)");
    private static final Pattern CAMPO = Pattern.compile("\\{\\{(\\w+)}}");
    private static final Pattern FORMATO = Pattern.compile("\\*\\*([^*]+)\\*\\*|\\*([^*]+)\\*");
    private static final Pattern MARCA = Pattern.compile("\uE000(\\d+)\uE001");
    private static final char QUITADO = '\uE002';

    private final String cuerpo, pie;

    public PlantillaContrato() throws java.io.IOException {
        String t = new ClassPathResource("datos/contratos/vivienda-1.md").getContentAsString(StandardCharsets.UTF_8);
        String[] p = t.split("<!-- PIE -->");
        cuerpo = p[0].strip();
        pie = p[1].strip();
    }

    public Documento llenar(CalculoContrato.Datos d) {
        List<String> valores = new ArrayList<>();
        return new Documento(bloques(preparar(cuerpo, d, valores), valores), poner(preparar(pie, d, valores), valores));
    }

    private static String preparar(String t, CalculoContrato.Datos d, List<String> valores) {
        t = SI.matcher(t).replaceAll(m -> {
            Boolean v = d.bloques().get(m.group(1));
            if (v == null) throw new IllegalStateException("Bloque sin definir: " + m.group(1));
            return Matcher.quoteReplacement(v ? m.group(2) : String.valueOf(QUITADO));
        });
        // "{{n}} mes(es)" -> "1 mes" o "6 meses"
        t = PLURAL.matcher(t).replaceAll(m -> Matcher.quoteReplacement("{{" + m.group(1) + "}}" + plural(m.group(2), "1".equals(d.textos().get(m.group(1))))));
        StringBuilder filas = new StringBuilder();
        for (String[] f : d.inventario()) {
            for (String c : f) filas.append("| ").append(marca(c, valores)).append(' ');
            filas.append("|\n");
        }
        t = t.replace("{{inventarioItems}}", filas.toString().stripTrailing());
        return CAMPO.matcher(t).replaceAll(m -> {
            String v = d.textos().get(m.group(1));
            if (v == null) throw new IllegalStateException("Dato sin definir: " + m.group(1));
            return marca(v, valores);
        });
    }

    private static String plural(String s, boolean uno) {
        if (uno) return s.replaceAll("\\((s|es)\\)", "");
        return s.replaceAll("ción\\(es\\)", "ciones").replace("canon(es)", "cánones").replaceAll("\\((s|es)\\)", "$1");
    }

    private static String marca(String valor, List<String> valores) {
        valores.add(valor);
        return "\uE000" + (valores.size() - 1) + "\uE001";
    }

    private static String poner(String t, List<String> valores) {
        return MARCA.matcher(t).replaceAll(m -> Matcher.quoteReplacement(valores.get(Integer.parseInt(m.group(1)))));
    }

    private static List<Bloque> bloques(String t, List<String> valores) {
        List<Bloque> r = new ArrayList<>();
        boolean separado = false;
        String[] lineas = t.split("\n");
        for (int i = 0; i < lineas.length; i++) {
            String l = lineas[i];
            String s = l.replace(String.valueOf(QUITADO), "").strip();
            if (s.isEmpty()) { separado |= l.isBlank(); continue; } // línea que quedó vacía por un bloque que no aplica: no separa
            if (s.startsWith("|")) {
                List<List<List<Trozo>>> filas = new ArrayList<>();
                for (; i < lineas.length && lineas[i].strip().startsWith("|"); i++) {
                    String f = lineas[i].strip();
                    if (f.startsWith("|---")) continue;
                    filas.add(Arrays.stream(f.substring(1, f.length() - 1).split("\\|")).map(c -> trozos(c.strip(), valores)).toList());
                }
                i--;
                r.add(new Bloque(Tipo.TABLA, List.of(), filas, true));
            } else if (s.startsWith("Firma: ")) {
                List<List<Trozo>> f = new ArrayList<>();
                for (; i < lineas.length && !lineas[i].isBlank(); i++) {
                    String x = lineas[i].replace(String.valueOf(QUITADO), "").strip();
                    if (!x.isEmpty()) f.add(trozos(x, valores));
                }
                i--;
                r.add(new Bloque(Tipo.FIRMA, f, List.of(), true));
            } else {
                Tipo tipo = s.startsWith("## ") ? Tipo.SUBTITULO : s.startsWith("# ") ? Tipo.TITULO : s.startsWith("- ") ? Tipo.VINETA
                        : s.matches("\\d\\. .*") ? Tipo.NUMERAL : Tipo.PARRAFO;
                if (tipo == Tipo.TITULO || tipo == Tipo.SUBTITULO || tipo == Tipo.VINETA) s = s.substring(s.indexOf(' ') + 1);
                r.add(new Bloque(tipo, List.of(trozos(s, valores)), List.of(), separado));
            }
            separado = false;
        }
        return r;
    }

    private static List<Trozo> trozos(String s, List<String> valores) {
        List<Trozo> r = new ArrayList<>();
        Matcher m = FORMATO.matcher(s);
        int desde = 0;
        while (m.find()) {
            if (m.start() > desde) r.add(new Trozo(poner(s.substring(desde, m.start()), valores), false, false));
            r.add(new Trozo(poner(m.group(1) != null ? m.group(1) : m.group(2), valores), m.group(1) != null, m.group(2) != null));
            desde = m.end();
        }
        if (desde < s.length()) r.add(new Trozo(poner(s.substring(desde), valores), false, false));
        return r;
    }
}
