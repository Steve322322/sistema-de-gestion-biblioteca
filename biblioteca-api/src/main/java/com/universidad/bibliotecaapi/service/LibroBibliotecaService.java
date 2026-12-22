package com.universidad.bibliotecaapi.service;

import com.universidad.bibliotecaapi.model.CategoriaLibro;
import com.universidad.bibliotecaapi.model.LibroBiblioteca;
import com.universidad.bibliotecaapi.repository.CategoriaLibroRepository;
import com.universidad.bibliotecaapi.repository.LibroBibliotecaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class LibroBibliotecaService {

    private final LibroBibliotecaRepository libroBibliotecaRepository;
    private final CategoriaLibroRepository categoriaLibroRepository;

    public LibroBibliotecaService(LibroBibliotecaRepository libroBibliotecaRepository,
                                  CategoriaLibroRepository categoriaLibroRepository) {
        this.libroBibliotecaRepository = libroBibliotecaRepository;
        this.categoriaLibroRepository = categoriaLibroRepository;
    }

    public List<LibroBiblioteca> listarTodos() {
        return libroBibliotecaRepository.findAll();
    }

    public Optional<LibroBiblioteca> obtenerPorId(Long id) {
        return libroBibliotecaRepository.findById(id);
    }

    public LibroBiblioteca guardar(LibroBiblioteca libro) {
        validarDatosLibro(libro);
        CategoriaLibro categoria = obtenerCategoriaValida(libro);
        libro.setCategoriaLibro(categoria);
        return libroBibliotecaRepository.save(libro);
    }

    public LibroBiblioteca actualizarCompleto(Long id, LibroBiblioteca datosActualizados) {
        LibroBiblioteca existente = libroBibliotecaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el libro con ID: " + id));

        validarDatosLibro(datosActualizados);
        CategoriaLibro categoria = obtenerCategoriaValida(datosActualizados);

        existente.setTitulo(datosActualizados.getTitulo());
        existente.setAutor(datosActualizados.getAutor());
        existente.setPrecio(datosActualizados.getPrecio());
        existente.setStock(datosActualizados.getStock());
        existente.setImagenUrl(datosActualizados.getImagenUrl());
        existente.setCategoriaLibro(categoria);

        return libroBibliotecaRepository.save(existente);
    }

    public LibroBiblioteca actualizarParcial(Long id, Map<String, Object> campos) {
        LibroBiblioteca existente = libroBibliotecaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el libro con ID: " + id));

        if (campos.containsKey("titulo")) {
            existente.setTitulo((String) campos.get("titulo"));
        }
        if (campos.containsKey("autor")) {
            existente.setAutor((String) campos.get("autor"));
        }
        if (campos.containsKey("precio")) {
            Double nuevoPrecio = ((Number) campos.get("precio")).doubleValue();
            if (nuevoPrecio < 0) {
                throw new IllegalArgumentException("El precio del libro no puede ser negativo.");
            }
            existente.setPrecio(nuevoPrecio);
        }
        if (campos.containsKey("stock")) {
            Integer nuevoStock = ((Number) campos.get("stock")).intValue();
            if (nuevoStock < 0) {
                throw new IllegalArgumentException("El stock del libro no puede ser negativo.");
            }
            existente.setStock(nuevoStock);
        }
        if (campos.containsKey("imagenUrl")) {
            existente.setImagenUrl((String) campos.get("imagenUrl"));
        }
        if (campos.containsKey("categoriaLibroId")) {
            Long catId = ((Number) campos.get("categoriaLibroId")).longValue();
            CategoriaLibro categoria = categoriaLibroRepository.findById(catId)
                    .orElseThrow(() -> new IllegalArgumentException("La categoría con ID " + catId + " no existe."));
            existente.setCategoriaLibro(categoria);
        }

        return libroBibliotecaRepository.save(existente);
    }

    public void eliminar(Long id) {
        if (!libroBibliotecaRepository.existsById(id)) {
            throw new IllegalArgumentException("No se encontró el libro con ID: " + id);
        }
        libroBibliotecaRepository.deleteById(id);
    }

    private void validarDatosLibro(LibroBiblioteca libro) {
        if (libro.getTitulo() == null || libro.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título del libro es obligatorio.");
        }
        if (libro.getAutor() == null || libro.getAutor().trim().isEmpty()) {
            throw new IllegalArgumentException("El autor del libro es obligatorio.");
        }
        if (libro.getPrecio() == null || libro.getPrecio() < 0) {
            throw new IllegalArgumentException("El precio del libro no puede ser negativo.");
        }
        if (libro.getStock() == null || libro.getStock() < 0) {
            throw new IllegalArgumentException("El stock del libro no puede ser negativo.");
        }
    }

    private CategoriaLibro obtenerCategoriaValida(LibroBiblioteca libro) {
        if (libro.getCategoriaLibro() == null || libro.getCategoriaLibro().getId() == null) {
            throw new IllegalArgumentException("Debe indicar el ID de la categoría del libro.");
        }
        Long catId = libro.getCategoriaLibro().getId();
        return categoriaLibroRepository.findById(catId)
                .orElseThrow(() -> new IllegalArgumentException("La categoría con ID " + catId + " no existe."));
    }
}