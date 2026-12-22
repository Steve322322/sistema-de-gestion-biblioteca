package com.universidad.bibliotecaapi.service;

import com.universidad.bibliotecaapi.model.CategoriaLibro;
import com.universidad.bibliotecaapi.repository.CategoriaLibroRepository;
import com.universidad.bibliotecaapi.repository.LibroBibliotecaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaLibroService {

    private final CategoriaLibroRepository categoriaLibroRepository;
    private final LibroBibliotecaRepository libroBibliotecaRepository;

    public CategoriaLibroService(CategoriaLibroRepository categoriaLibroRepository,
                                 LibroBibliotecaRepository libroBibliotecaRepository) {
        this.categoriaLibroRepository = categoriaLibroRepository;
        this.libroBibliotecaRepository = libroBibliotecaRepository;
    }

    public List<CategoriaLibro> listarTodas() {
        return categoriaLibroRepository.findAll();
    }

    public Optional<CategoriaLibro> obtenerPorId(Long id) {
        return categoriaLibroRepository.findById(id);
    }

    public CategoriaLibro guardar(CategoriaLibro categoria) {
        if (categoria.getNombre() == null || categoria.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        return categoriaLibroRepository.save(categoria);
    }

    public CategoriaLibro actualizar(Long id, CategoriaLibro datosActualizados) {
        CategoriaLibro existente = categoriaLibroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la categoría con ID: " + id));

        if (datosActualizados.getNombre() == null || datosActualizados.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }

        existente.setNombre(datosActualizados.getNombre());
        existente.setDescripcion(datosActualizados.getDescripcion());
        return categoriaLibroRepository.save(existente);
    }

    public void eliminar(Long id) {
        if (!categoriaLibroRepository.existsById(id)) {
            throw new IllegalArgumentException("No se encontró la categoría con ID: " + id);
        }
        if (libroBibliotecaRepository.existsByCategoriaLibroId(id)) {
            throw new IllegalArgumentException("No se puede eliminar la categoría porque tiene libros registrados.");
        }
        categoriaLibroRepository.deleteById(id);
    }
}