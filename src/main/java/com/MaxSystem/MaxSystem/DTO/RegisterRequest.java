package com.MaxSystem.MaxSystem.DTO;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank String nombre,
        @NotBlank String apellido,
        @Email @NotBlank String usuario,
        @NotBlank @Size(min=6) String password,
        @Pattern(regexp="^[0-9+()\\-\\s]{7,}$", message="Teléfono inválido")
        String telefono
) {}

