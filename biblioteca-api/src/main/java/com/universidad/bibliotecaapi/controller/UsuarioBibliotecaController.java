package com.universidad.bibliotecaapi.controller;

import com.universidad.bibliotecaapi.model.UsuarioBiblioteca;
import com.universidad.bibliotecaapi.service.UsuarioBibliotecaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioBibliotecaController {

    private final UsuarioBibliotecaService usuarioBibliotecaService;

    public UsuarioBibliotecaController(UsuarioBibliotecaService usuarioBibliotecaService) {
        this.usuarioBibliotecaService = usuarioBibliotecaService;
    }

    @GetMapping
    public List<UsuarioBiblioteca> listarUsuarios() {
        return usuarioBibliotecaService.listarUsuarios();
    }

    @PostMapping
    public ResponseEntity<?> crearUsuario(@RequestBody UsuarioBiblioteca usuario) {
        try {
            UsuarioBiblioteca creado = usuarioBibliotecaService.registrarUsuario(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}