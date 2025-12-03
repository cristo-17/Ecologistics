package com.ecologistics.patterns.factory;

/**
 * Concrete Product: Perfil Logístico Farmacéutico. Define restricciones
 * estrictas para carga de alto valor/riesgo. Rango Térmico: 2°C - 8°C (Cadena
 * de frío estándar para vacunas/insulinas).
 */
public class Medicamento implements ReglaProducto {

    @Override
    public String getTipo() {
        return "MEDICAMENTO";
    }

    @Override
    public double getTempMin() {
        return 2.0;
    }

    @Override
    public double getTempMax() {
        return 8.0;
    }

    @Override
    public String getCuidadosEspeciales() {
        return "Control estricto de cadena de frío. Requiere certificación.";
    }
}
