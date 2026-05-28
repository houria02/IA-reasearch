package com.ia_technology.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // Public endpoints (no login needed)
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/uploads/**").authenticated()
                

               // Authenticated GET endpoints (must be logged in)
               .requestMatchers(HttpMethod.GET, "/api/announcements/**").authenticated()
               .requestMatchers(HttpMethod.GET, "/api/publications/**").authenticated()
               .requestMatchers(HttpMethod.GET, "/api/researchers/**").authenticated()
               .requestMatchers(HttpMethod.GET, "/api/domains/**").authenticated()

                // Admin only
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/researchers/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/researchers/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/researchers/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/publications/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/publications/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/publications/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/domains/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/domains/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/domains/**").hasRole("ADMIN")

                // Moderator and Admin
                .requestMatchers(HttpMethod.POST, "/api/announcements/**").hasAnyRole("ADMIN", "MODERATOR")
                .requestMatchers(HttpMethod.PUT, "/api/announcements/**").hasAnyRole("ADMIN", "MODERATOR")
                .requestMatchers(HttpMethod.DELETE, "/api/announcements/**").hasAnyRole("ADMIN", "MODERATOR")

                // AI module - authenticated users
                .requestMatchers("/api/ai/**").authenticated()

                // Everything else needs authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200")); // Angular default port
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}