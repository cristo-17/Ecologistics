package com.ecologistics.patterns.factory;

/**
 * Product Interface del Patrón Factory. Define el contrato estricto que todos
 * los tipos de carga deben cumplir. Permite que el sistema trate a 'Agro' y
 * 'Medicamento' de forma polimórfica, desacoplando la lógica de validación de
 * la implementación específica.
 */
public interface ReglaProducto {

    // Identificador de tipo para persistencia y lógica de UI.
    String getTipo();

    // Definición de umbrales críticos para el monitoreo IoT (Sensor Observer).
    double getTempMin();

    double getTempMax();

    // Metadatos para instrucciones de manejo en almacén.
    String getCuidadosEspeciales();
}
