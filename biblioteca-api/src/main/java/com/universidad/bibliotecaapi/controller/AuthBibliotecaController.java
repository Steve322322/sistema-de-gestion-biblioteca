package com.universidad.bibliotecaapi.controller;

import com.universidad.bibliotecaapi.dto.AuthBibliotecaResponse;
import com.universidad.bibliotecaapi.service.UsuarioBibliotecaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthBibliotecaController {

    private final UsuarioBibliotecaService usuarioBibliotecaService;

    public AuthBibliotecaController(UsuarioBibliotecaService usuarioBibliotecaService) {
        this.usuarioBibliotecaService = usuarioBibliotecaService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        try {
            String username = credenciales.get("username");
            String password = credenciales.get("password");
            AuthBibliotecaResponse response = usuarioBibliotecaService.autenticar(username, password);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}