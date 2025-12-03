package com.ecologistics.model;

/**
 * Representa la identidad digital de un actor en el sistema. Centraliza las
 * credenciales de autenticación y el perfil de autorización.
 */
public class Usuario {

    private int id;
    private String username;

    // [Security] Almacena el digest criptográfico (BCrypt), NUNCA la contraseña en texto plano.
    private String passwordHash;

    private String nombreCompleto;

    // [Authorization] Relación directa con el esquema de permisos.
    private Rol rol;

    // Flag para Soft-Delete: Permite desactivar accesos sin perder historial de auditoría.
    private boolean activo;

    public Usuario() {
    }

    public Usuario(int id, String username, String nombreCompleto, Rol rol) {
        this.id = id;
        this.username = username;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = true;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
