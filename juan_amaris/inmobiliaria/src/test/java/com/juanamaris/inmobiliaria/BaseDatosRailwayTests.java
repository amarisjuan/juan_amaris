package com.juanamaris.inmobiliaria;

import com.juanamaris.inmobiliaria.config.BaseDatosRailwayAcceso;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BaseDatosRailwayTests {

    @Test
    void convierteLaDireccionDeRailwayAJdbc() {
        var p = BaseDatosRailwayAcceso.convertir("postgresql://usuario:cl%40ve@postgres.railway.internal:5432/railway");
        assertEquals("jdbc:postgresql://postgres.railway.internal:5432/railway", p.get("spring.datasource.url"));
        assertEquals("usuario", p.get("spring.datasource.username"));
        assertEquals("cl@ve", p.get("spring.datasource.password"));
        assertEquals("org.postgresql.Driver", p.get("spring.datasource.driver-class-name"));
    }

    @Test
    void ignoraOtrasDirecciones() {
        assertTrue(BaseDatosRailwayAcceso.convertir("jdbc:h2:file:./data").isEmpty());
    }
}
