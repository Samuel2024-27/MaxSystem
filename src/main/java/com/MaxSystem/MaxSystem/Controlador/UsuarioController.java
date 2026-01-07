package com.MaxSystem.MaxSystem.Controlador;

import com.MaxSystem.MaxSystem.Entidad.Usuario;
import com.MaxSystem.MaxSystem.Entidad.Rol;
import com.MaxSystem.MaxSystem.Repositorio.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/registrar")
    public ResponseEntity<?> registrarUsuario(@RequestBody Usuario request) {
        if (usuarioRepository.existsByUsuario(request.getUsuario())) {
            return ResponseEntity.badRequest().body("❌ El usuario ya existe.");
        }

        request.setPassword(passwordEncoder.encode(request.getPassword()));
        request.setRol(Rol.USUARIO);

        usuarioRepository.save(request);
        return ResponseEntity.ok("✅ Usuario creado con éxito");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }
}

