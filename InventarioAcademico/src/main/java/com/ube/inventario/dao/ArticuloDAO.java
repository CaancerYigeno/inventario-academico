package com.ube.inventario.dao;

import com.ube.inventario.db.ConexionBD;
import com.ube.inventario.model.Articulo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a datos de articulos y categorias. Toda consulta usa
 * PreparedStatement. Los filtros del reporte se arman dinamicamente de forma
 * parametrizada (sin concatenar valores del usuario en el SQL).
 */
public class ArticuloDAO {

    /** Lista todas las categorias como mapa nombre -> id (para los JComboBox). */
    public Map<String, Integer> listarCategorias() throws SQLException {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        String sql = "SELECT id_categoria, nombre FROM categorias ORDER BY nombre";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getString("nombre"), rs.getInt("id_categoria"));
            }
        }
        return mapa;
    }

    /**
     * Lista articulos aplicando filtros opcionales. Cualquier parametro puede
     * ser null/vacio para no filtrar por el. Devuelve la lista para poblar la JTable.
     */
    public List<Articulo> listar(String texto, String categoria, String estado) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id_articulo, codigo, nombre, categoria, cantidad, "
              + "stock_minimo, estado, fecha_registro FROM v_articulos WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (codigo LIKE ? OR nombre LIKE ?)");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        if (categoria != null && !categoria.isBlank() && !"(Todas)".equals(categoria)) {
            sql.append(" AND categoria = ?");
            params.add(categoria);
        }
        if (estado != null && !estado.isBlank() && !"(Todos)".equals(estado)) {
            sql.append(" AND estado = ?");
            params.add(estado);
        }
        sql.append(" ORDER BY codigo");

        List<Articulo> lista = new ArrayList<>();
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date f = rs.getDate("fecha_registro");
                    lista.add(new Articulo(
                            rs.getInt("id_articulo"),
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("categoria"),
                            rs.getInt("cantidad"),
                            rs.getInt("stock_minimo"),
                            rs.getString("estado"),
                            f != null ? f.toLocalDate() : LocalDate.now()));
                }
            }
        }
        return lista;
    }

    /** Inserta un nuevo articulo. */
    public void insertar(Articulo a) throws SQLException {
        String sql = "INSERT INTO articulos "
                   + "(codigo, nombre, id_categoria, cantidad, stock_minimo, estado, fecha_registro) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getCodigo());
            ps.setString(2, a.getNombre());
            ps.setInt(3, a.getIdCategoria());
            ps.setInt(4, a.getCantidad());
            ps.setInt(5, a.getStockMinimo());
            ps.setString(6, a.getEstado());
            ps.setDate(7, Date.valueOf(a.getFechaRegistro()));
            ps.executeUpdate();
        }
    }

    /** Actualiza un articulo existente por id. */
    public void actualizar(Articulo a) throws SQLException {
        String sql = "UPDATE articulos SET codigo=?, nombre=?, id_categoria=?, "
                   + "cantidad=?, stock_minimo=?, estado=? WHERE id_articulo=?";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, a.getCodigo());
            ps.setString(2, a.getNombre());
            ps.setInt(3, a.getIdCategoria());
            ps.setInt(4, a.getCantidad());
            ps.setInt(5, a.getStockMinimo());
            ps.setString(6, a.getEstado());
            ps.setInt(7, a.getId());
            ps.executeUpdate();
        }
    }

    /** Elimina un articulo por id. */
    public void eliminar(int idArticulo) throws SQLException {
        String sql = "DELETE FROM articulos WHERE id_articulo = ?";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idArticulo);
            ps.executeUpdate();
        }
    }

    /** Devuelve la cantidad total de unidades por categoria (para la grafica). */
    public Map<String, Integer> totalesPorCategoria() throws SQLException {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        String sql = "SELECT categoria, SUM(cantidad) AS total FROM v_articulos "
                   + "GROUP BY categoria ORDER BY categoria";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getString("categoria"), rs.getInt("total"));
            }
        }
        return mapa;
    }
}
