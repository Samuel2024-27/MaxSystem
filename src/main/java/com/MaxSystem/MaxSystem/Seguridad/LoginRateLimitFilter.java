package com.MaxSystem.MaxSystem.Seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(LoginRateLimitFilter.class);

    private static final int MAX_ATTEMPTS = 5; // Intentos permitidos
    private static final long WINDOW_MS = 60_000; // 1 minuto

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        if (request.getRequestURI().equals("/api/auth/login")) {
            String ip = request.getRemoteAddr();
            Attempt attempt = attempts.getOrDefault(ip, new Attempt(0, Instant.now().toEpochMilli()));

            long now = Instant.now().toEpochMilli();
            if (now - attempt.timestamp > WINDOW_MS) {
                log.info("🔄 Reiniciando contador de intentos para IP {}", ip);
                attempt = new Attempt(0, now); // Reinicia contador después de 1 min
            }

            if (attempt.count >= MAX_ATTEMPTS) {
                log.warn("⚠️ IP {} bloqueada por demasiados intentos de login ({} en {} ms)",
                        ip, attempt.count, WINDOW_MS);

                response.setStatus(429); // Too Many Requests
                response.getWriter().write("⚠️ Demasiados intentos, espera un minuto.");
                return;
            }

            attempt.count++;
            attempt.timestamp = now;
            attempts.put(ip, attempt);

            log.info("🔑 Intento de login {} para IP {}", attempt.count, ip);
        }

        filterChain.doFilter(request, response);
    }

    private static class Attempt {
        int count;
        long timestamp;

        Attempt(int c, long t) {
            this.count = c;
            this.timestamp = t;
        }
    }
}
