package com.ecologistics.controller;

import com.ecologistics.config.ConexionBD;
import com.ecologistics.model.Bloque;
import com.ecologistics.patterns.blockchain.BlockchainService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de Auditoría Blockchain. Responsable de la recuperación del
 * Ledger y la ejecución de algoritmos de validación de integridad. Actúa como
 * orquestador entre la Persistencia (SQL) y la Lógica Criptográfica (Service).
 */
public class BlockchainController {

    private final BlockchainService blockchainService;

    // [Dependency Injection] Se obtiene la instancia única del servicio de encriptación (Singleton).
    public BlockchainController() {
        this.blockchainService = BlockchainService.getInstancia();
    }

    /**
     * Recupera la cadena completa de bloques desde la base de datos. Se ordena
     * estrictamente por 'index_bloque' para mantener la coherencia temporal de
     * la cadena.
     *
     * @return Lista de objetos Bloque para su visualización o auditoría.
     */
    public List<Bloque> listarBloques() {
        List<Bloque> lista = new ArrayList<>();
        String sql = "SELECT * FROM blockchain_ledger ORDER BY index_bloque ASC";

        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Bloque b = new Bloque();
                b.setIndex(rs.getInt("index_bloque"));
                b.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                b.setData(rs.getString("data_json"));
                b.setPreviousHash(rs.getString("previous_hash"));
                b.setHash(rs.getString("hash"));
                b.setNonce(rs.getInt("nonce"));
                lista.add(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * [CORE SECURITY] Algoritmo de Verificación de Integridad. Recorre el
     * ledger completo recalculando el hash SHA-256 de cada bloque en tiempo
     * real basándose en sus datos actuales y comparándolo con el hash inmutable
     * almacenado (Firma Digital).
     *
     * Si los datos fueron alterados por fuera del sistema (SQL Injection), los
     * hashes no coincidirán.
     *
     * @return Lista de IDs de bloques cuya integridad ha sido comprometida
     * (Tampered Blocks).
     */
    public List<Integer> validarIntegridadCadena() {
        List<Integer> bloquesCorruptos = new ArrayList<>();
        List<Bloque> cadena = listarBloques();

        for (Bloque bloque : cadena) {
            // 1. [Re-Hashing] Recalcular el hash usando la data presente en la BD + Algoritmo SHA-256
            String hashCalculado = blockchainService.calcularHash(bloque);

            // 2. [Verification] Comparar Hash Recalculado vs. Hash Original (Sellado)
            if (!hashCalculado.equals(bloque.getHash())) {
                // [Security Alert] Discrepancia detectada: El contenido del bloque no coincide con su firma.
                bloquesCorruptos.add(bloque.getIndex());
                System.out.println(">>> TAMPERING DETECTADO en Bloque ID: " + bloque.getIndex());
            }
        }
        return bloquesCorruptos;
    }

    /**
     * [Demo Tool] Simulación de Vulnerabilidad (Bypass de Seguridad). Ejecuta
     * una actualización directa (SQL Injection) sobre el campo 'data_json' sin
     * pasar por el proceso de minado/hashing, rompiendo la cadena de confianza
     * intencionalmente.
     */
    public void simularAtaqueTampering(int idBloque) {
        String sql = "UPDATE blockchain_ledger SET data_json = '{ \"evento\": \"HACKED\", \"msg\": \"Dato Falso\" }' WHERE index_bloque = ?";
        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBloque);
            ps.executeUpdate();
            System.out.println("!!! ATAQUE REALIZADO: Bloque " + idBloque + " corrompido.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
