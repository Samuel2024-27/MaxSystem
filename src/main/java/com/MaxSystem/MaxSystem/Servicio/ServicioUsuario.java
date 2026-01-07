package com.MaxSystem.MaxSystem.Servicio;

import com.MaxSystem.MaxSystem.Entidad.Rol;
import com.MaxSystem.MaxSystem.Entidad.Usuario;
import com.MaxSystem.MaxSystem.Repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service @RequiredArgsConstructor
public class ServicioUsuario {

    private final UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder;



    public Usuario registrar(Usuario u, Rol rol) {
        if (usuarioRepository.existsByUsuario(u.getUsuario())) {
            throw new IllegalArgumentException("El usuario ya existe");
        }
        u.setRol(rol == null ? Rol.USUARIO : rol);
        u.setPassword(passwordEncoder.encode(u.getPassword()));
        return usuarioRepository.save(u);
    }

    public Optional<Usuario> buscarPorUsuario(String usuario) {
        return usuarioRepository.findByUsuario(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }


    public Optional<Usuario> findByUsuario(String usuario) {
        return usuarioRepository.findByUsuario(usuario);
    }
    public void actualizarPassword(String email, String nuevaPassword) {
        Usuario usuario = usuarioRepository.findByUsuario(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setPassword(passwordEncoder.encode(nuevaPassword)); // encriptada
        usuarioRepository.save(usuario);


    }}
