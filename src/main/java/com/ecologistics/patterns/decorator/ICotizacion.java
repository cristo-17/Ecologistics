package com.ecologistics.patterns.decorator;

/**
 * Component Interface del Patrón Decorator. Define el contrato base que deben
 * cumplir tanto los componentes concretos (CotizacionBase) como los
 * decoradores. Garantiza la intercambiabilidad y permite el anidamiento
 * recursivo.
 */
public interface ICotizacion {

    /**
     * Calcula el costo total del servicio. En el componente base retorna el
     * valor neto; en los decoradores, agrega el delta de costo.
     *
     * @param precioBase Valor inicial sobre el cual se aplican los recargos.
     * @return Costo final acumulado.
     */
    double calcularCosto(double precioBase);

    /**
     * Recupera la descripción acumulada de los servicios contratados. Permite
     * construir un desglose detallado (e.g., "Envío + Seguro + Empaque").
     */
    String getDescripcion();
}
