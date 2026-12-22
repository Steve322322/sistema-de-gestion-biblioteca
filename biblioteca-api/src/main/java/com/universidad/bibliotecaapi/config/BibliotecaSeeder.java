package com.universidad.bibliotecaapi.config;

import com.universidad.bibliotecaapi.model.UsuarioBiblioteca;
import com.universidad.bibliotecaapi.repository.UsuarioBibliotecaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BibliotecaSeeder implements CommandLineRunner {

    private final UsuarioBibliotecaRepository usuarioBibliotecaRepository;
    private final PasswordEncoder passwordEncoder;

    public BibliotecaSeeder(UsuarioBibliotecaRepository usuarioBibliotecaRepository,
                            PasswordEncoder passwordEncoder) {
        this.usuarioBibliotecaRepository = usuarioBibliotecaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioBibliotecaRepository.count() == 0) {
            UsuarioBiblioteca admin = new UsuarioBiblioteca(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "ADMIN"
            );
            UsuarioBiblioteca asistente = new UsuarioBiblioteca(
                    "asistente",
                    passwordEncoder.encode("asistente123"),
                    "ASISTENTE"
            );

            usuarioBibliotecaRepository.save(admin);
            usuarioBibliotecaRepository.save(asistente);
            System.out.println(">>> Usuarios iniciales creados: admin / admin123 (ADMIN) y asistente / asistente123 (ASISTENTE)");
        }
    }
}