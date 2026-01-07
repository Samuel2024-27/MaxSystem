package com.MaxSystem.MaxSystem.Controlador;

import com.MaxSystem.MaxSystem.Repositorio.UsuarioRepository;
import com.MaxSystem.MaxSystem.Repositorio.RefreshTokenRepository;
import com.MaxSystem.MaxSystem.Entidad.Usuario;
import com.MaxSystem.MaxSystem.Entidad.RefreshToken;
import com.MaxSystem.MaxSystem.Seguridad.JwtUtil;
import com.MaxSystem.MaxSystem.Servicio.EmailService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")

public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final EmailService emailService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    public AuthController(EmailService emailService, AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UsuarioRepository usuarioRepository,
                          RefreshTokenRepository refreshTokenRepository, PasswordEncoder passwordEncoder) {
        this.emailService = emailService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsuario(), loginRequest.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Usuario usuario = usuarioRepository.findByUsuario(loginRequest.getUsuario())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String accessToken = jwtUtil.generateAccessToken(usuario.getUsuario(), usuario.getRol().name());
        String refreshToken = jwtUtil.generateRefreshToken(usuario.getUsuario());
        Date expiresAt = jwtUtil.getExpiration(accessToken);

        // Guardar refresh token en BD
        RefreshToken rt = new RefreshToken();
        rt.setToken(refreshToken);
        rt.setUsuario(usuario.getUsuario());
        rt.setExpiryDate(jwtUtil.getExpiration(refreshToken).toInstant());
        refreshTokenRepository.save(rt);

        //  Logs bonitos
        log.info("🔑 Usuario [{}] inició sesión correctamente", usuario.getUsuario());
        log.info("⏰ AccessToken expira en: {}", expiresAt);


        log.debug("🔑 AccessToken: {}", accessToken);
        log.debug("🔁 RefreshToken: {}", refreshToken);

        Map<String, Object> resp = new HashMap<>();
        resp.put("accessToken", accessToken);
        resp.put("refreshToken", refreshToken);
        resp.put("type", "Bearer");
        resp.put("expiresAt", expiresAt);
        resp.put("role", usuario.getRol().name());
        resp.put("username", usuario.getUsuario());

        return ResponseEntity.ok(resp);
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).build();
        Usuario u = usuarioRepository.findByUsuario(auth.getName()).orElseThrow();
        Map<String,Object> m = new HashMap<>();
        m.put("username", u.getUsuario());
        m.put("role", u.getRol().name());
        m.put("nombre", u.getNombre());
        m.put("apellido", u.getApellido());
        return ResponseEntity.ok(m);
    }

    public static record RefreshRequest(String refreshToken) {}
    public static record RefreshResponse(String accessToken) {}
    public static record LogoutRequest(String refreshToken) {}

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest req) {
        var tokenOpt = refreshTokenRepository.findByToken(req.refreshToken());
        if (tokenOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Refresh token inválido o eliminado");
        }

        RefreshToken token = tokenOpt.get();
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            return ResponseEntity.status(401).body("Refresh token expirado");
        }

        String username = jwtUtil.getSubject(req.refreshToken());
        Usuario u = usuarioRepository.findByUsuario(username).orElseThrow();
        String newAccess = jwtUtil.generateAccessToken(u.getUsuario(), u.getRol().name());

        Map<String,Object> r = new HashMap<>();
        r.put("accessToken", newAccess);
        r.put("expiresAt", jwtUtil.getExpiration(newAccess));
        return ResponseEntity.ok(r);
    }

    @Transactional
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody(required = false) LogoutRequest req,
                                    Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("⚠️ Usuario no autenticado");
        }

        String username = auth.getName();

        // Caso 1: Cliente manda un refreshToken específico
        if (req != null && req.refreshToken() != null && !req.refreshToken().isBlank()) {
            return refreshTokenRepository.findByToken(req.refreshToken())
                    .map(tokenEntity -> {
                        if (!tokenEntity.getUsuario().equals(username)) {
                            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                    .body("❌ Ese token no pertenece al usuario autenticado");
                        }
                        refreshTokenRepository.delete(tokenEntity);
                        log.info("🔒 Refresh token eliminado (logout token): {}", maskToken(req.refreshToken()));
                        SecurityContextHolder.clearContext();
                        return ResponseEntity.ok("Sesión cerrada (token eliminado)");
                    })
                    .orElse(ResponseEntity.badRequest().body("⚠️ Refresh token no encontrado"));
        }

        // Caso 2: No manda token, eliminar todos los del usuario
        refreshTokenRepository.deleteByUsuario(username);
        log.info("🔒 Todos los refresh tokens eliminados para usuario: {}", username);
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Sesión cerrada (todos los tokens del usuario eliminados)");
    }


    private String maskToken(String token) {
        if (token == null) return null;
        if (token.length() <= 10) return token;
        return token.substring(0,6) + "..." + token.substring(token.length()-6);
    }
    @GetMapping("/usuarios")
    public ResponseEntity<?> listarUsuarios() {
        var lista = usuarioRepository.findAll().stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("usuario", u.getUsuario());
            m.put("nombre", u.getNombre());
            m.put("apellido", u.getApellido());
            m.put("rol", u.getRol() != null ? u.getRol().name() : null);
            return m;
        }).toList();

        return ResponseEntity.ok(lista);
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email"); Usuario usuario = usuarioRepository.findByUsuario(email) .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        // generar token único
        String token = UUID.randomUUID().toString();
        usuario.setResetToken(token);
        usuario.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30)); // expira en 30 min
        usuarioRepository.save(usuario);

        // enviar email con link
        String link = "http://127.0.0.1:5500/templates/restablecer.html?token=" + token;
        emailService.sendMail(
                usuario.getUsuario(), // aquí asumo que "usuario" es el correo
                "Recuperación de contraseña",
                "Haz clic en el siguiente enlace para restablecer tu contraseña (válido por 30 minutos): " + link
        );

        return ResponseEntity.ok("📧 Se envió un enlace de recuperación al correo.");
    }


    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String newPassword = body.get("newPassword");

        Usuario usuario = usuarioRepository.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        // verificar expiración
        if (usuario.getResetTokenExpiry() == null || usuario.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("⚠️ Token expirado");
        }

        // encriptar la nueva contraseña con BCrypt
        usuario.setPassword(passwordEncoder.encode(newPassword));
        usuario.setResetToken(null); // invalidar token
        usuario.setResetTokenExpiry(null);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok("🔑 Contraseña restablecida correctamente.");
    }

}

