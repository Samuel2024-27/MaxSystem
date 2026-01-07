package com.MaxSystem.MaxSystem.Repositorio;

import com.MaxSystem.MaxSystem.Entidad.Impresora;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImpresoraRepository extends JpaRepository<Impresora, Long> {
    List<Impresora> findByNombreContainingIgnoreCase(String nombre);
    List<Impresora> findByPlacaContainingIgnoreCase(String placa);
    List<Impresora> findBySerialContainingIgnoreCase(String serial);
}
