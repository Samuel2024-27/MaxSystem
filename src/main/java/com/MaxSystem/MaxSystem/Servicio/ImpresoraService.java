package com.MaxSystem.MaxSystem.Servicio;

import com.MaxSystem.MaxSystem.Entidad.Impresora;
import com.MaxSystem.MaxSystem.Repositorio.ImpresoraRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ImpresoraService {

    private final ImpresoraRepository repository;

    public ImpresoraService(ImpresoraRepository repository) {
        this.repository = repository;
    }

    public List<Impresora> listar() {
        return repository.findAll();
    }

    public Impresora guardar(Impresora i) {
        return repository.save(i);
    }

    public Impresora buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    public List<Impresora> buscarPorNombre(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre);
    }

    public List<Impresora> buscarPorPlaca(String placa) {
        return repository.findByPlacaContainingIgnoreCase(placa);
    }

    public List<Impresora> buscarPorSerial(String serial) {
        return repository.findBySerialContainingIgnoreCase(serial);
    }
}
