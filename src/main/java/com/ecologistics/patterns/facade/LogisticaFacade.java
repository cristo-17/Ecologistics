package com.ecologistics.patterns.facade;

import com.ecologistics.config.ConexionBD;
import com.ecologistics.controller.BlockchainDAO;
import com.ecologistics.controller.EnvioDAO;
import com.ecologistics.model.Bloque;
import com.ecologistics.model.Envio;
import com.ecologistics.patterns.blockchain.BlockchainService;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Patrón Estructural Facade. Provee una interfaz unificada y simplificada para
 * un conjunto de interfaces en un subsistema. En este caso, oculta la
 * complejidad de coordinar la persistencia relacional (MySQL) con la lógica
 * criptográfica (Blockchain), garantizando consistencia transaccional.
 */
public class LogisticaFacade {

    private final EnvioDAO envioDAO;
    private final BlockchainDAO blockchainDAO;
    private final BlockchainService blockchainService;

    public LogisticaFacade() {
        // Inicialización de subsistemas dependientes
        this.envioDAO = new EnvioDAO();
        this.blockchainDAO = new BlockchainDAO();
        this.blockchainService = BlockchainService.getInstancia();
    }

    /**
     * Orquestación Transaccional (ACID). Ejecuta una operación atómica
     * compuesta: Registro SQL + Minado de Bloque. Si cualquier paso falla, se
     * revierte todo (Rollback) para evitar inconsistencias de datos.
     *
     * @param envio Objeto de negocio validado.
     * @param usuarioId ID del operador responsable (Non-repudiation).
     * @throws Exception Si falla la integridad referencial, la conexión o la
     * criptografía.
     */
    public void registrarNuevoEnvio(Envio envio, int usuarioId) throws Exception {
        Connection conn = ConexionBD.getInstancia().getConexion();
        try {
            // [Transaction Start] Deshabilitamos auto-commit para manejar la atomicidad manualmente.
            conn.setAutoCommit(false);

            // PASO 1: Persistencia Relacional (MySQL)
            // Se inserta el envío y se recupera el ID autogenerado, necesario para el bloque.
            int idGenerado = envioDAO.registrarEnvio(conn, envio);
            envio.setId(idGenerado);
            System.out.println(">> BD: Envío registrado con ID: " + idGenerado);

            // PASO 2: Integridad Blockchain (Linking)
            // Obtenemos el hash del último bloque para encadenar criptográficamente el nuevo registro.
            String ultimoHash = blockchainDAO.obtenerUltimoHash(conn);

            // PASO 3: Lógica de Negocio (Mining)
            // Serialización de datos críticos a JSON para inmutabilidad.
            String datosBloque = "{ \"evento\": \"ENVIO_CREADO\", \"id\": " + idGenerado + ", \"codigo\": \"" + envio.getCodigoSeguimiento() + "\" }";
            Bloque nuevoBloque = blockchainService.crearBloque(datosBloque, ultimoHash, usuarioId);

            // PASO 4: Persistencia del Ledger
            blockchainDAO.registrarBloque(conn, nuevoBloque);
            System.out.println(">> BLOCKCHAIN: Bloque generado con Hash: " + nuevoBloque.getHash());

            // [Commit] Si llegamos aquí, ambos sistemas son consistentes. Confirmamos cambios.
            conn.commit();
            System.out.println(">> TRANSACCIÓN EXITOSA: Datos persistidos íntegramente.");

        } catch (Exception e) {
            // [Rollback] Manejo de fallos: Revertir cualquier cambio parcial.
            // Esto evita tener un envío en BD sin su correspondiente bloque en el Ledger.
            try {
                if (conn != null) {
                    conn.rollback();
                    System.err.println(">> ROLLBACK: Se cancelaron todos los cambios por error.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw e; // Re-lanzar excepción para notificar a la UI (Controller/View).
        } finally {
            // Restaurar el estado de la conexión para futuras operaciones.
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
