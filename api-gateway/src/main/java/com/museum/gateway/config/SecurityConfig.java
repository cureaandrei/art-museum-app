package com.museum.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Coarse role-based access control at the gateway edge.
 * Downstream services validate JWTs again for defense in depth.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .httpBasic(b -> b.disable())
            .formLogin(f -> f.disable())
            .authorizeExchange(ex -> ex
                // Public auth flow
                .pathMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh").permitAll()
                .pathMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()

                // Public visitor reads
                .pathMatchers(HttpMethod.GET, "/api/artworks/**").permitAll()
                .pathMatchers(HttpMethod.GET, "/api/artists/**").permitAll()

                // Health/info/actuator
                .pathMatchers("/actuator/health", "/actuator/info").permitAll()

                // Artwork & artist mutations: EMPLOYEE/MANAGER
                .pathMatchers(HttpMethod.POST, "/api/artworks/**", "/api/artists/**").hasAnyRole("EMPLOYEE", "MANAGER")
                .pathMatchers(HttpMethod.PUT, "/api/artworks/**", "/api/artists/**").hasAnyRole("EMPLOYEE", "MANAGER")
                .pathMatchers(HttpMethod.DELETE, "/api/artworks/**", "/api/artists/**").hasAnyRole("EMPLOYEE", "MANAGER")

                // Sales: EMPLOYEE/MANAGER
                .pathMatchers("/api/sales/**").hasAnyRole("EMPLOYEE", "MANAGER")

                // Export: EMPLOYEE/MANAGER (admin user-export uses /api/users/...)
                .pathMatchers("/api/export/**").hasAnyRole("EMPLOYEE", "MANAGER")

                // Statistics: MANAGER only
                .pathMatchers("/api/statistics/**").hasRole("MANAGER")

                // User CRUD: ADMINISTRATOR only
                .pathMatchers("/api/users/**").hasRole("ADMINISTRATOR")

                // Notifications service is internal; reject directly from outside
                .pathMatchers("/api/notifications/**").denyAll()

                .anyExchange().authenticated()
            );
        return http.build();
    }
}
