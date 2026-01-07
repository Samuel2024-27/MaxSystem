package com.MaxSystem.MaxSystem.Repositorio;

import com.MaxSystem.MaxSystem.Entidad.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUsuario(String usuario);
    void deleteByToken(String token);
    // útil para limpieza periódica
    long deleteAllByExpiryDateBefore(Instant cutoff);
}
