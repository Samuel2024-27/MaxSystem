package com.MaxSystem.MaxSystem.Controlador;

import com.MaxSystem.MaxSystem.Entidad.Estacion;
import com.MaxSystem.MaxSystem.Repositorio.InventarioRepository;
import com.MaxSystem.MaxSystem.Entidad.Inventario;
import com.MaxSystem.MaxSystem.Servicio.EstacionService;
import com.MaxSystem.MaxSystem.DTO.EstacionDTO;
import com.MaxSystem.MaxSystem.DTO.HojaVidaDTO;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/estaciones")
public class EstacionController {

    private final EstacionService estacionService;
    private final InventarioRepository inventarioRepository;

    public EstacionController(EstacionService estacionService, InventarioRepository inventarioRepository) {
        this.estacionService = estacionService;
        this.inventarioRepository = inventarioRepository;
    }

    // 🔹 Listar estaciones con filtros opcionales
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String usuario,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String ubicacion
    ) {
        var list = estacionService.listar(nombre, usuario, area, ubicacion);
        var dto = list.stream().map(e -> new EstacionDTO(
                e.getId(), e.getNombre(), e.getArea(), e.getUsuario(),
                e.getSubLabor(), e.getVariable(), e.getPrograma(),
                e.getTipo(), e.getPrioridad(), e.getEstado(), e.getUbicacion(),
                e.getImagePath(), e.getCreatedAt(), e.getUpdatedAt()
        )).collect(Collectors.toList());
        return ResponseEntity.ok(dto);
    }

    // 🔹 Obtener estación por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {
        return estacionService.obtener(id)
                .map(e -> ResponseEntity.ok(new EstacionDTO(
                        e.getId(), e.getNombre(), e.getArea(), e.getUsuario(),
                        e.getSubLabor(), e.getVariable(), e.getPrograma(),
                        e.getTipo(), e.getPrioridad(), e.getEstado(), e.getUbicacion(),
                        e.getImagePath(), e.getCreatedAt(), e.getUpdatedAt()
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔹 Crear estación (JSON simple)
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Estacion payload) {
        var saved = estacionService.crear(payload);
        return ResponseEntity.ok(saved.getId());
    }

    // 🔹 Crear estación con imagen (multipart/form-data)
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> crearConImagen(
            @RequestPart("estacion") Estacion estacion,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen
    ) {
        var saved = estacionService.crear(estacion);
        if (imagen != null && !imagen.isEmpty()) {
            try {
                estacionService.guardarImagen(saved.getId(), imagen);
            } catch (IOException e) {
                return ResponseEntity.status(500).body("Error guardando imagen: " + e.getMessage());
            }
        }
        return ResponseEntity.ok(saved.getId());
    }

    // 🔹 Actualizar estación (JSON simple)
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Estacion payload) {
        var upd = estacionService.actualizar(id, payload);
        return ResponseEntity.ok(upd.getId());
    }

    // 🔹 Actualizar estación con imagen (multipart/form-data)
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> actualizarConImagen(
            @PathVariable Long id,
            @RequestPart("estacion") Estacion estacion,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen
    ) {
        var upd = estacionService.actualizar(id, estacion);
        if (imagen != null && !imagen.isEmpty()) {
            try {
                estacionService.guardarImagen(upd.getId(), imagen);
            } catch (IOException e) {
                return ResponseEntity.status(500).body("Error guardando imagen: " + e.getMessage());
            }
        }
        return ResponseEntity.ok(upd.getId());
    }

    // 🔹 Eliminar estación
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> borrar(@PathVariable Long id) {
        estacionService.eliminar(id);
        return ResponseEntity.ok("Eliminada");
    }

    // 🔹 Subir o cambiar imagen
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    @PostMapping("/{id}/imagen")
    public ResponseEntity<?> subirImagen(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            String path = estacionService.guardarImagen(id, file);
            return ResponseEntity.ok(path);
        } catch (IOException ex) {
            return ResponseEntity.status(500).body("Error guardando imagen");
        }
    }

    // 🔹 Hoja de vida: estación + dispositivos asignados
    @GetMapping("/{id}/hoja-vida")
    public ResponseEntity<?> hojaVida(@PathVariable Long id) {
        var opt = estacionService.obtener(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        var e = opt.get();
        List<Inventario> dispositivos = estacionService.dispositivosAsignadosA(e.getUsuario());

        var dtoEst = new EstacionDTO(
                e.getId(), e.getNombre(), e.getArea(), e.getUsuario(),
                e.getSubLabor(), e.getVariable(), e.getPrograma(),
                e.getTipo(), e.getPrioridad(), e.getEstado(), e.getUbicacion(),
                e.getImagePath(), e.getCreatedAt(), e.getUpdatedAt()
        );

        var hoja = new HojaVidaDTO(dtoEst, dispositivos);

        return ResponseEntity.ok(hoja);
    }

}
