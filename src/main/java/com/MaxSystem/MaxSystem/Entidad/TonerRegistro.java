package com.MaxSystem.MaxSystem.Entidad;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class TonerRegistro {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private TonerModelo modelo;

    private int cantidad;
    private LocalDate fecha;

    public TonerRegistro() {}

    public TonerRegistro(TonerModelo modelo, int cantidad, LocalDate fecha) {
        this.modelo = modelo;
        this.cantidad = cantidad;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public TonerModelo getModelo() { return modelo; }
    public void setModelo(TonerModelo modelo) { this.modelo = modelo; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
}
