package com.MaxSystem.MaxSystem.DTO;

import com.MaxSystem.MaxSystem.Entidad.Mantenimiento;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter

public class MantenimientoDTO {
    private Long id;
    private String tipoEquipo;
    private String tipoMantenimiento;
    private String estacion;
    private Boolean realizado;
    private LocalDate fecha;
    private LocalTime hora;
    private String motivoIntervencion;
    private String descripcionLabor;
    private String materiales;
    private String solicitadoPor;
    private String notasObservaciones;
    private String estacionImagen;  // NUEVO

    public MantenimientoDTO(Mantenimiento m) {
        this.id = m.getId();
        this.tipoEquipo = m.getTipoEquipo();
        this.tipoMantenimiento = m.getTipoMantenimiento();
        this.estacion = m.getEstacion() != null ? m.getEstacion().getNombre() : null;
        this.realizado = m.getRealizado();
        this.fecha = m.getFecha();
        this.hora = m.getHora();
        this.motivoIntervencion = m.getMotivoIntervencion();
        this.descripcionLabor = m.getDescripcionLabor();
        this.materiales = m.getMateriales();
        this.solicitadoPor = m.getSolicitadoPor();
        this.notasObservaciones = m.getNotasObservaciones();
        this.estacionImagen = (m.getEstacion() != null) ? m.getEstacion().getImagePath() : null;
    }
}
