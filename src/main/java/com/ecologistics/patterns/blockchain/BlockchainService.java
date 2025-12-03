package com.ecologistics.patterns.blockchain;

import com.ecologistics.model.Bloque;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Servicio de Criptografía y Gestión del Ledger. Implementa la lógica de
 * hashing (SHA-256) y minado de bloques. Garantiza la inmutabilidad de los
 * datos mediante firmas digitales concatenadas.
 */
public class BlockchainService {

    // [Pattern: Singleton] Centraliza el motor criptográfico para asegurar consistencia en el algoritmo.
    private static BlockchainService instancia;

    // [Critical] Estandarización de resolución temporal.
    // MySQL y Java manejan la precisión de nanosegundos de forma diferente. 
    // Para garantizar que el hash calculado en memoria sea idéntico al verificado desde la BD,
    // es obligatorio usar un formato de fecha determinista (truncado a segundos).
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private BlockchainService() {
    }

    public static BlockchainService getInstancia() {
        if (instancia == null) {
            instancia = new BlockchainService();
        }
        return instancia;
    }

    /**
     * Genera y sella un nuevo bloque en la cadena.
     *
     * @param data Payload transaccional (JSON).
     * @param previousHash Hash del bloque anterior (Link de integridad).
     * @return Objeto Bloque con su firma digital (Hash) calculada y sellada.
     */
    public Bloque crearBloque(String data, String previousHash, int usuarioId) {
        Bloque nuevoBloque = new Bloque();

        // Normalización: Eliminamos nanosegundos para evitar discrepancias de persistencia.
        nuevoBloque.setTimestamp(LocalDateTime.now().withNano(0));

        nuevoBloque.setData(data);
        nuevoBloque.setPreviousHash(previousHash);
        nuevoBloque.setCreadoPor(usuarioId);
        nuevoBloque.setNonce(0); // Placeholder para futura implementación de Proof-of-Work

        // [Sealing] Calculamos la firma digital irrevocable.
        String hashCalculado = calcularHash(nuevoBloque);
        nuevoBloque.setHash(hashCalculado);

        return nuevoBloque;
    }

    /**
     * Algoritmo de Hashing Determinista. Concatena los atributos críticos del
     * bloque y aplica SHA-256. Cualquier cambio mínimo en el timestamp, data o
     * previousHash alterará radicalmente este resultado (Efecto Avalancha).
     */
    public String calcularHash(Bloque b) {
        // Usamos el formateador estricto para garantizar que el String base sea idéntico siempre.
        String fechaString = b.getTimestamp().format(FORMATO_FECHA);

        String input = b.getPreviousHash()
                + fechaString
                + b.getData()
                + b.getNonce();

        return aplicarSHA256(input);
    }

    // Implementación estándar de SHA-256 usando bibliotecas nativas de Java Security.
    private String aplicarSHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error fatal en algoritmo de encriptación", e);
        }
    }
}
