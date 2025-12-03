package com.ecologistics.controller;

import com.ecologistics.model.Envio;
import com.ecologistics.model.Vehiculo;
import com.ecologistics.patterns.builder.EnvioBuilder;
import com.ecologistics.patterns.facade.LogisticaFacade;
import com.ecologistics.patterns.factory.ProductoFactory;
import com.ecologistics.patterns.factory.ReglaProducto;
import java.util.List;

/**
 * Controlador Principal del Módulo Logístico. Actúa como orquestador entre la
 * capa de Presentación (View) y la Lógica de Negocio. Responsable de coordinar
 * la creación de objetos complejos y la ejecución de transacciones
 * distribuidas.
 */
public class LogisticaController {

    private final VehiculoDAO vehiculoDAO;
    private final LogisticaFacade logisticaFacade;
    private final com.ecologistics.controller.EnvioDAO envioDAO;

    // Inicialización de componentes DAO y Servicios (Facade).
    public LogisticaController() {
        this.vehiculoDAO = new VehiculoDAO();
        this.logisticaFacade = new LogisticaFacade();
        this.envioDAO = new com.ecologistics.controller.EnvioDAO();
    }

    // Data Binding: Recuperación de flota operativa para popular ComboBox en UI.
    public List<Vehiculo> obtenerVehiculos() {
        return vehiculoDAO.listarVehiculosDisponibles();
    }

    // Reporting: Obtención de dataset plano para la grilla del Auditor.
    public List<String[]> obtenerListadoEnvios() {
        return envioDAO.listarEnviosDetallados();
    }

    /**
     * [Business Rule] Validación de Integridad de Recursos. Previene conflictos
     * de asignación verificando si el vehículo tiene procesos activos.
     *
     * @return Nombre del conductor responsable si está ocupado, o null si está
     * libre.
     */
    public String validarDisponibilidad(int vehiculoId) {
        return envioDAO.verificarOcupacionVehiculo(vehiculoId);
    }

    /**
     * Método Maestro de Creación de Envíos. Integra tres patrones de diseño
     * para garantizar un objeto válido y persistente.
     */
    public void procesarCreacionEnvio(String tipoProducto, String descripcion, int cantidad, Vehiculo vehiculoSeleccionado, int idUsuario) throws Exception {

        // 1. [Pattern: Factory Method] Abstracción de Reglas de Negocio.
        // Desacopla la lógica de temperaturas (Agro vs Medicamento) de la vista.
        ReglaProducto reglas = ProductoFactory.crearProducto(tipoProducto);

        // 2. [Pattern: Builder] Construcción de Objeto Complejo.
        // Encapsula la lógica de generación de códigos UUID, timestamps y asignación de atributos paso a paso.
        Envio nuevoEnvio = new EnvioBuilder()
                .generarCodigo()
                .conDetallesProducto(
                        reglas.getTipo(),
                        reglas.getTempMin(),
                        reglas.getTempMax(),
                        descripcion
                )
                .conCantidad(cantidad)
                .asignarVehiculo(vehiculoSeleccionado.getId())
                .creadoPor(idUsuario)
                .build(); // Retorna la instancia final validada.

        // 3. [Pattern: Facade] Transacción Atómica.
        // Simplifica la complejidad de escribir en SQL y minar en Blockchain simultáneamente.
        logisticaFacade.registrarNuevoEnvio(nuevoEnvio, idUsuario);

        System.out.println("Controller: Envío procesado exitosamente.");
    }

    // Query auxiliar para UX (Recuperación de assets visuales del usuario/conductor).
    public String obtenerFotoPorUsuario(int usuarioId) {
        String sql = "SELECT ruta_foto FROM conductores WHERE usuario_id = ?";
        try (java.sql.Connection conn = com.ecologistics.config.ConexionBD.getInstancia().getConexion(); java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("ruta_foto");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
