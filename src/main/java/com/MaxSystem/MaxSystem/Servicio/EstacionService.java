package com.MaxSystem.MaxSystem.Servicio;

import com.MaxSystem.MaxSystem.Entidad.Estacion;
import com.MaxSystem.MaxSystem.Repositorio.EstacionRepository;
import com.MaxSystem.MaxSystem.Repositorio.InventarioRepository; // asumido
import com.MaxSystem.MaxSystem.Entidad.Inventario; // asumido
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;

@Service
public class EstacionService {

    private final EstacionRepository estacionRepository;
    private final InventarioRepository inventarioRepository; // para hoja de vida -> dispositivos asignados

    private final Path uploadDir = Paths.get("uploads/estaciones");

    public EstacionService(EstacionRepository estacionRepository,
                           InventarioRepository inventarioRepository) {
        this.estacionRepository = estacionRepository;
        this.inventarioRepository = inventarioRepository;
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear carpeta de uploads", e);
        }
    }

    public List<Estacion> listar(String nombre, String usuario, String area, String ubicacion) {
        if ((nombre==null||nombre.isBlank()) && (usuario==null||usuario.isBlank())
                && (area==null||area.isBlank()) && (ubicacion==null||ubicacion.isBlank())) {
            return estacionRepository.findAll();
        }
        return estacionRepository.buscarFiltros(
                (nombre==null||nombre.isBlank())?null:nombre,
                (usuario==null||usuario.isBlank())?null:usuario,
                (area==null||area.isBlank())?null:area,
                (ubicacion==null||ubicacion.isBlank())?null:ubicacion
        );
    }

    public Estacion crear(Estacion e) {
        return estacionRepository.save(e);
    }

    public Optional<Estacion> obtener(Long id) {
        return estacionRepository.findById(id);
    }

    public Estacion actualizar(Long id, Estacion cambios) {
        return estacionRepository.findById(id).map(ex -> {
            ex.setNombre(cambios.getNombre());
            ex.setArea(cambios.getArea());
            ex.setUsuario(cambios.getUsuario());
            ex.setSubLabor(cambios.getSubLabor());
            ex.setVariable(cambios.getVariable());
            ex.setPrograma(cambios.getPrograma());
            ex.setTipo(cambios.getTipo());
            ex.setPrioridad(cambios.getPrioridad());
            ex.setEstado(cambios.getEstado());
            ex.setUbicacion(cambios.getUbicacion());
            // no tocar imagePath a menos que se suba nueva imagen
            return estacionRepository.save(ex);
        }).orElseThrow(() -> new RuntimeException("Estación no encontrada"));
    }

    public void eliminar(Long id) {
        estacionRepository.deleteById(id);
    }

    public String guardarImagen(Long id, MultipartFile file) throws IOException {
        var opt = estacionRepository.findById(id);
        if (opt.isEmpty()) throw new RuntimeException("Estación no encontrada");
        Estacion e = opt.get();

        // extensión segura
        String ext = "";
        var original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.')); // ✅ corregido
        }
// después de copiar el archivo al disco (dest)
        String filename = "estacion-" + id + "-" + System.currentTimeMillis() + ext;
        Path dest = uploadDir.resolve(filename);
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

// guardamos la ruta relativa y normalizamos separadores
        String rutaRelativa = "uploads/estaciones/" + filename;
        e.setImagePath(rutaRelativa.replace("\\", "/"));
        estacionRepository.save(e);
        return e.getImagePath();

    }

    public List<Inventario> dispositivosAsignadosA(String usuario) {
        if (usuario == null) return List.of();
        return inventarioRepository.findByAsignadoAIgnoreCase(usuario);
    }
}
