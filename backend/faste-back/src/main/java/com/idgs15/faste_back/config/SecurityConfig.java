package com.idgs15.faste_back.config;

import com.idgs15.faste_back.security.JwtFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // ✅ Activa @PreAuthorize en los controladores (antes se ignoraba)
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    // Orígenes extra separados por coma (variable de entorno CORS_ORIGINS en Render), opcional
    @Value("${cors.extra-origins:}")
    private String extraOrigins;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Sin token o token inválido -> 401 (antes respondía 403)
            .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/auth/**", "/error").permitAll()

                // ✅ USUARIOS Y ADMIN: lectura del museo y retos
                .requestMatchers(HttpMethod.GET, "/artistas/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/obras/artista/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/retos/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/retos/seleccionar/**").hasAnyRole("USER", "ADMIN")

                // ✅ USUARIOS Y ADMIN: subir evidencia y ver su historial
                .requestMatchers(HttpMethod.GET, "/retos-cumplidos").hasRole("ADMIN")
                .requestMatchers("/retos-cumplidos/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/perfil/**").hasAnyRole("USER", "ADMIN")

                // ❌ SOLO ADMIN: crear, editar y eliminar artistas, obras y retos
                .requestMatchers(HttpMethod.POST, "/artistas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/artistas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/artistas/**").hasRole("ADMIN")
                .requestMatchers("/obras/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/retos").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/retos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/retos/**").hasRole("ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ✅ Una sola configuración de CORS (antes había dos y una solo permitía localhost)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> origins = new ArrayList<>(List.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "https://faste-bofo-iota.vercel.app"
        ));
        if (extraOrigins != null && !extraOrigins.isBlank()) {
            Arrays.stream(extraOrigins.split(","))
                    .map(String::trim)
                    .filter(o -> !o.isEmpty())
                    .forEach(origins::add);
        }

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(origins);
        config.setAllowedHeaders(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
