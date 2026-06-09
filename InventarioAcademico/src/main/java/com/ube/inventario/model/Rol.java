package com.ube.inventario.model;

/**
 * Roles del sistema. El nombre debe coincidir con la columna roles.nombre
 * de la base de datos.
 */
public enum Rol {
    ADMINISTRADOR,
    OPERADOR,
    CONSULTA;

    /** Convierte un texto de la BD en el enum, de forma segura. */
    public static Rol desde(String texto) {
        if (texto == null) {
            return CONSULTA;
        }
        try {
            return Rol.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return CONSULTA;   // por defecto, el rol con menos permisos
        }
    }
}
