package com.ticketapp.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * API güvenliği: Firebase JWT ile kimlik doğrulama, rol tabanlı yetkilendirme.
 * - Etkinlik listesi, soru-cevaplar ve sağlık kontrolü herkese açık.
 * - Sipariş vermek, geçmişi görmek ve soru sormak giriş gerektirir (ROLE_USER).
 * - /api/admin/** yalnızca admin (ROLE_ADMIN).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(
            HttpSecurity http,
            FirebaseRoleConverter roleConverter,
            SecurityErrorHandler errorHandler) throws Exception {
        return http
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Oturum çerezi yok, her istek Bearer token taşıyor: CSRF koruması gerekmez.
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET,
                                "/api/health", "/api/events", "/api/events/**")
                        .permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/orders", "/api/orders/**").hasRole("USER")
                        .requestMatchers(HttpMethod.POST, "/api/events/*/questions")
                        .hasRole("USER")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(roleConverter))
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler))
                .build();
    }
}
