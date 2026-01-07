package com.MaxSystem.MaxSystem.Seguridad;

import com.MaxSystem.MaxSystem.Controlador.AuthController;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);


    private final JwtUtil jwtUtil;
    private final UserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                username = jwtUtil.getSubject(token); // usuario
            } catch (Exception e) {
                // token inválido/expirado -> seguimos sin autenticar
            }
        }

        // Si tenemos usuario y el contexto aún no está autenticado
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails details = customUserDetailsService.loadUserByUsername(username);

            // Validaciones básicas (expiración, firma ya se validan en jwtUtil.parse())
            try {
                jwtUtil.parse(token); // lanza excepción si está mal o expirado
                // Autoridades vienen del UserDetails (ROLE_ADMIN / ROLE_USUARIO)
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception ignored) {
                // token inválido/expirado -> no autenticamos
            }
        }

        filterChain.doFilter(request, response);
    }
}
