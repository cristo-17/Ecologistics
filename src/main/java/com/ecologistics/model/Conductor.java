package com.ecologistics.model;

/**
 * Entidad que representa el perfil operativo del personal de transporte. Se
 * separa de la entidad 'Usuario' para mantener el principio de Responsabilidad
 * Única: 'Usuario' maneja el acceso/seguridad, y 'Conductor' maneja los datos
 * de RRHH y logística.
 */
public class Conductor {

    private int id;
    private int usuarioId;      // FK: Vinculación opcional con cuenta de sistema (Login)
    private String licencia;    // Identificador legal único (Brevete)
    private String rutaFoto;    // UX: Ruta relativa para renderizado en Vistas
    private String estado;      // Gestión de disponibilidad (DISPONIBLE, EN_RUTA)

    public Conductor() {
    }

    public Conductor(int id, String licencia, String rutaFoto, String estado) {
        this.id = id;
        this.licencia = licencia;
        this.rutaFoto = rutaFoto;
        this.estado = estado;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getLicencia() {
        return licencia;
    }

    public void setLicencia(String licencia) {
        this.licencia = licencia;
    }

    public String getRutaFoto() {
        return rutaFoto;
    }

    public void setRutaFoto(String rutaFoto) {
        this.rutaFoto = rutaFoto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return licencia + " (" + estado + ")";
    }
}
