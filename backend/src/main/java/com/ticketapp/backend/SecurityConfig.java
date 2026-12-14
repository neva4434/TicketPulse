package com.ticketapp.backend;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        return http
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.ignoringRequestMatchers(
        "/api/orders",
        "/api/orders/**",
        "/api/events/*/questions",
        "/api/admin/messages/*",
        "/api/admin/stock/*",
        "/api/admin/events",
        "/api/admin/events/*"))                       .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET,
                                "/api/health", "/api/events", "/api/events/**")
                        .permitAll()
                        .requestMatchers("/api/orders", "/api/orders/**")
                        .authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/events/*/questions")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/admin/messages")
                        .authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/admin/messages/*")
.authenticated()
.requestMatchers(HttpMethod.DELETE, "/api/admin/messages/*")
.authenticated()
.requestMatchers(HttpMethod.GET, "/api/admin/stock")
.authenticated()
.requestMatchers(HttpMethod.PATCH, "/api/admin/stock/*")
.authenticated()
.requestMatchers(HttpMethod.POST, "/api/admin/events")
.authenticated()
.requestMatchers(HttpMethod.PATCH, "/api/admin/events/*")
.authenticated()
.requestMatchers(HttpMethod.DELETE, "/api/admin/events/*")
.authenticated()
.anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}