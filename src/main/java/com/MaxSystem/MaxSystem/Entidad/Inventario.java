package com.MaxSystem.MaxSystem.Entidad;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "inventario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Placa generada automáticamente tipo "001", "002", etc
    @Column(unique = true, nullable = false)
    private String placa;

    private String nombreActivo;
    private String marca;
    private String modelo;
    private String serial;

    private LocalDate fecha; // Se guarda tipo fecha

    private String mac;
    private String asignadoA;

    // nuevo campo: estado
    @Column(nullable = false)
    private String estado = "EN_STOCK"; // por defecto siempre "EN_STOCK"

    // nueva fecha: cuando se asigna a alguien
    private LocalDate fechaAsignacion;
}

