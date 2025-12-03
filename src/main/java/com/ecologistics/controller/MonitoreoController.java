package com.ecologistics.controller;

import com.ecologistics.config.ConexionBD;
import com.ecologistics.model.Envio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del Módulo de Monitoreo IoT. Gestiona la comunicación entre los
 * sensores (simulados en la Vista) y la persistencia de alertas. Responsable de
 * la transición de estados críticos (Safe -> Danger -> Delivered).
 */
public class MonitoreoController {

    /**
     * Recupera los envíos que actualmente requieren monitoreo activo. Filtra
     * por estados operativos ('CREADO', 'EN_RUTA', 'PELIGRO') para optimizar la
     * carga de datos.
     *
     * @return Lista de objetos Envio listos para ser conectados a un sensor.
     */
    public List<Envio> listarEnviosActivos() {
        List<Envio> lista = new ArrayList<>();
        // Query optimizada: Excluye 'ENTREGADO' (DELIVERED) para enfocar al operador en lo urgente.
        String sql = "SELECT id, codigo_seguimiento, tipo_producto, temp_min, temp_max, estado FROM envios "
                + "WHERE estado IN ('CREADO', 'EN_RUTA', 'PELIGRO')"; // Estados activos en Español

        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Envio e = new Envio();
                e.setId(rs.getInt("id"));
                e.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
                e.setTipoProducto(rs.getString("tipo_producto"));
                e.setTempMin(rs.getDouble("temp_min"));
                e.setTempMax(rs.getDouble("temp_max"));
                e.setEstado(rs.getString("estado"));
                lista.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * [Critical Event Handler] Registro de Ruptura de Cadena de Frío. Ejecuta
     * dos operaciones atómicas: 1. Actualiza el estado del envío a 'PELIGRO'
     * (Pattern State persistence). 2. Inserta una alerta de auditoría con el
     * detalle de la temperatura.
     *
     * @param envioId ID del envío comprometido.
     * @param tempLectura Valor del sensor que disparó la alerta.
     */
    public void registrarIncidenteBD(int envioId, double tempLectura) {

        String sqlEnvio = "UPDATE envios SET estado = 'PELIGRO' WHERE id = ?";
        String sqlAlerta = "INSERT INTO alertas (envio_id, tipo, detalle) VALUES (?, 'TEMPERATURA', ?)";

        try (Connection conn = ConexionBD.getInstancia().getConexion()) {
            // 1. Transición de Estado: El envío ya no está seguro.
            try (PreparedStatement ps = conn.prepareStatement(sqlEnvio)) {
                ps.setInt(1, envioId);
                ps.executeUpdate();
            }
            // 2. Registro de Evidencia: Se guarda el valor exacto para auditoría forense.
            try (PreparedStatement ps = conn.prepareStatement(sqlAlerta)) {
                ps.setInt(1, envioId);
                ps.setString(2, "Ruptura de cadena de frío detectada: " + tempLectura + "°C");
                ps.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Finalización del Ciclo de Vida Logístico. Marca el envío como 'DELIVERED'
     * (ENTREGADO), liberando así al vehículo y al conductor para nuevas
     * asignaciones.
     *
     * @param envioId ID del envío que ha llegado a destino.
     */
    public void finalizarEnvio(int envioId) {
        // Corrección de estado final según reglas de negocio en Español.
        String sql = "UPDATE envios SET estado = 'DELIVERED' WHERE id = ?"; // Nota: Verificar si en BD es 'ENTREGADO' o 'DELIVERED'
        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, envioId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
