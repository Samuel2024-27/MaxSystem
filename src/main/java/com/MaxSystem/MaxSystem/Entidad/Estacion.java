package com.MaxSystem.MaxSystem.Entidad;

import jakarta.persistence.*;
        import lombok.*;
        import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "estaciones")
public class Estacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=100)
    private String nombre;

    @Column(length=100)
    private String area;

    @Column(length=120)
    private String usuario; // el mismo string que se guarda en "asignadoA" del inventario

    @Column(name="sub_labor", length=100)
    private String subLabor;

    @Column(length=100)
    private String variable;

    @Column(length=100)
    private String programa;

    @Column(length=50)
    private String tipo;

    @Column(length=50)
    private String prioridad;

    @Column(length=50)
    private String estado ="HABILITADA";

    @Column(length=200)
    private String ubicacion;

    @Column(name="image_path", length=400)
    private String imagePath; // ruta en disco o url

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
