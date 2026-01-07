package com.MaxSystem.MaxSystem.Controlador;

import com.MaxSystem.MaxSystem.DTO.AsignacionRequest;
import com.MaxSystem.MaxSystem.Entidad.Inventario;
import com.MaxSystem.MaxSystem.Servicio.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    public List<Inventario> listar() {
        return inventarioService.listarTodos();
    }

    @PostMapping
    public Inventario agregar(@RequestBody Inventario inventario) {
        return inventarioService.guardar(inventario);
    }

    @PutMapping("/{id}")
    public Inventario editar(@PathVariable Long id, @RequestBody Inventario inventario) {
        return inventarioService.editar(id, inventario);
    }

    @DeleteMapping("/{id}")
    public void borrar(@PathVariable Long id) {
        inventarioService.borrar(id);
    }

    @PutMapping("/{id}/asignar")
    public ResponseEntity<?> asignar(
            @PathVariable Long id,
            @RequestBody AsignacionRequest request
    ) {
        String persona = request.getPersona();
        Inventario actualizado = inventarioService.asignar(id, persona);


        return ResponseEntity.ok("Inventario " + id + " asignado a " + persona);
    }


    // Filtros de búsqueda
    @GetMapping("/buscar/nombre")
    public List<Inventario> buscarPorNombre(@RequestParam String nombre) {
        return inventarioService.buscarPorNombre(nombre);
    }

    @GetMapping("/buscar/placa")
    public List<Inventario> buscarPorPlaca(@RequestParam String placa) {
        return inventarioService.buscarPorPlaca(placa);
    }

    @GetMapping("/buscar/asignado")
    public List<Inventario> buscarPorAsignado(@RequestParam String asignado) {
        return inventarioService.buscarPorAsignado(asignado);
    }

    @GetMapping("/buscar/mac")
    public List<Inventario> buscarPorMac(@RequestParam String mac) {
        return inventarioService.buscarPorMac(mac);
    }
    @PutMapping("/{id}/baja")
    public ResponseEntity<?> marcarBaja(@PathVariable Long id) {
        Inventario actualizado = inventarioService.marcarComoBaja(id);
        return ResponseEntity.ok("Inventario " + id + " marcado como BAJA");
    }

}

