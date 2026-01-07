package com.MaxSystem.MaxSystem.Entidad;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;


@Getter @Setter
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Mantenimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "estacion_id")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Estacion estacion;

    private String tipoEquipo; // "Estación" o "Impresora"
    private Boolean realizado; // "Si" o "No"
    private String tipoMantenimiento; // "Preventivo" o "Correctivo"

    private LocalDate fecha;
    private LocalTime hora;

    private String asignadoA;
    private String motivoIntervencion;
    private String descripcionLabor;
    private String notasObservaciones;

    private String materiales; // lista de insumos
    private String solicitadoPor;
    private String responsable;



}


