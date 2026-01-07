package com.MaxSystem.MaxSystem.DTO;

import java.time.LocalDateTime;
import java.util.List;

public record EstacionDTO(
        Long id,
        String nombre,
        String area,
        String usuario,
        String subLabor,
        String variable,
        String programa,
        String tipo,
        String prioridad,
        String estado,
        String ubicacion,
        String imagePath,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}



