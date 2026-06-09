package com.ube.inventario.dao;

import com.ube.inventario.db.ConexionBD;
import com.ube.inventario.model.Rol;
import com.ube.inventario.model.Usuario;
import com.ube.inventario.util.Hash;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a datos de usuarios: autenticacion y registro de auditoria.
 * Usa consultas preparadas (PreparedStatement) para evitar inyeccion SQL.
 */
public class UsuarioDAO {

    /**
     * Valida las credenciales contra la BD. Devuelve el Usuario si son
     * correctas, o null si no lo son. Registra el intento en auditoria.
     *
     * @throws SQLException si falla el acceso a la base de datos
     */
    public Usuario autenticar(String username, String passwordPlano) throws SQLException {
        String hash = Hash.sha256(passwordPlano);
        String sql = "SELECT u.id_usuario, u.username, u.nombre, r.nombre AS rol "
                   + "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol "
                   + "WHERE u.username = ? AND u.password_hash = ? AND u.activo = 1";

        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("username"),
                            rs.getString("nombre"),
                            Rol.desde(rs.getString("rol")));
                    registrarAcceso(username, true);
                    return u;
                }
            }
        }
        registrarAcceso(username, false);
        return null;
    }

    /** Guarda un intento de acceso en la tabla de auditoria. */
    public void registrarAcceso(String username, boolean exito) {
        String sql = "INSERT INTO auditoria_acceso (username, exito) VALUES (?, ?)";
        try {
            Connection cn = ConexionBD.getConexion();
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setBoolean(2, exito);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            // La auditoria no debe interrumpir el login; solo se traza.
            System.out.println("[DEBUG] No se pudo registrar auditoria: " + e.getMessage());
        }
    }
}
