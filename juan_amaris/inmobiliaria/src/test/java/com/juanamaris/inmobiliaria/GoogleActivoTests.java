package com.juanamaris.inmobiliaria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Con credenciales de Google (de prueba): aparece el botón y lleva a Google con los permisos mínimos. */
@SpringBootTest(properties = {
        // MockMvc usa sesiones simuladas: aquí se prueban sin Spring Session JDBC (en el portal real sí se usa)
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.session.SessionAutoConfiguration",
        "spring.datasource.url=jdbc:h2:mem:google;DB_CLOSE_DELAY=-1",
        "app.uploads.dir=target/test-uploads",
        "spring.mail.username=",
        "app.google.client-id=id-de-prueba.apps.googleusercontent.com",
        "app.google.client-secret=secreto-de-prueba"})
@AutoConfigureMockMvc
class GoogleActivoTests {

    @Autowired MockMvc mvc;

    @Test
    void elBotonApareceYLlevaAGoogle() throws Exception {
        mvc.perform(get("/login")).andExpect(content().string(containsString("Continuar con Google")))
                .andExpect(content().string(containsString("/oauth2/authorization/google")));
        mvc.perform(get("/registro")).andExpect(content().string(containsString("Registrarme con Google")));
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", startsWith("https://accounts.google.com/o/oauth2/v2/auth")))
                .andExpect(header().string("Location", containsString("scope=openid%20email%20profile")))
                .andExpect(header().string("Location", containsString("state=")))
                .andExpect(header().string("Location", containsString("nonce=")));
    }
}
