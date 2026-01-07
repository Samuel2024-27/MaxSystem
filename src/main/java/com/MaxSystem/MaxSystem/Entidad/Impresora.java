package com.MaxSystem.MaxSystem.Entidad;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "impresoras")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Impresora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre", length = 120, nullable = false)
    private String nombre;           // Nombre de impresora (ej: "BAJAS")

    @Column(length = 120)
    private String usuario;          // Usuario asignado

    @Column(length = 80)
    private String marca;

    @Column(length = 60, unique = true)
    private String placa;            // placa o código (puede ser único)

    @Column(length = 80)
    private String modelo;

    @Column(length = 120)
    private String serial;

    @Column(name="ref_toner", length = 80)
    private String refToner;

    @Column(name="direccion_ip", length = 80)
    private String direccionIp;

    @Column(length = 40)
    private String estado = "ACTIVA"; // ACTIVA / BAJA / EN_STOCK etc.

    private LocalDate fecha; // fecha (si la usas)

    @Column(length = 255)
    private String imagen; // ruta o nombre de archivo de la imagen


}
