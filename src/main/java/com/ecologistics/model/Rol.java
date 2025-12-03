package com.ecologistics.model;

/**
 * Entidad de catálogo para el control de acceso basado en roles (RBAC). Define
 * los niveles de autorización disponibles en el sistema (ADMIN, OPERADOR,
 * etc.).
 */
public class Rol {

    private int id;
    private String nombre;

    public Rol() {
    }

    public Rol(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // UX: Sobreescritura vital para que los JComboBox muestren el nombre y no la referencia de memoria.
    @Override
    public String toString() {
        return nombre;
    }
}
