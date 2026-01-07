package com.MaxSystem.MaxSystem.Entidad;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=50)
    private String nombre;

    @Column(nullable=false, length=50)
    private String apellido;


    @Column(nullable=false, unique=true, length=120)
    private String usuario;

    @Column(nullable=false, length=255)
    private String password; // BCrypt

    @Column(length=30)
    private String telefono;

    private String resetToken;
    private LocalDateTime resetTokenExpiry;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private Rol rol = Rol.USUARIO;
}
