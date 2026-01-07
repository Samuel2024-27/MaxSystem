package com.MaxSystem.MaxSystem.Repositorio;

import com.MaxSystem.MaxSystem.Entidad.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    // Filtros de búsqueda
    List<Inventario> findByNombreActivoContainingIgnoreCase(String nombre);
    List<Inventario> findByPlaca(String placa);
    List<Inventario> findByAsignadoAContainingIgnoreCase(String asignadoA);
    List<Inventario> findByMacContainingIgnoreCase(String mac);
    List<Inventario> findByAsignadoAIgnoreCase(String asignadoA);
    Optional<Inventario> findTopByOrderByPlacaDesc();

}
