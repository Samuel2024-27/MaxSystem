package com.MaxSystem.MaxSystem.Servicio;



import com.MaxSystem.MaxSystem.Entidad.Inventario;
import com.MaxSystem.MaxSystem.Repositorio.InventarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final InventarioRepository inventarioRepository;

    public List<Inventario> listarTodos() {
        return inventarioRepository.findAll();
    }

    public Inventario guardar(Inventario inventario) {
        // Busca la última placa usada
        String ultimaPlaca = inventarioRepository.findTopByOrderByPlacaDesc()
                .map(Inventario::getPlaca) // Obtiene el valor String
                .orElse("000");            // Si no hay nada en BD, arranca en 000

        // Convierte a número y suma 1
        int next = Integer.parseInt(ultimaPlaca) + 1;

        // Formatea siempre a 3 dígitos (001, 002, 003...)
        inventario.setPlaca(String.format("%03d", next));

        return inventarioRepository.save(inventario);
    }


    public Inventario editar(Long id, Inventario inventarioActualizado) {
        return inventarioRepository.findById(id).map(inv -> {
            inv.setNombreActivo(inventarioActualizado.getNombreActivo());
            inv.setMarca(inventarioActualizado.getMarca());
            inv.setModelo(inventarioActualizado.getModelo());
            inv.setSerial(inventarioActualizado.getSerial());
            inv.setFecha(inventarioActualizado.getFecha());
            inv.setMac(inventarioActualizado.getMac());
            inv.setAsignadoA(inventarioActualizado.getAsignadoA());

            // mantener o cambiar estado si se edita
            if (inventarioActualizado.getEstado() != null) {
                inv.setEstado(inventarioActualizado.getEstado());
            }

            // permitir editar la fecha de asignación
            inv.setFechaAsignacion(inventarioActualizado.getFechaAsignacion());

            return inventarioRepository.save(inv);
        }).orElseThrow(() -> new RuntimeException("Activo no encontrado"));
    }

    public void borrar(Long id) {
        inventarioRepository.deleteById(id);
    }

    // asignar producto → estado "ACTIVO" + fechaAsignacion = hoy
    public Inventario asignar(Long id, String persona) {
        return inventarioRepository.findById(id).map(inv -> {
            inv.setAsignadoA(persona);
            inv.setEstado("ACTIVO");
            inv.setFechaAsignacion(LocalDate.now()); // fecha automática
            return inventarioRepository.save(inv);
        }).orElseThrow(() -> new RuntimeException("Activo no encontrado"));
    }

    // marcar como baja
    public Inventario marcarComoBaja(Long id) {
        return inventarioRepository.findById(id).map(inv -> {
            inv.setEstado("BAJA");
            inv.setAsignadoA(null); // lo desasignamos
            inv.setFechaAsignacion(LocalDate.now()); // sin fecha de asignación
            return inventarioRepository.save(inv);
        }).orElseThrow(() -> new RuntimeException("Activo no encontrado"));
    }

    // Métodos de búsqueda...
    public List<Inventario> buscarPorNombre(String nombre) {
        return inventarioRepository.findByNombreActivoContainingIgnoreCase(nombre);
    }

    public List<Inventario> buscarPorPlaca(String placa) {
        return inventarioRepository.findByPlaca(placa);
    }

    public List<Inventario> buscarPorAsignado(String asignadoA) {
        return inventarioRepository.findByAsignadoAContainingIgnoreCase(asignadoA);
    }

    public List<Inventario> buscarPorMac(String mac) {
        return inventarioRepository.findByMacContainingIgnoreCase(mac);
    }
}
