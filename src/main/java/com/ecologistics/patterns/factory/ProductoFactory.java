package com.ecologistics.patterns.factory;

/**
 * Factory Class (Creator). Centraliza la lógica de instanciación de productos
 * logísticos. Elimina la necesidad de usar 'new' dispersos en el código cliente
 * (Controlador), facilitando la escalabilidad: si agregamos "CARNE", solo
 * modificamos esta clase.
 */
public class ProductoFactory {

    /**
     * Método de Fabricación Estático.
     *
     * @param tipo Discriminador (String) proveniente de la selección del
     * usuario en UI.
     * @return Una instancia concreta (Agro/Medicamento) bajo la interfaz común
     * ReglaProducto.
     * @throws IllegalArgumentException Si el tipo solicitado no está soportado
     * por el sistema.
     */
    public static ReglaProducto crearProducto(String tipo) {
        if (tipo == null) {
            return null;
        }
        // Selección de estrategia de instanciación
        if (tipo.equalsIgnoreCase("MEDICAMENTO")) {
            return new Medicamento();
        } else if (tipo.equalsIgnoreCase("AGRO")) {
            return new Agro();
        }

        throw new IllegalArgumentException("Tipo de producto desconocido: " + tipo);
    }
}
