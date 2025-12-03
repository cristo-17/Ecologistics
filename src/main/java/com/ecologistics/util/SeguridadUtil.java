package com.ecologistics.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility Class para Criptografía y Seguridad. Centraliza las operaciones de
 * Hashing de contraseñas. Se utiliza el algoritmo BCrypt (Blowfish Cipher)
 * debido a su propiedad "Slow Hashing", lo que mitiga ataques de fuerza bruta y
 * Rainbow Tables al hacer computacionalmente costosa la reversión.
 */
public class SeguridadUtil {

    /**
     * Generación de Hash Seguro (Sign-Up / Reset Password). Aplica un "Salt"
     * aleatorio y ejecuta el algoritmo de hashing.
     *
     * @param passwordPlano Credencial en texto plano ingresada por el usuario.
     * @return Digest criptográfico listo para persistencia (Nunca se guarda el
     * plano).
     */
    public static String encriptar(String passwordPlano) {
        // [Security Config] Work Factor = 12 (2^12 iteraciones).
        // Aumentar este número incrementa exponencialmente el tiempo de cálculo, mejorando la seguridad
        // pero impactando la UX. 12 es el estándar industrial actual.
        return BCrypt.hashpw(passwordPlano, BCrypt.gensalt(12));
    }

    /**
     * Verificación de Credenciales (Login). Compara el texto plano contra el
     * hash almacenado. BCrypt extrae el "Salt" del hash guardado y re-calcula
     * el hash del input para verificar coincidencia.
     *
     * @param passwordPlano Contraseña ingresada en el Login.
     * @param hashGuardado Hash recuperado de la Base de Datos.
     * @return true si coinciden matemáticamente.
     */
    public static boolean verificar(String passwordPlano, String hashGuardado) {
        try {
            return BCrypt.checkpw(passwordPlano, hashGuardado);
        } catch (Exception e) {
            // Fail-Secure: En caso de error de formato o null, denegar acceso por defecto.
            System.err.println("Error verificando password: " + e.getMessage());
            return false;
        }
    }
}
