package com.ecologistics.controller;

import com.ecologistics.config.ConexionBD;
import com.ecologistics.model.Vehiculo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la gestión de la Flota Vehicular. Abstrae las
 * consultas SQL relacionadas con la disponibilidad y características de los
 * camiones.
 */
public class VehiculoDAO {

    /**
     * Recupera el inventario de vehículos aptos para asignación logística.
     * Aplica filtros de estado para garantizar que solo se muestren unidades
     * funcionales en el ComboBox.
     *
     * @return Lista de vehículos operativos con sus metadatos visuales (fotos).
     */
    public List<Vehiculo> listarVehiculosDisponibles() {
        List<Vehiculo> lista = new ArrayList<>();

        // [Business Rule] Filtro estricto: Solo se listan vehículos 'OPERATIVO'.
        // Excluye unidades en 'MANTENIMIENTO' o 'BAJA' para prevenir errores operativos de asignación.
        String sql = "SELECT id, placa, modelo, capacidad_kg, ruta_foto FROM vehiculos WHERE estado = 'OPERATIVO'";

        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Vehiculo v = new Vehiculo();
                v.setId(rs.getInt("id"));
                v.setPlaca(rs.getString("placa"));
                v.setModelo(rs.getString("modelo"));
                v.setCapacidadKg(rs.getDouble("capacidad_kg"));

                // [UX Support] Mapeo de assets visuales.
                // La ruta relativa se carga aquí para permitir la previsualización dinámica en la Vista de Registro.
                v.setRutaFoto(rs.getString("ruta_foto"));

                lista.add(v);
            }
        } catch (SQLException e) {
            System.err.println("Error listando vehículos: " + e.getMessage());
        }
        return lista;
    }
}
