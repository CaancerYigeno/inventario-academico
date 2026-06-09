package com.ube.inventario.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administrador de conexion a MySQL (patron Singleton basico).
 * <p>
 * Motor: MySQL en localhost, usuario root, contrasena vacia, segun la
 * especificacion del proyecto. La conexion se reutiliza en toda la app.
 */
public final class ConexionBD {

    // Parametros de conexion. allowPublicKeyRetrieval y useSSL=false evitan
    // errores comunes con MySQL 8 en entornos locales de desarrollo.
    private static final String URL =
            "jdbc:mysql://localhost:3306/inventario_academico"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";   // contrasena vacia

    private static Connection conexion;

    private ConexionBD() { }   // evita instanciacion

    /** Devuelve la conexion activa, creandola la primera vez. */
    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            try {
                // Carga explicita del driver (no obligatoria en JDBC 4+, pero
                // se incluye para dejar la traza clara en la documentacion).
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("No se encontro el driver JDBC de MySQL.", e);
            }
            conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
            System.out.println("[DEBUG] Conexion a MySQL establecida.");
        }
        return conexion;
    }

    /** Cierra la conexion (al salir de la aplicacion). */
    public static void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("[DEBUG] Conexion a MySQL cerrada.");
            }
        } catch (SQLException e) {
            System.out.println("[DEBUG] Error al cerrar la conexion: " + e.getMessage());
        }
    }
}
