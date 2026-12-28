package com.juanamaris.inmobiliaria.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;

/**
 * "Continuar con Google". Solo se activa si hay GOOGLE_CLIENT_ID en el .env; si no, el portal funciona igual que antes.
 * Se piden solo openid, email y profile (nombre): no requiere la revisión larga de Google.
 */
@Configuration
@ConditionalOnExpression("!'${app.google.client-id:}'.isBlank()")
public class GoogleConfig {

    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(
            @Value("${app.google.client-id}") String id, @Value("${app.google.client-secret:}") String secreto) {
        return new InMemoryClientRegistrationRepository(CommonOAuth2Provider.GOOGLE.getBuilder("google")
                .clientId(id).clientSecret(secreto).scope("openid", "email", "profile").build());
    }
}
