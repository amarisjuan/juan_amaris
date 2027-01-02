package com.juanamaris.inmobiliaria.contrato;

import com.juanamaris.inmobiliaria.model.Usuario;
import com.juanamaris.inmobiliaria.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.session.SessionAutoConfiguration",
        "spring.datasource.url=jdbc:h2:mem:contratos;DB_CLOSE_DELAY=-1", "app.uploads.dir=target/test-uploads", "spring.mail.username="})
@AutoConfigureMockMvc
class ContratosTests {

    static final String ADMIN = "admin@inmobiliaria.co";
    @Autowired MockMvc mvc;
    @Autowired FormularioContrato formulario;
    @Autowired CalculoContrato calculo;
    @Autowired PlantillaContrato plantilla;
    @Autowired PdfContrato pdf;
    @Autowired ContratoService servicio;
    @Autowired ContratoRepository repo;
    @Autowired UsuarioRepository usuarios;
    @Autowired com.juanamaris.inmobiliaria.service.GeografiaService geografia;

    Long admin() { return usuarios.findByEmailIgnoreCase(ADMIN).orElseThrow().getId(); }

    /** Apartamento completo en Medellín con un arrendatario. */
    Map<String, String> ejemplo() {
        String hoy = LocalDate.now().toString();
        Map<String, String> v = new LinkedHashMap<>();
        String[] d = {"usoInmueble", "vivienda", "tipoArriendo", "inmuebleCompleto", "cantidadArrendatarios", "1", "pideDeposito", "no", "mayoresDeEdad", "si",
                "inmuebleTipo", "Apartamento", "inmuebleCiudad", "05001", "inmuebleDireccion", "Calle 50 # 40-20 apto 301", "inmuebleBarrio", "Laureles",
                "numeroHabitaciones", "2", "numeroBanos", "1", "propiedadHorizontal", "no", "parqueadero", "ninguno", "incluyeCuartoUtil", "no", "numeroLlaves", "2",
                "amoblado", "no", "agregaInventario", "no",
                "arrendadorTipo", "persona", "arrendadorNombre", "Ana Prueba Gómez", "arrendadorTipoDocumento", "cédula de ciudadanía", "arrendadorNumeroDocumento", "1000001",
                "arrendadorCalidad", "propietario", "arrendadorDireccion", "Carrera 1 # 2-3", "arrendadorCiudad", "05001", "arrendadorTelefono", "3000000001",
                "arrendadorCorreo", "ana@example.com", "masDeCincoContratos", "no",
                "arrendatario1Nombre", "Luis Ejemplo Díaz", "arrendatario1TipoDocumento", "cédula de ciudadanía", "arrendatario1NumeroDocumento", "1000002",
                "arrendatario1Telefono", "3000000002", "arrendatario1Correo", "luis@example.com", "arrendatariosDireccion", "la del inmueble arrendado", "numeroOcupantes", "2",
                "canon", "1500000", "modalidadPago", "mes anticipado", "diasPago", "5", "medioPago", "transferencia o consignación bancaria", "fechaInicio", hoy,
                "duracionMeses", "12", "fechaEntrega", hoy, "fechaPrimerPago", hoy, "reajuste", "ipc", "arrendadoAntesSismo", "no",
                "servicioEnergia", "El arrendatario", "servicioAcueducto", "El arrendatario", "servicioGas", "No aplica", "servicioInternet", "El arrendatario",
                "pactaGarantiaServicios", "no", "incluyeServiciosAdicionales", "no", "garantia", "ninguna", "pactaClausulaPenal", "no", "pactaInteresMora", "si",
                "mascotas", "prohibidas", "fumar", "prohibido", "visitas", "libres", "pactaSilencio", "no", "subarriendo", "prohibido",
                "ciudadFirma", "05001", "fechaFirma", hoy, "tipoFirma", "manuscrita", "notificacion", "correo"};
        for (int i = 0; i < d.length; i += 2) v.put(d[i], d[i + 1]);
        formulario.podar(v);
        return v;
    }

    Map<String, String> con(String... cambios) {
        Map<String, String> v = ejemplo();
        for (int i = 0; i < cambios.length; i += 2) v.put(cambios[i], cambios[i + 1]);
        return v;
    }

    Map<String, String> errores(Map<String, String> v) {
        Map<String, String> e = new LinkedHashMap<>();
        for (int i = 1; i <= formulario.pasos().size(); i++) e.putAll(formulario.errores(i, v));
        return e;
    }

