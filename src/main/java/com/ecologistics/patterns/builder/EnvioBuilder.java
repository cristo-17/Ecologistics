package com.ecologistics.patterns.builder;

import com.ecologistics.model.Envio;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementación del Patrón Builder. Resuelve la complejidad de instanciación
 * de la clase 'Envio', la cual requiere múltiples parámetros de configuración
 * (temperaturas, códigos, asignaciones). Evita el antipatrón "Telescoping
 * Constructor" y garantiza que el objeto final sea consistente.
 */
public class EnvioBuilder {

    private Envio envio;

    public EnvioBuilder() {
        this.envio = new Envio();
    }

    /**
     * Generación de Identificador Único y Trazabilidad Temporal. Asigna un UUID
     * versión 4 truncado para el tracking y establece el timestamp de creación.
     */
    public EnvioBuilder generarCodigo() {
        // Genera un código tipo "TRK-12345678" para uso humano
        String codigo = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        envio.setCodigoSeguimiento(codigo);
        envio.setFechaCreacion(LocalDateTime.now());

        // Inicialización del Ciclo de Vida (State Pattern Support)
        envio.setEstado("CREADO");

        return this;
    }

    // Inyección de reglas de negocio provenientes del Factory (Agro/Medicamento)
    public EnvioBuilder conDetallesProducto(String tipo, double min, double max, String descripcion) {
        envio.setTipoProducto(tipo);
        envio.setTempMin(min);
        envio.setTempMax(max);
        envio.setDescripcion(descripcion);
        return this;
    }

    public EnvioBuilder conCantidad(int cantidad) {
        envio.setCantidad(cantidad);
        return this;
    }

    public EnvioBuilder asignarVehiculo(int vehiculoId) {
        envio.setVehiculoId(vehiculoId);
        return this;
    }

    public EnvioBuilder creadoPor(int usuarioId) {
        envio.setCreadoPor(usuarioId);
        return this;
    }

    /**
     * Método Terminal de Construcción. Ejecuta validaciones finales de
     * integridad antes de liberar la instancia. Si faltan datos críticos,
     * impide la creación del objeto para evitar NullPointerExceptions futuros.
     *
     * @return Instancia de Envio válida y lista para persistencia.
     */
    public Envio build() {
        // [Data Integrity Check] Validaciones de campos mandatorios
        if (envio.getCodigoSeguimiento() == null) {
            throw new IllegalStateException("El envío debe tener un código generado");
        }
        if (envio.getTipoProducto() == null) {
            throw new IllegalStateException("El envío debe tener un tipo de producto");
        }
        return envio;
    }
}
