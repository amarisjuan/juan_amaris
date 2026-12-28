package com.juanamaris.inmobiliaria.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Si existe la variable DATABASE_URL (la que da PostgreSQL de Railway, con forma
 * postgresql://usuario:clave@host:puerto/base), el portal usa esa base en vez de H2.
 * Sin la variable no cambia nada (H2 en archivo, como siempre).
 */
public class BaseDatosRailway implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment env, SpringApplication app) {
        String url = env.getProperty("DATABASE_URL");
        if (url == null || url.isBlank()) return;
        Map<String, Object> props = convertir(url.trim());
        if (props.isEmpty()) return;
        env.getPropertySources().addFirst(new MapPropertySource("baseDatosRailway", props));
    }

    static Map<String, Object> convertir(String url) {
        Map<String, Object> p = new HashMap<>();
        if (!(url.startsWith("postgresql://") || url.startsWith("postgres://"))) return p;
        URI u = URI.create(url.replaceFirst("^postgres(ql)?://", "http://"));
        int puerto = u.getPort() > 0 ? u.getPort() : 5432;
        String consulta = u.getRawQuery() == null ? "" : "?" + u.getRawQuery();
        p.put("spring.datasource.url", "jdbc:postgresql://" + u.getHost() + ":" + puerto + u.getRawPath() + consulta);
        p.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
        String info = u.getRawUserInfo();
        if (info != null) {
            int i = info.indexOf(':');
            p.put("spring.datasource.username", decodificar(i < 0 ? info : info.substring(0, i)));
            p.put("spring.datasource.password", i < 0 ? "" : decodificar(info.substring(i + 1)));
        }
        return p;
    }

    private static String decodificar(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }
}