    String texto(Map<String, String> v) {
        var doc = plantilla.llenar(calculo.calcular(v, "NI-PRUEBA", LocalDate.now()));
        return doc.cuerpo().stream().map(b -> b.lineas().stream().map(l -> l.stream().map(PlantillaContrato.Trozo::texto).collect(Collectors.joining()))
                .collect(Collectors.joining("\n")) + b.filas().stream().map(f -> f.stream().map(c -> c.stream().map(PlantillaContrato.Trozo::texto)
                .collect(Collectors.joining())).collect(Collectors.joining(" | "))).collect(Collectors.joining("\n"))).collect(Collectors.joining("\n")) + "\n" + doc.pie();
    }

    @Test
    void valorEnLetras() {
        assertEquals("un millón quinientos mil pesos colombianos", NumerosEnLetras.pesos(1_500_000));
        assertEquals("un millón de pesos colombianos", NumerosEnLetras.pesos(1_000_000));
        assertEquals("veintiún mil pesos colombianos", NumerosEnLetras.pesos(21_000));
        assertEquals("novecientos ochenta y un mil cien pesos colombianos", NumerosEnLetras.pesos(981_100));
        assertEquals("dos millones trescientos dieciséis mil quinientos cuarenta y tres pesos colombianos", NumerosEnLetras.pesos(2_316_543));
        assertEquals("mil pesos colombianos", NumerosEnLetras.pesos(1_000));
    }

    @Test
    void contratoCompletoConSusDatos() {
        assertEquals(Map.of(), errores(ejemplo()));
        String t = texto(ejemplo());
        for (String s : List.of("Ana Prueba Gómez, mayor de edad, con cédula de ciudadanía n.º 1000001", "$1.500.000 (un millón quinientos mil pesos colombianos)",
                "Tiene 2 habitaciones y 1 baño.", "El contrato dura 12 meses", "con 2 juegos de llaves", "Medellín, Antioquia", "No se permite fumar ni vapear",
                "en 2 ejemplares", "Nidal Inmuebles no es parte de este contrato", "No se exige ni se entrega depósito en dinero"))
            assertTrue(t.contains(s), s + "\n---\n" + t);
        assertFalse(t.contains("CODEUDOR"));
        assertFalse(t.contains("ANEXO 1"));
    }

    @Test
    void reglasDeLaLeyQueBloquean() {
        assertTrue(errores(con("usoInmueble", "comercio")).containsKey("usoInmueble"));
        assertTrue(errores(con("pideDeposito", "si")).containsKey("pideDeposito"));
        assertTrue(errores(con("mayoresDeEdad", "")).containsKey("mayoresDeEdad"));
        // Canon: 1 % del valor comercial, y este no pasa de 2 veces el avalúo
        assertTrue(errores(con("valorComercial", "140000000")).containsKey("canon"));
        assertFalse(errores(con("valorComercial", "150000000")).containsKey("canon"));
        assertTrue(errores(con("valorComercial", "300000000", "avaluoCatastral", "70000000")).get("canon").contains("1.400.000"));
        assertTrue(errores(con("arrendatario1NumeroDocumento", "1000001")).containsKey("arrendatario1NumeroDocumento"));
        assertTrue(errores(con("arrendadorTipoDocumento", "NIT", "arrendadorNumeroDocumento", "9001234568")).containsKey("arrendadorTipoDocumento"));
        assertTrue(errores(con("acuerdosAdicionales", "El arrendatario entrega un depósito de un mes")).containsKey("acuerdosAdicionales"));
        assertTrue(errores(con("incluyeServiciosAdicionales", "si", "serviciosAdicionales", "aseo", "cobroServiciosAdicionales", "aparte",
                "valorServiciosAdicionales", "800000")).containsKey("valorServiciosAdicionales"));
        assertTrue(errores(con("arrendadorNombre", "山田 太郎")).containsKey("arrendadorNombre"));
        assertTrue(FormularioContrato.nit("800197268-4") && !FormularioContrato.nit("800197268-5"));
        assertTrue(formulario.advertencias(con("otrasReglas", "No se aceptan personas extranjeras")).stream().anyMatch(a -> a.contains("puede ser ilegal")));
        assertTrue(formulario.advertencias(con("tipoArriendo", "cuarto", "amoblado", "si", "duracionMeses", "6")).stream().anyMatch(a -> a.contains("pensión")));
    }

    /** Lo que escribe la persona nunca cambia la estructura del contrato. */
    @Test
    void losDatosSonSoloTexto() {
        String malo = "{{canon}} **negrita** {{#si esCuarto}} | <script>x</script> $1 \\";
        var v = con("arrendadorNombre", malo, "amoblado", "si", "inventarioItems", "1\t# nevera | buena\tok {{fechaFin}}", "estadoInmueble", "bien");
        assertTrue(texto(v).contains(malo + ", mayor de edad"));
        var tabla = plantilla.llenar(calculo.calcular(v, "X", LocalDate.now())).cuerpo().stream().filter(b -> b.tipo() == PlantillaContrato.Tipo.TABLA).toList().get(1);
        assertEquals(3, tabla.filas().get(1).size());
        assertEquals("a b", FormularioContrato.texto("a\uE0001\uE001\u0000\n\tb").replace("1", ""));
    }

