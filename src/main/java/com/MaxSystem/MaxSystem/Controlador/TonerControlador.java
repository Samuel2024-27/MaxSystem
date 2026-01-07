package com.MaxSystem.MaxSystem.Controlador;


import com.MaxSystem.MaxSystem.Entidad.TonerModelo;
import com.MaxSystem.MaxSystem.Entidad.TonerRegistro;
import com.MaxSystem.MaxSystem.Servicio.TonerServicio;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/toners")
@CrossOrigin
public class TonerControlador {

    private final TonerServicio tonerServicio;

    public TonerControlador(TonerServicio tonerServicio) {
        this.tonerServicio = tonerServicio;
    }

    @PostMapping("/modelo")
    public TonerModelo crearModelo(@RequestParam String nombre) {
        return tonerServicio.crearModelo(nombre);
    }

    @GetMapping("/modelos")
    public List<TonerModelo> listarModelos() {
        return tonerServicio.listarModelos();
    }

    @PostMapping("/registrar")
    public TonerRegistro registrar(
            @RequestParam String modelo,
            @RequestParam int cantidad
    ) {
        return tonerServicio.registrarToner(modelo, cantidad);
    }

    @GetMapping("/registros")
    public List<TonerRegistro> listarRegistros() {
        return tonerServicio.listarRegistros();
    }

    // actualizar modelo
    @PutMapping("/modelo/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')") // ajusta roles
    public ResponseEntity<TonerModelo> actualizarModelo(@PathVariable Long id, @RequestParam String nombre) {
        TonerModelo updated = tonerServicio.actualizarModelo(id, nombre);
        return ResponseEntity.ok(updated);
    }

    // eliminar modelo
    @DeleteMapping("/modelo/{id}")
    @PreAuthorize("hasRole('ADMIN')") // eliminar solo admin (opcional)
    public ResponseEntity<?> eliminarModelo(@PathVariable Long id) {
        tonerServicio.eliminarModelo(id);
        return ResponseEntity.ok().build();
    }

    // export CSV
    @GetMapping("/registros/export")
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    public ResponseEntity<byte[]> exportCsv() {
        String csv = tonerServicio.exportarRegistrosCsv();
        byte[] bytes = csv.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=toner_registros.csv");
        return ResponseEntity.ok().headers(headers).body(bytes);
}}