package com.ecologistics.controller;

import com.ecologistics.config.ConexionBD;
import com.ecologistics.model.Envio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Envio. Centraliza las operaciones
 * CRUD y las consultas complejas (JOINs) relacionadas con la logística.
 */
public class EnvioDAO {

    /**
     * Registra un nuevo envío en la base de datos y retorna su ID autogenerado.
     * Es invocado dentro de una transacción gestionada por el Facade.
     *
     * * @param conn Conexión activa (transaccional).
     * @param envio Objeto Envio con los datos validados por el Builder.
     * @return El ID (Primary Key) generado por MySQL.
     * @throws SQLException Si ocurre un error de integridad o conexión.
     */
    public int registrarEnvio(Connection conn, Envio envio) throws SQLException {
        String sql = "INSERT INTO envios (codigo_seguimiento, tipo_producto, descripcion, temp_min, temp_max, estado, vehiculo_id, creado_por, fecha_creacion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // RETURN_GENERATED_KEYS: Vital para obtener el ID y usarlo inmediatamente en el Blockchain.
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, envio.getCodigoSeguimiento());
            ps.setString(2, envio.getTipoProducto());
            ps.setString(3, envio.getDescripcion());
            ps.setDouble(4, envio.getTempMin());
            ps.setDouble(5, envio.getTempMax());
            ps.setString(6, envio.getEstado());

            if (envio.getVehiculoId() > 0) {
                ps.setInt(7, envio.getVehiculoId());
            } else {
                ps.setNull(7, java.sql.Types.INTEGER);
            }

            ps.setInt(8, envio.getCreadoPor());

            if (envio.getFechaCreacion() != null) {
                ps.setTimestamp(9, Timestamp.valueOf(envio.getFechaCreacion()));
            } else {
                ps.setTimestamp(9, new Timestamp(System.currentTimeMillis()));
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo guardar el envío.");
            }

            // Recuperación del ID autogenerado
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    throw new SQLException("No se obtuvo el ID del envío.");
                }
            }
        }
    }

    /**
     * Recupera el listado completo de envíos enriquecido con datos de tablas
     * relacionadas. Utiliza LEFT JOIN para traer la placa del vehículo y el
     * nombre del conductor.
     *
     * * @return Lista de arrays de Strings listos para mostrar en la tabla
     * (UI).
     */
    public List<String[]> listarEnviosDetallados() {
        List<String[]> lista = new ArrayList<>();
        // Query optimizada con JOINs para evitar múltiples consultas (Problema N+1)
        String sql = "SELECT e.codigo_seguimiento, e.tipo_producto, e.estado, v.placa, e.temp_min, e.temp_max, u.nombre_completo "
                + "FROM envios e "
                + "LEFT JOIN vehiculos v ON e.vehiculo_id = v.id "
                + "LEFT JOIN conductores c ON v.conductor_id = c.id "
                + "LEFT JOIN usuarios u ON c.usuario_id = u.id "
                + "ORDER BY e.id DESC";

        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String conductor = rs.getString("nombre_completo");
                if (conductor == null) {
                    conductor = "Sin Conductor";
                }
                lista.add(new String[]{
                    rs.getString("codigo_seguimiento"),
                    rs.getString("tipo_producto"),
                    rs.getString("estado"),
                    rs.getString("placa") + " (" + conductor + ")", // Formato: PLACA (Nombre Conductor)
                    String.valueOf(rs.getDouble("temp_min")),
                    String.valueOf(rs.getDouble("temp_max"))
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * [Business Rule] Validación de Disponibilidad de Recursos. Verifica si un
     * vehículo específico está asignado a un envío en curso (CREADO, EN_RUTA o
     * PELIGRO).
     *
     * * @param vehiculoId ID del vehículo a consultar.
     * @return El nombre del conductor responsable si está ocupado, o NULL si
     * está libre.
     */
    public String verificarOcupacionVehiculo(int vehiculoId) {
        // Filtro por estados activos en ESPAÑOL (Coherencia con la BD final)
        String sql = "SELECT u.nombre_completo FROM envios e "
                + "JOIN vehiculos v ON e.vehiculo_id = v.id "
                + "JOIN conductores c ON v.conductor_id = c.id "
                + "JOIN usuarios u ON c.usuario_id = u.id "
                + "WHERE e.vehiculo_id = ? AND e.estado IN ('CREADO', 'EN_RUTA', 'PELIGRO')";

        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nombre_completo"); // Retorna el nombre del conductor que tiene el camión ocupado
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // El vehículo está libre para asignación
    }
}
