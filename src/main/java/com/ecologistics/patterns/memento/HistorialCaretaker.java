package com.ecologistics.patterns.memento;

import java.util.Stack;

/**
 * Caretaker del Patrón Memento. Responsable de la custodia y ciclo de vida de
 * los estados guardados. Utiliza una estructura de datos LIFO (Stack) para
 * implementar la lógica secuencial de "Deshacer". No opera ni inspecciona el
 * contenido de los mementos, solo los almacena.
 */
public class HistorialCaretaker {

    // Pila de snapshots. 'Stack' es ideal para retroceder cronológicamente.
    private Stack<MementoDescripcion> historial = new Stack<>();

    /**
     * Captura y apila un nuevo estado.
     *
     * @param texto El estado actual (descripción) que se desea preservar.
     */
    public void guardar(String texto) {
        // Se crea una instantánea inmutable y se coloca en la cima de la pila.
        historial.push(new MementoDescripcion(texto));
    }

    /**
     * Recuperación de estado (Rollback). Extrae el último snapshot guardado
     * para restaurar el sistema a ese punto.
     *
     * @return El texto guardado previamente, o cadena vacía si no hay
     * historial.
     */
    public String deshacer() {
        if (!historial.isEmpty()) {
            return historial.pop().getEstadoGuardado();
        }
        return ""; // Fallback seguro para evitar NullPointerException en la UI.
    }

    // Verificación de disponibilidad para habilitar/deshabilitar el botón "Deshacer" en la UI.
    public boolean puedeDeshacer() {
        return !historial.isEmpty();
    }
}
