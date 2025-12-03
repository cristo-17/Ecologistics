package com.ecologistics.patterns.factory;

/**
 * Concrete Product: Perfil Logístico Agrícola. Encapsula las reglas de negocio
 * específicas para el transporte de perecibles. Rango Térmico: 8°C - 15°C
 * (Estándar para frutas/verduras de exportación).
 */
public class Agro implements ReglaProducto {

    @Override
    public String getTipo() {
        return "AGRO";
    }

    @Override
    public double getTempMin() {
        return 8.0;
    }

    @Override
    public double getTempMax() {
        return 15.0;
    }

    @Override
    public String getCuidadosEspeciales() {
        return "Ventilación constante. Evitar humedad excesiva.";
    }
}
