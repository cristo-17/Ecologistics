package com.ecologistics.patterns.memento;

/**
 * Memento Object. Encapsula el estado interno del Originator (la caja de texto
 * de descripción) en un momento específico. Es inmutable para garantizar que el
 * historial no pueda ser alterado una vez guardado.
 */
public class MementoDescripcion {

    // Estado inmutable. 'final' asegura integridad referencial.
    private final String estadoDescripcion;

    public MementoDescripcion(String estado) {
        this.estadoDescripcion = estado;
    }

    public String getEstadoGuardado() {
        return estadoDescripcion;
    }
}
