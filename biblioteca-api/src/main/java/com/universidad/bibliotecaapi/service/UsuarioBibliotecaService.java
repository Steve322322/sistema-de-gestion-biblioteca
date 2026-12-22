package com.universidad.bibliotecaapi.service;

import com.universidad.bibliotecaapi.dto.AuthBibliotecaResponse;
import com.universidad.bibliotecaapi.model.UsuarioBiblioteca;
import com.universidad.bibliotecaapi.repository.UsuarioBibliotecaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioBibliotecaService {

    private final UsuarioBibliotecaRepository usuarioBibliotecaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtBibliotecaService jwtBibliotecaService;

    public UsuarioBibliotecaService(UsuarioBibliotecaRepository usuarioBibliotecaRepository,
                                    PasswordEncoder passwordEncoder,
                                    JwtBibliotecaService jwtBibliotecaService) {
        this.usuarioBibliotecaRepository = usuarioBibliotecaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtBibliotecaService = jwtBibliotecaService;
    }

    public AuthBibliotecaResponse autenticar(String username, String passwordPlano) {
        UsuarioBiblioteca usuario = usuarioBibliotecaRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario o contraseña incorrectos."));

        if (!passwordEncoder.matches(passwordPlano, usuario.getPassword())) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
        }

        return jwtBibliotecaService.generarRespuestaToken(usuario.getUsername(), usuario.getRol());
    }

    public UsuarioBiblioteca registrarUsuario(UsuarioBiblioteca nuevo) {
        if (nuevo.getUsername() == null || nuevo.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (nuevo.getPassword() == null || nuevo.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }
        if (usuarioBibliotecaRepository.existsByUsername(nuevo.getUsername())) {
            throw new IllegalArgumentException("El usuario '" + nuevo.getUsername() + "' ya existe.");
        }

        String rolNormalizado = (nuevo.getRol() == null || nuevo.getRol().trim().isEmpty())
                ? "ASISTENTE"
                : nuevo.getRol().trim().toUpperCase();

        nuevo.setPassword(passwordEncoder.encode(nuevo.getPassword()));
        nuevo.setRol(rolNormalizado);
        return usuarioBibliotecaRepository.save(nuevo);
    }

    public List<UsuarioBiblioteca> listarUsuarios() {
        return usuarioBibliotecaRepository.findAll();
    }
}