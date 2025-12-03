package com.ecologistics.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Singleton: 'volatile' garantiza visibilidad de memoria en accesos concurrentes.
    private static volatile ConexionBD instancia;
    private Connection conexion;

    // Configuración JDBC. Timezone UTC evita inconsistencias de timestamp en Blockchain.
    private final String URL = "jdbc:mysql://localhost:3306/db_ecologistics?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    private final String USER = "root";     // <-- USUARIO MYSQL
    private final String PASSWORD = "root"; // <-- CONTRASEÑA MYSQL

    // Constructor Privado: Bloquea instanciación externa.
    private ConexionBD() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println(">>> [Singleton] Conexión a BD establecida correctamente.");
        } catch (ClassNotFoundException | SQLException e) {
            // Error Crítico: Sin persistencia el sistema es inoperable.
            System.err.println("!!! ERROR CRÍTICO DE CONEXIÓN: " + e.getMessage());
        }
    }

    // Acceso Global Thread-Safe. Implementa Double-Checked Locking para performance.
    public static ConexionBD getInstancia() {
        if (instancia == null) {
            synchronized (ConexionBD.class) { // Bloqueo solo en primera instanciación.
                if (instancia == null) {
                    instancia = new ConexionBD();
                }
            }
        } else {
            // Resilience: Auto-reconexión si el pool cierra la sesión por timeout.
            try {
                if (instancia.conexion == null || instancia.conexion.isClosed()) {
                    synchronized (ConexionBD.class) {
                        if (instancia.conexion == null || instancia.conexion.isClosed()) {
                            instancia = new ConexionBD();
                        }
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return instancia;
    }

    public Connection getConexion() {
        return conexion;
    }
}
