package com.MaxSystem.MaxSystem.Seguridad;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.*;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final LoginRateLimitFilter loginRateLimitFilter;
    private final JwtFilter jwtFilter;
    private final UserDetailsService customUserDetailsService;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                //.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                        "/api/auth/login",
                                        "/api/auth/refresh",
                                        "/api/auth/forgot-password",
                                        "/api/auth/reset-password"

                        ).permitAll()
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers("/api/auth/usuarios").hasRole("ADMIN")
                        .requestMatchers("/api/auth/logout").authenticated()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/mantenimientos/*/pdf").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/inventario/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/inventario/**").hasAnyRole("ADMIN", "USUARIO")
                        .requestMatchers(HttpMethod.PUT, "/api/inventario/**","/api/inventario/{id}/asignar","/{id}/baja").hasAnyRole("ADMIN", "USUARIO")
                        .requestMatchers(HttpMethod.DELETE, "/api/inventario/**","/api/mantenimientos/**").hasRole("ADMIN")

                        // --- CRUD de mantenimientos requiere estar autenticado ---
                        .requestMatchers(HttpMethod.GET, "/api/mantenimientos/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/mantenimientos/**").hasAnyRole("ADMIN","USUARIO")
                        .requestMatchers(HttpMethod.PUT, "/api/mantenimientos/**").hasAnyRole("ADMIN","USUARIO")
                        .requestMatchers(HttpMethod.DELETE, "/api/mantenimientos/**").authenticated()

                        .requestMatchers(HttpMethod.GET, "/api/estaciones/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/estaciones/**").hasAnyRole("ADMIN","USUARIO")
                        .requestMatchers(HttpMethod.PUT, "/api/estaciones/**").hasAnyRole("ADMIN","USUARIO")
                        .requestMatchers(HttpMethod.DELETE, "/api/estaciones/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/impresoras/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/impresoras/**").hasAnyRole("ADMIN","USUARIO")
                        .requestMatchers(HttpMethod.PUT, "/api/impresoras/**").hasAnyRole("ADMIN","USUARIO")
                        .requestMatchers(HttpMethod.DELETE, "/api/impresoras/**").hasRole("ADMIN")



                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/auth/registro").hasRole("ADMIN")
                        .requestMatchers("/login", "/").permitAll()
                        //.requestMatchers("/admin/**").hasRole("ADMIN")
                        //.requestMatchers("/usuario/**").hasAnyRole("USUARIO", "ADMIN")
                        .requestMatchers(
                                "/",
                                "/login",
                                "/index",
                                "/admin",
                                "/usuario",
                                "/olvido-contraseña",
                                "/restablecer",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .userDetailsService(customUserDetailsService)
                // Primero control de intentos fallidos
                .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                // Luego JWT para proteger el resto
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)



                .logout(logout -> logout.permitAll());





        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5500",
                "http://127.0.0.1:5500",
                "http://localhost:5501",
                "http://127.0.0.1:5501"
        ));
        config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization","Content-Type"));
        config.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
