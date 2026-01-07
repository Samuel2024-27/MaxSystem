package com.MaxSystem.MaxSystem.Servicio;

import com.MaxSystem.MaxSystem.Entidad.TonerModelo;
import com.MaxSystem.MaxSystem.Entidad.TonerRegistro;
import com.MaxSystem.MaxSystem.Repositorio.TonerModeloRepositorio;
import com.MaxSystem.MaxSystem.Repositorio.TonerRegistroRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.List;

@Service
public class TonerServicio {

    private final TonerModeloRepositorio modeloRepo;
    private final TonerRegistroRepositorio registroRepo;

    public TonerServicio(TonerModeloRepositorio modeloRepo, TonerRegistroRepositorio registroRepo) {
        this.modeloRepo = modeloRepo;
        this.registroRepo = registroRepo;
    }

    public TonerModelo crearModelo(String nombre) {
        return modeloRepo.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> modeloRepo.save(new TonerModelo(nombre)));
    }

    public List<TonerModelo> listarModelos() {
        return modeloRepo.findAll();
    }

    public TonerRegistro registrarToner(String modeloNombre, int cantidad) {
        TonerModelo modelo = crearModelo(modeloNombre);

        TonerRegistro registro = new TonerRegistro(
                modelo,
                cantidad,
                LocalDate.now()
        );

        return registroRepo.save(registro);
    }

    public List<TonerRegistro> listarRegistros() {
        return registroRepo.findAll();
    }

    public TonerModelo actualizarModelo(Long id, String nuevoNombre) {
        return modeloRepo.findById(id).map(m -> {
            m.setNombre(nuevoNombre);
            return modeloRepo.save(m);
        }).orElseThrow(() -> new RuntimeException("Modelo no encontrado"));
    }

    @Transactional
    public void eliminarModelo(Long id) {
        // opcional: eliminar registros asociados primero si quieres integridad
        modeloRepo.deleteById(id);
    }

    // Exportar registros a CSV (devuelve String con CSV)
    public String exportarRegistrosCsv() {
        List<TonerRegistro> todos = registroRepo.findAll();
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        // Cabecera
        pw.println("ID,MODELO,CANTIDAD,FECHA");
        for (TonerRegistro r : todos) {
            String modelo = r.getModelo() != null ? r.getModelo().getNombre().replaceAll(",", " ") : "";
            pw.println(String.format("%d,%s,%d,%s",
                    r.getId(),
                    modelo,
                    r.getCantidad(),
                    r.getFecha() == null ? "" : r.getFecha().toString()
            ));
        }
        pw.flush();
        return sw.toString();
    }
}