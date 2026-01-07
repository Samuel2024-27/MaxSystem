package com.MaxSystem.MaxSystem.Servicio;


import com.MaxSystem.MaxSystem.Entidad.Estacion;
import com.MaxSystem.MaxSystem.Entidad.Mantenimiento;
import com.MaxSystem.MaxSystem.Repositorio.EstacionRepository;
import com.MaxSystem.MaxSystem.Repositorio.MantenimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MantenimientoService {
    @Autowired

    private EstacionRepository estacionRepository;
    private final MantenimientoRepository repository;

    public MantenimientoService(MantenimientoRepository repository) {
        this.repository = repository;
    }

    public List<Mantenimiento> listar() {
        return repository.findAll();
    }


    public Mantenimiento guardar(Mantenimiento m) {
        if (m.getEstacion() != null && m.getEstacion().getId() != null) {
            Estacion estacion = estacionRepository.findById(m.getEstacion().getId())
                    .orElseThrow(() -> new RuntimeException("Estación no encontrada con ID: " + m.getEstacion().getId()));
            m.setEstacion(estacion);
        }
        return repository.save(m);
    }

    public Mantenimiento buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
