package com.ecologistics.model;

import java.time.LocalDateTime;

/**
 * Entidad fundamental del Blockchain. Representa un nodo inmutable en la
 * cadena, encapsulando datos transaccionales firmados criptográficamente para
 * garantizar integridad y no repudio.
 */
public class Bloque {

    private int index;          // Posición secuencial en el Ledger (Altura del bloque)
    private LocalDateTime timestamp; // Prueba temporal de existencia para auditoría

    // Payload: Datos serializados (JSON) protegidos por el Hash del bloque
    private String data;

    // Enlace criptográfico al bloque anterior. Vital para detectar manipulaciones históricas.
    private String previousHash;

    // Firma Digital (SHA-256) única. Identifica este bloque y sella su contenido.
    private String hash;

    private int nonce;          // Semilla utilizada en la prueba de trabajo (Proof of Work)
    private int creadoPor;      // ID del usuario responsable (Trazabilidad)

    public Bloque() {
    }

    public Bloque(int index, LocalDateTime timestamp, String data, String previousHash, String hash) {
        this.index = index;
        this.timestamp = timestamp;
        this.data = data;
        this.previousHash = previousHash;
        this.hash = hash;
    }

    // Getters y Setters
    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public void setPreviousHash(String previousHash) {
        this.previousHash = previousHash;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public int getNonce() {
        return nonce;
    }

    public void setNonce(int nonce) {
        this.nonce = nonce;
    }

    public int getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(int creadoPor) {
        this.creadoPor = creadoPor;
    }
}
