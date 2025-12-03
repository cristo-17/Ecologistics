package com.ecologistics.controller;

import com.ecologistics.model.Bloque;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Data Access Object (DAO) para la entidad Blockchain Ledger. Maneja la
 * persistencia de bajo nivel de los bloques criptográficos.
 */
public class BlockchainDAO {

    /**
     * Recupera el hash del último bloque registrado (Top of Chain). Crítico
     * para garantizar el encadenamiento criptográfico: Hash(N) depende de
     * Hash(N-1).
     *
     * * @param conn Conexión activa (parte de la transacción global del
     * Facade).
     * @return El hash hexadecimal del último bloque o "0" si es el primer
     * bloque (Genesis).
     */
    public String obtenerUltimoHash(Connection conn) throws SQLException {
        // Orden descendente por ID para obtener el más reciente eficientemente.
        String sql = "SELECT hash FROM blockchain_ledger ORDER BY index_bloque DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("hash");
            }
        }
        return "0"; // Bootstrap: Si el ledger está vacío, retornamos el hash semilla (Génesis).
    }

    /**
     * Persiste un nuevo bloque minado en el Ledger inmutable.
     *
     * * @param conn Conexión transaccional (Atomicity: Commit/Rollback
     * manejado por Facade).
     * @param bloque Objeto con los datos ya firmados y hasheados.
     */
    public void registrarBloque(Connection conn, Bloque bloque) throws SQLException {
        String sql = "INSERT INTO blockchain_ledger (timestamp, data_json, previous_hash, hash, nonce, creado_por) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(bloque.getTimestamp()));
            ps.setString(2, bloque.getData());
            ps.setString(3, bloque.getPreviousHash()); // Link al pasado
            ps.setString(4, bloque.getHash());         // Firma actual
            ps.setInt(5, bloque.getNonce());
            ps.setInt(6, bloque.getCreadoPor());
            ps.executeUpdate();
        }
    }
}
