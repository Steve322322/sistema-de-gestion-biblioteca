package com.universidad.bibliotecaapi.repository;

import com.universidad.bibliotecaapi.model.CategoriaLibro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaLibroRepository extends JpaRepository<CategoriaLibro, Long> {
}