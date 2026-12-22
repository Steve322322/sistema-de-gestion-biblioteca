package com.universidad.bibliotecaapi.repository;

import com.universidad.bibliotecaapi.model.LibroBiblioteca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LibroBibliotecaRepository extends JpaRepository<LibroBiblioteca, Long> {
    boolean existsByCategoriaLibroId(Long categoriaLibroId);
}