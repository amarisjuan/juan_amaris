package com.juanamaris.inmobiliaria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, java.time.Clock reloj,
                                           com.juanamaris.inmobiliaria.service.IntentosIngreso intentos,
                                           org.springframework.beans.factory.ObjectProvider<org.springframework.security.oauth2.client.registration.ClientRegistrationRepository> clientesOAuth,
                                           com.juanamaris.inmobiliaria.service.IngresoGoogleService google,
                                           com.juanamaris.inmobiliaria.service.SesionService sesiones) throws Exception {
        // Antes de revisar la contraseña: si hay demasiados intentos fallidos, ni se intenta.
        http.addFilterBefore(new org.springframework.web.filter.OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest req, jakarta.servlet.http.HttpServletResponse res,
                                            jakarta.servlet.FilterChain cadena) throws jakarta.servlet.ServletException, java.io.IOException {
                if ("POST".equals(req.getMethod()) && (req.getContextPath() + "/login").equals(req.getRequestURI())
                        && intentos.bloqueado(req.getParameter("email"), req.getRemoteAddr())) {
                    res.sendRedirect(req.getContextPath() + "/login?intentos");
                    return;
                }
                cadena.doFilter(req, res);
            }
        }, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
        // Cabeceras (informe JDoor 001). La CSP va primero en modo "solo reporte" para ver qué rompería.
        http.headers(h -> h
                .referrerPolicy(r -> r.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicyHeader(p -> p.policy("camera=(), microphone=(), geolocation=(self), payment=()"))
                .contentSecurityPolicy(c -> c.policyDirectives("default-src 'self'; img-src 'self' data: https://*.tile.openstreetmap.org; "
                        + "script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; connect-src 'self' https://nominatim.openstreetmap.org; "
                        + "frame-ancestors 'none'; form-action 'self' https://accounts.google.com; base-uri 'self'; object-src 'none'")
                        .reportOnly()));
        http.authorizeHttpRequests(auth -> auth
                        // Cualquiera puede buscar y ver inmuebles
                        .requestMatchers(HttpMethod.GET, "/", "/estudiantes", "/companeros", "/inmuebles/{id:\\d+}", "/fotos/**",
                                "/css/**", "/fonts/**", "/js/**", "/img/**", "/favicon.svg", "/webjars/**", "/registro", "/login", "/error",
                                "/seguridad", "/anunciantes/{id:\\d+}", "/recuperar", "/restablecer", "/completar-registro", "/salud", "/politica-de-datos", "/privacidad", "/alertas/baja").permitAll()
                        .requestMatchers(HttpMethod.POST, "/registro", "/recuperar", "/restablecer", "/completar-registro", "/alertas/baja").permitAll()
                        // Contar el clic de contacto de un inmueble es público (redirige a WhatsApp)
                        .requestMatchers(HttpMethod.GET, "/contacto/inmueble/**").permitAll()
                        // Panel y registro de anunciantes: solo administradores
                        .requestMatchers("/admin/**", "/admin").hasRole("ADMIN")
                        // Para publicar o editar hay que iniciar sesión
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").usernameParameter("email")
                        // Guarda la hora del ingreso: si después cambia la contraseña, esta sesión se cierra.
                        .successHandler(new org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler() {
                            { setDefaultTargetUrl("/mis-inmuebles"); }
                            @Override
                            public void onAuthenticationSuccess(jakarta.servlet.http.HttpServletRequest req,
                                    jakarta.servlet.http.HttpServletResponse res,
                                    org.springframework.security.core.Authentication auth)
                                    throws java.io.IOException, jakarta.servlet.ServletException {
                                req.getSession().setAttribute(SesionBloqueada.INGRESO, java.time.LocalDateTime.now(reloj));
                                intentos.exito(auth.getName());
                                super.onAuthenticationSuccess(req, res, auth);
                            }
                        })
                        // Cuenta bloqueada: mensaje propio, sin revelar el motivo
                        .failureHandler((req, res, ex) -> {
                            boolean deshabilitada = ex instanceof org.springframework.security.authentication.DisabledException;
                            if (!deshabilitada) intentos.fallo(req.getParameter("email"), req.getRemoteAddr());
                            res.sendRedirect(req.getContextPath() + (deshabilitada ? "/login?bloqueado"
                                    : intentos.bloqueado(req.getParameter("email"), req.getRemoteAddr()) ? "/login?intentos" : "/login?error"));
                        })
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/").permitAll());
        // "Continuar con Google": solo si hay credenciales (GoogleConfig).
        if (clientesOAuth.getIfAvailable() != null) {
            http.oauth2Login(o -> o.loginPage("/login")
                    .successHandler((req, res, auth) -> {
                        var oidc = (org.springframework.security.oauth2.core.oidc.user.OidcUser) auth.getPrincipal();
                        var perfil = new com.juanamaris.inmobiliaria.service.IngresoGoogleService.PerfilGoogle(
                                oidc.getSubject(), oidc.getEmail(), oidc.getGivenName(), oidc.getFamilyName());
                        // La sesión de Google no se usa tal cual: se reemplaza por la de la cuenta del portal.
                        org.springframework.security.core.context.SecurityContextHolder.clearContext();
                        req.getSession().removeAttribute(
                                org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
                        String destino = switch (google.resolver(perfil, Boolean.TRUE.equals(oidc.getEmailVerified()))) {
                            case INGRESAR -> sesiones.iniciar(google.correoDeCuenta(perfil), req, res) ? "/mis-inmuebles" : "/login?bloqueado";
                            case COMPLETAR -> {
                                req.getSession().setAttribute(com.juanamaris.inmobiliaria.controller.GoogleController.PENDIENTE, perfil);
                                yield "/completar-registro";
                            }
                            case BLOQUEADO -> "/login?bloqueado";
                            case NO_VERIFICADO, CONFLICTO -> "/login?google";
                        };
                        res.sendRedirect(req.getContextPath() + destino);
                    })
                    .failureHandler((req, res, ex) -> res.sendRedirect(req.getContextPath() + "/login?google")));
        }
        return http.build();
    }
}
