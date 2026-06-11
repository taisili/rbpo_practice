package ru.mtuci.coursemanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/css/**",
                    "/js/**",

                    // OpenAPI / Swagger endpoints for ZAP API scan
                    "/v3/api-docs",
                    "/v3/api-docs/**",
                    "/swagger-ui.html",
                    "/swagger-ui/**",

                    // H2 console for local/test application
                    "/h2-console",
                    "/h2-console/**",

                    // Actuator endpoints for test DAST visibility
                    "/actuator",
                    "/actuator/**"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(withDefaults())
            .logout(logout -> logout.permitAll())
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/v3/api-docs/**",
                    "/h2-console/**",
                    "/api/**"
                )
            )
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
                .frameOptions(frame -> frame.sameOrigin())
                .contentTypeOptions(withDefaults())
                .addHeaderWriter(
                    new org.springframework.security.web.header.writers.StaticHeadersWriter(
                        "Permissions-Policy",
                        "geolocation=(), microphone=(), camera=()"
                    )
                )
                .addHeaderWriter(
                    new org.springframework.security.web.header.writers.StaticHeadersWriter(
                        "Referrer-Policy",
                        "no-referrer"
                    )
                )
                .httpStrictTransportSecurity(hsts -> hsts
                    .includeSubDomains(true)
                    .preload(false)
                    .maxAgeInSeconds(31536000)
                )
                .addHeaderWriter((req, res) ->
                    res.setHeader("Cross-Origin-Opener-Policy", "same-origin")
                )
                .addHeaderWriter((req, res) ->
                    res.setHeader("Cross-Origin-Embedder-Policy", "require-corp")
                )
                .addHeaderWriter((req, res) ->
                    res.setHeader("Cross-Origin-Resource-Policy", "same-origin")
                )
            );

        return http.build();
    }
}
