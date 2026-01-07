package com.MaxSystem.MaxSystem.Entidad;

import jakarta.persistence.*;

@Entity
public class TonerModelo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;

    public TonerModelo() {}

    public TonerModelo(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
