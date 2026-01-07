package com.MaxSystem.MaxSystem.Seguridad;

import com.MaxSystem.MaxSystem.Repositorio.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class RefreshTokenCleanup {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenCleanup.class);

    private final RefreshTokenRepository refreshTokenRepository;

    // Se ejecuta cada hora (en el minuto 0)
    @Transactional
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupExpiredTokens() {
        long     deleted = refreshTokenRepository
                .deleteAllByExpiryDateBefore(Instant.now()); // devuelve cantidad borrada
        if (deleted > 0) {
            logger.info("🧹 Limpieza: {} refresh tokens expirados eliminados", deleted);
        }
    }
}