    /** Cientos de contratos al azar: todos se arman completos, sin marcas sueltas, y el PDF se crea. */
    @Test
    void todasLasCombinacionesArmanUnContrato() {
        Random r = new Random(7);
        Set<String> bloques = new HashSet<>();
        for (int k = 0; k < 400; k++) {
            Map<String, String> v = new LinkedHashMap<>(ejemplo());
            for (int vuelta = 0; vuelta < 4; vuelta++) {
                for (var p : formulario.pasos()) for (var c : p.campos()) {
                    if (!formulario.aplica(c, v) || Set.of("usoInmueble", "pideDeposito", "mayoresDeEdad").contains(c.nombre())) continue;
                    if (vuelta > 0 && v.containsKey(c.nombre())) continue;
                    if (!c.obligatorio() && r.nextBoolean()) { v.remove(c.nombre()); continue; }
                    String x = switch (c.tipo()) {
                        case "lista" -> c.opciones().get(r.nextInt(c.opciones().size())).get(0);
                        case "sino" -> r.nextBoolean() ? "si" : "no";
                        case "municipio" -> geografia.todos().get(r.nextInt(geografia.todos().size())).codigo();
                        case "entero" -> String.valueOf(c.min() + r.nextInt(Math.min(3, c.max() - c.min() + 1)));
                        case "dinero" -> c.nombre().equals("canon") ? "1000000" : c.nombre().startsWith("valorC") || c.nombre().startsWith("avaluo") ? "200000000" : "300000";
                        case "fecha" -> LocalDate.now().plusDays(r.nextInt(20)).toString();
                        case "hora" -> "22:30";
                        case "telefono" -> "3001234567";
                        case "correo" -> "a@example.com";
                        case "tabla" -> "1\tnevera\tbuena" + "\n2\tcamas\tnuevas".repeat(r.nextInt(3));
                        default -> c.nombre().endsWith("NumeroDocumento") ? String.valueOf(1_000_000 + Math.abs(c.nombre().hashCode()) % 8_000_000) : "texto de prueba " + r.nextInt(99);
                    };
                    v.put(c.nombre(), x);
                }
                boolean emp = "empresa".equals(v.get("arrendadorTipo"));
                v.put("arrendadorTipoDocumento", emp ? "NIT" : "cédula de ciudadanía");
                v.put("arrendadorNumeroDocumento", emp ? "8001972684" : "1000001");
                v.put("numeroOcupantes", "3");
                formulario.podar(v);
            }
            assertEquals(Map.of(), errores(v));
            var datos = calculo.calcular(v, "NI-PRUEBA", LocalDate.now());
            datos.bloques().forEach((b, si) -> bloques.add(b + si));
            String t = texto(v);
            assertFalse(t.matches("(?s).*(\\{\\{|}}|\\(s\\)|\\(es\\)|[\uE000-\uE002]|null|\\*\\*).*"), t);
            if (k % 20 == 0) assertTrue(pdf.crear(plantilla.llenar(datos), "NI-PRUEBA").length > 5000);
        }
        // Se probaron las dos caras de cada bloque
        bloques.stream().map(b -> b.replaceAll("(true|false)$", "")).distinct()
                .filter(b -> !b.equals("aplicaTopeSismo")) // regla temporal: deja de existir el 18 de marzo de 2027
                .forEach(b -> assertTrue(bloques.contains(b + "true") && bloques.contains(b + "false"), b));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void recorridoCompletoHastaElPdf() throws Exception {
        mvc.perform(get("/contratos/nuevo")).andExpect(status().isOk()).andExpect(content().string(containsString("Autorizo a Nidal Inmuebles")));
        mvc.perform(post("/contratos").with(csrf()).param("autoriza", "true")).andExpect(redirectedUrl("/contratos/nuevo"));
        String url = mvc.perform(post("/contratos").with(csrf()).param("autoriza", "true").param("declara", "true"))
                .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        String base = url.replace("/paso/1", "");
        // No se puede saltar al final
        mvc.perform(get(base + "/paso/9")).andExpect(redirectedUrl(base + "/paso/1"));
        mvc.perform(get(base)).andExpect(redirectedUrl(base + "/paso/1"));
        // Con errores no avanza ni guarda
        mvc.perform(post(base + "/paso/1").with(csrf()).param("usoInmueble", "comercio")).andExpect(status().isOk())
                .andExpect(content().string(containsString("solo para vivienda")));
        Map<String, String> v = con("garantia", "codeudor", "codeudorNombre", "Eva <b>Fiadora</b>", "codeudorTipoDocumento", "pasaporte", "codeudorNumeroDocumento", "AB12345",
                "codeudorDireccion", "Calle 9 # 8-7", "codeudorCiudad", "63001", "codeudorTelefono", "300 000 0003", "codeudorCorreo", "eva@example.com", "canon", "1.500.000");
        for (int n = 1; n <= 9; n++) {
            mvc.perform(get(base + "/paso/" + n)).andExpect(status().isOk());
            var q = post(base + "/paso/" + n).with(csrf());
            for (var c : formulario.pasos().get(n - 1).campos()) if (v.containsKey(c.nombre())) q.param(c.nombre(), v.get(c.nombre()));
            mvc.perform(q).andExpect(redirectedUrl(n < 9 ? base + "/paso/" + (n + 1) : base));
        }
        mvc.perform(get(base)).andExpect(status().isOk()).andExpect(content().string(containsString("Eva &lt;b&gt;Fiadora&lt;/b&gt;")))
                .andExpect(content().string(containsString("Armenia"))).andExpect(content().string(containsString("35.000")));
        mvc.perform(get(base + "/pdf")).andExpect(status().isNotFound()); // todavía es borrador
        mvc.perform(post(base + "/generar").with(csrf())).andExpect(redirectedUrl(base));
        mvc.perform(get(base + "/pdf")).andExpect(status().isNotFound()); // faltó la casilla
        mvc.perform(post(base + "/generar").with(csrf()).param("acepta", "true"));
        mvc.perform(get(base)).andExpect(content().string(containsString("Tu contrato está listo")));
        byte[] b = mvc.perform(get(base + "/pdf")).andExpect(status().isOk()).andExpect(header().string("Cache-Control", containsString("no-store")))
                .andReturn().getResponse().getContentAsByteArray();
        PdfReader lector = new PdfReader(b);
        StringBuilder t = new StringBuilder();
        for (int i = 1; i <= lector.getNumberOfPages(); i++) {
            String pag = new PdfTextExtractor(lector).getTextFromPage(i);
            assertTrue(pag.contains("Nidal Inmuebles"), "página " + i);
            t.append(pag);
        }
        assertTrue(t.toString().contains("Luis Ejemplo"));
        // Ya generado no se edita
        mvc.perform(post(base + "/paso/1").with(csrf())).andExpect(status().isNotFound());
        Contrato c = repo.findById(Long.valueOf(base.replaceAll("\\D", ""))).orElseThrow();
        assertTrue(c.getDatosAceptados().startsWith("CONTRATOS-1:") && c.getUsoAceptado().startsWith("CONTRATO-USO-1:"));
        // A los 30 días se borra el contenido y queda solo la prueba
        c.setGenerado(LocalDateTime.now().minusDays(31));
        repo.save(c);
        servicio.limpiar();
        assertNull(repo.findById(c.getId()).orElseThrow().getDatos());
        mvc.perform(get(base + "/pdf")).andExpect(status().isNotFound());
    }

    @Test
    void cerradoAlPublicoYPrivado() throws Exception {
        mvc.perform(get("/contratos")).andExpect(status().is3xxRedirection()); // pide ingresar
        Usuario otro = usuarios.findAll().stream().filter(u -> !"ADMIN".equals(u.getRol())).findFirst().orElseThrow();
        mvc.perform(get("/contratos").with(user(otro.getEmail()).roles("USER"))).andExpect(status().isNotFound());
        mvc.perform(post("/contratos").with(csrf()).with(user(otro.getEmail()).roles("USER")).param("autoriza", "true").param("declara", "true")).andExpect(status().isNotFound());
        mvc.perform(get("/mi-cuenta").with(user(otro.getEmail()).roles("USER"))).andExpect(content().string(not(containsString("Mis contratos"))));
        // El contrato de una cuenta no se abre desde otra, ni siquiera desde la del administrador
        Long id = servicio.crear(otro.getId(), null, true, true);
        mvc.perform(get("/contratos/" + id + "/paso/1").with(user(ADMIN).roles("ADMIN"))).andExpect(status().isNotFound());
        mvc.perform(post("/contratos/" + id + "/eliminar").with(csrf()).with(user(ADMIN).roles("ADMIN"))).andExpect(status().isNotFound());
        // Borrador sin cambios por 7 días: se borra
        Contrato c = repo.findById(id).orElseThrow();
        c.setActualizado(LocalDateTime.now().minusDays(8));
        repo.save(c);
        servicio.limpiar();
        assertTrue(repo.findById(id).isEmpty());
    }
}
