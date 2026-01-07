package com.MaxSystem.MaxSystem.Seguridad;

import com.MaxSystem.MaxSystem.Controlador.AuthController;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final Key key;
    private final long accessMillis;
    private final long refreshMillis;

    public JwtUtil(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-minutes:40}") long accessMinutes,
            @Value("${app.jwt.refresh-days:7}") long refreshDays
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMillis = accessMinutes * 90_000; // minutos → ms
        this.refreshMillis = refreshDays * 24L * 60L * 60L * 1000L; // días → ms
    }

    public String generateAccessToken(String subject, String role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + accessMillis);
        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(exp)
                .claim("role", role)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(String subject) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + refreshMillis);
        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(exp)
                .claim("type", "refresh")
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String getSubject(String token) {
        return parse(token).getBody().getSubject();
    }

    public String getRole(String token) {
        return (String) parse(token).getBody().get("role");
    }

    public Date getExpiration(String token) {
        return parse(token).getBody().getExpiration();
    }

    // --> ahora público (antes package-private / private daba errores desde filtros)
    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }
}

