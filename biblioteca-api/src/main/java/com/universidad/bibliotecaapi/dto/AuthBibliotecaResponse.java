package com.universidad.bibliotecaapi.dto;

import java.util.Date;

public class AuthBibliotecaResponse {

    private String token;
    private String tipo;
    private String username;
    private String rol;
    private Date emitidoEn;
    private Date expiraEn;

    public AuthBibliotecaResponse() {}

    public AuthBibliotecaResponse(String token, String tipo, String username, String rol, Date emitidoEn, Date expiraEn) {
        this.token = token;
        this.tipo = tipo;
        this.username = username;
        this.rol = rol;
        this.emitidoEn = emitidoEn;
        this.expiraEn = expiraEn;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Date getEmitidoEn() { return emitidoEn; }
    public void setEmitidoEn(Date emitidoEn) { this.emitidoEn = emitidoEn; }

    public Date getExpiraEn() { return expiraEn; }
    public void setExpiraEn(Date expiraEn) { this.expiraEn = expiraEn; }
}