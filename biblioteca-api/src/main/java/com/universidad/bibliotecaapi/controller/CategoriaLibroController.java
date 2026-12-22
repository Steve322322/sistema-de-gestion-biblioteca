package com.universidad.bibliotecaapi.controller;

import com.universidad.bibliotecaapi.model.CategoriaLibro;
import com.universidad.bibliotecaapi.service.CategoriaLibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaLibroController {

    private final CategoriaLibroService categoriaLibroService;

    public CategoriaLibroController(CategoriaLibroService categoriaLibroService) {
        this.categoriaLibroService = categoriaLibroService;
    }

    @GetMapping
    public List<CategoriaLibro> listarTodas() {
        return categoriaLibroService.listarTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable("id") Long id) {
        return categoriaLibroService.obtenerPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Categoría no encontrada con ID: " + id)));
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CategoriaLibro categoria) {
        try {
            CategoriaLibro guardada = categoriaLibroService.guardar(categoria);
            return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable("id") Long id, @RequestBody CategoriaLibro categoria) {
        try {
            CategoriaLibro actualizada = categoriaLibroService.actualizar(id, categoria);
            return ResponseEntity.ok(actualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable("id") Long id) {
        try {
            categoriaLibroService.eliminar(id);
            return ResponseEntity.ok(Map.of("mensaje", "Categoría eliminada correctamente."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}