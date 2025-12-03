package com.ecologistics.model;

/**
 * Abstracción del activo logístico físico (Camión/Transporte). Mantiene el
 * estado operativo y la vinculación temporal con los conductores.
 */
public class Vehiculo {

    private int id;
    private String placa;       // Identificador legal único
    private String modelo;
    private double capacidadKg;

    // Estado del recurso: 'OPERATIVO', 'MANTENIMIENTO'. Determina disponibilidad en DAO.
    private String estado;

    private int conductorId;    // Asignación actual (Relación 1:1 temporal)
    private String rutaFoto;    // Asset visual para la interfaz gráfica

    public Vehiculo() {
    }

    public Vehiculo(int id, String placa, String modelo, double capacidadKg) {
        this.id = id;
        this.placa = placa;
        this.modelo = modelo;
        this.capacidadKg = capacidadKg;
        this.estado = "OPERATIVO";
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public double getCapacidadKg() {
        return capacidadKg;
    }

    public void setCapacidadKg(double capacidadKg) {
        this.capacidadKg = capacidadKg;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getConductorId() {
        return conductorId;
    }

    public void setConductorId(int conductorId) {
        this.conductorId = conductorId;
    }

    public String getRutaFoto() {
        return rutaFoto;
    }

    public void setRutaFoto(String rutaFoto) {
        this.rutaFoto = rutaFoto;
    }

    @Override
    public String toString() {
        return placa + " - " + modelo;
    }
}
