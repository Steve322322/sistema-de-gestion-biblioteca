package com.universidad.bibliotecaapi.repository;

import com.universidad.bibliotecaapi.model.UsuarioBiblioteca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioBibliotecaRepository extends JpaRepository<UsuarioBiblioteca, Long> {
    Optional<UsuarioBiblioteca> findByUsername(String username);
    boolean existsByUsername(String username);
}