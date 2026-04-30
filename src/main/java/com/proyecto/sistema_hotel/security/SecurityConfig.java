package com.proyecto.sistema_hotel.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.security.authentication.AuthenticationManager;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. Habilitar CORS y deshabilitar CSRF
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();

                    config.setAllowedOrigins(List.of(
                            "http://127.0.0.1:5500",
                            "http://localhost:5500"));

                    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                    config.setAllowedHeaders(List.of("*"));
                    config.setAllowCredentials(true);

                    return config;
                }))
                .csrf(csrf -> csrf.disable())

                // 2. Política sin estado (JWT)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // RECURSOS ESTÁTICOS
                        .requestMatchers(
                                "/", "/index.html", "/rooms.html", "/login.html",
                                "/css/**", "/js/**", "/images/**", "/favicon.ico")
                        .permitAll()

                        // ENDPOINTS PÚBLICOS (Añadidos habitaciones y tipos)
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/bot/**").permitAll()
                        .requestMatchers("/api/v1/chatbot/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/habitaciones/**").permitAll() // Público para ver catálogo
                        .requestMatchers(HttpMethod.GET, "/habitaciones").permitAll()
                        .requestMatchers(HttpMethod.GET, "/tipos-habitacion/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/clientes").permitAll()
                        .requestMatchers(HttpMethod.GET, "/clientes/documento/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/reservas").authenticated()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ROLES PRIVADOS
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/recepcion/**").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers("/reportes/**").hasRole("ADMIN")

                        // Acciones de escritura (crear/editar) protegidas
                        .requestMatchers(HttpMethod.POST, "/habitaciones/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/habitaciones/**").hasAnyRole("ADMIN", "RECEPCIONISTA")

                        // TODO LO DEMÁS
                        .anyRequest().authenticated())

                // FILTRO JWT
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}