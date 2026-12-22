package com.universidad.bibliotecaapi.controller;

import com.universidad.bibliotecaapi.model.LibroBiblioteca;
import com.universidad.bibliotecaapi.service.LibroBibliotecaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/libros")
public class LibroBibliotecaController {

    private final LibroBibliotecaService libroBibliotecaService;

    public LibroBibliotecaController(LibroBibliotecaService libroBibliotecaService) {
        this.libroBibliotecaService = libroBibliotecaService;
    }

    @GetMapping
    public List<LibroBiblioteca> listarTodos() {
        return libroBibliotecaService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable("id") Long id) {
        return libroBibliotecaService.obtenerPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Libro no encontrado con ID: " + id)));
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody LibroBiblioteca libro) {
        try {
            LibroBiblioteca guardado = libroBibliotecaService.guardar(libro);
            return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCompleto(@PathVariable("id") Long id, @RequestBody LibroBiblioteca libro) {
        try {
            LibroBiblioteca actualizado = libroBibliotecaService.actualizarCompleto(id, libro);
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarParcial(@PathVariable("id") Long id, @RequestBody Map<String, Object> campos) {
        try {
            LibroBiblioteca actualizado = libroBibliotecaService.actualizarParcial(id, campos);
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable("id") Long id) {
        try {
            libroBibliotecaService.eliminar(id);
            return ResponseEntity.ok(Map.of("mensaje", "Libro eliminado correctamente."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}