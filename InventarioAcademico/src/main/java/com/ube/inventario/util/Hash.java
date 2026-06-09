package com.ube.inventario.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilidad para el hash de contrasenas con SHA-256.
 * <p>
 * Nota de seguridad: en un sistema de produccion se usaria bcrypt/Argon2 con
 * salt. Aqui se emplea SHA-256 por simplicidad academica, coherente con el
 * alcance del proyecto integrador.
 */
public final class Hash {

    private Hash() { }

    public static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Error al calcular el hash", e);
        }
    }
}
