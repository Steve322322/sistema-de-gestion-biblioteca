package com.universidad.bibliotecaapi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstadoBibliotecaController {

    @GetMapping("/api/biblioteca/estado")
    public String verificarEstado() {
        return "¡API de Gestión de Biblioteca conectada y funcionando!";
    }
}