package com.MaxSystem.MaxSystem.Repositorio;

import com.MaxSystem.MaxSystem.Entidad.TonerModelo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TonerModeloRepositorio extends JpaRepository<TonerModelo, Long> {
    Optional<TonerModelo> findByNombreIgnoreCase(String nombre);
}
