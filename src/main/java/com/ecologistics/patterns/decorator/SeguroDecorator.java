package com.ecologistics.patterns.decorator;

/**
 * Concrete Decorator: Servicio de Aseguramiento de Carga. Extiende la
 * funcionalidad base aplicando una regla de negocio específica (recargo
 * porcentual). Implementa el principio Open/Closed: Permite añadir costos de
 * seguros sin modificar la clase 'CotizacionBase'.
 */
public class SeguroDecorator extends DecoradorCotizacion {

    public SeguroDecorator(ICotizacion cotizacion) {
        super(cotizacion); // Chain Linking: Conecta este decorador al nodo previo en la pila de ejecución.
    }

    /**
     * Inyección de Lógica de Negocio (Surcharge). Primero delega el cálculo al
     * componente envuelto (super.calcularCosto) para obtener el acumulado
     * previo, y luego aplica la regla del 15% sobre el precio base.
     */
    @Override
    public double calcularCosto(double precioBase) {
        return super.calcularCosto(precioBase) + (precioBase * 0.15);
    }

    /**
     * Concatenación de Metadatos. Enriquece la descripción del servicio para
     * reflejar el agregado en la factura final.
     */
    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Seguro Carga (15%)";
    }
}
