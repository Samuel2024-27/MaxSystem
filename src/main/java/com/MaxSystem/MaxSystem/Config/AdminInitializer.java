package com.MaxSystem.MaxSystem.Config;

import com.MaxSystem.MaxSystem.Entidad.Usuario;
import com.MaxSystem.MaxSystem.Entidad.Rol;
import com.MaxSystem.MaxSystem.Repositorio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.PostConstruct;

@Configuration
public class AdminInitializer {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public AdminInitializer(UsuarioRepository usuarioRepository,
                            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void initAdmin() {
        if (!usuarioRepository.existsByUsuario(adminEmail)) {
            Usuario admin = new Usuario();
            admin.setUsuario(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRol(Rol.ADMIN);
            admin.setNombre("Administrador");
            admin.setApellido("Principal");
            admin.setTelefono("000000000");// ✅ asignamos directamente el enum

            usuarioRepository.save(admin);
            System.out.println("✅ Usuario ADMIN creado: " + adminEmail);
        } else {
            System.out.println("ℹ️ El usuario ADMIN ya existe: " + adminEmail);
        }
    }
}
