package com.ecologistics.patterns.decorator;

/**
 * Concrete Component del Patrón Decorator. Representa la unidad de servicio
 * fundamental (Core Object) sin accesorios. Es el punto de partida sobre el
 * cual se apilarán dinámicamente las capas adicionales de costos.
 */
public class CotizacionBase implements ICotizacion {

    /**
     * Calcula el costo base sin recargos. Actúa como el caso base o punto
     * terminal de la recursión en la cadena de decoradores.
     *
     * @param precioBase El valor nominal del transporte calculado por
     * volumen/distancia.
     */
    @Override
    public double calcularCosto(double precioBase) {
        return precioBase; // Retorna el valor limpio, sin lógica adicional.
    }

    @Override
    public String getDescripcion() {
        return "Envío Estándar"; // Etiqueta raíz para la construcción del detalle de factura.
    }
}
