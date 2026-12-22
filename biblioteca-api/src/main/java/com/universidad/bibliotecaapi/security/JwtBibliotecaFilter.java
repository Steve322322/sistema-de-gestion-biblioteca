package com.universidad.bibliotecaapi.security;

import com.universidad.bibliotecaapi.service.JwtBibliotecaService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtBibliotecaFilter extends OncePerRequestFilter {

    private final JwtBibliotecaService jwtBibliotecaService;

    public JwtBibliotecaFilter(JwtBibliotecaService jwtBibliotecaService) {
        this.jwtBibliotecaService = jwtBibliotecaService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            if (jwtBibliotecaService.esTokenValido(token)
                    && SecurityContextHolder.getContext().getAuthentication() == null) {

                String username = jwtBibliotecaService.extraerUsername(token);
                String rol = jwtBibliotecaService.extraerRol(token);
                String autoridad = rol.startsWith("ROLE_") ? rol : "ROLE_" + rol;

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        List.of(new SimpleGrantedAuthority(autoridad))
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}