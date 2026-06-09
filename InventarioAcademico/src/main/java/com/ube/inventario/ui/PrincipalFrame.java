package com.ube.inventario.ui;

import com.ube.inventario.dao.ArticuloDAO;
import com.ube.inventario.db.ConexionBD;
import com.ube.inventario.model.Rol;
import com.ube.inventario.model.Usuario;
import com.ube.inventario.util.Sesion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Ventana principal de la aplicacion. Muestra modulos en pestanas cuya
 * disponibilidad depende del rol del usuario autenticado:
 *   - ADMINISTRADOR: Inicio, Reportes (CRUD completo) y Auditoria.
 *   - OPERADOR:      Inicio y Reportes (alta/edicion, sin eliminar).
 *   - CONSULTA:      Inicio y Reportes (solo lectura).
 */
public class PrincipalFrame extends JFrame {

    private final ArticuloDAO articuloDAO = new ArticuloDAO();
    private final GraficaPanel grafica = new GraficaPanel();

    public PrincipalFrame() {
        Usuario u = Sesion.getUsuario();
        setTitle("Inventario Academico - " + (u != null ? u.toString() : ""));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);
        construirUI();
        refrescarGrafica();
    }

    private void construirUI() {
        Usuario u = Sesion.getUsuario();
        Rol rol = (u != null) ? u.getRol() : Rol.CONSULTA;

        // --- Barra superior con datos de sesion y logout ---
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(new Color(31, 78, 121));
        barra.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel lbl = new JLabel("Usuario: " + (u != null ? u.getNombre() : "")
                + "   |   Rol: " + rol);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        barra.add(lbl, BorderLayout.WEST);

        JButton btnSalir = new JButton("Cerrar sesion");
        btnSalir.setFocusPainted(false);
        btnSalir.addActionListener(e -> cerrarSesion());
        barra.add(btnSalir, BorderLayout.EAST);
        add(barra, BorderLayout.NORTH);

        // --- Pestanas segun rol ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inicio", construirInicio());
        tabs.addTab("Reportes", new ReportePanel(this::refrescarGrafica));
        if (rol == Rol.ADMINISTRADOR) {
            tabs.addTab("Auditoria de accesos", construirAuditoria());
        }
        add(tabs, BorderLayout.CENTER);
    }

    /** Panel de bienvenida con el panel grafico (Graphics2D). */
    private JPanel construirInicio() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Panel informativo del inventario academico");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        titulo.setForeground(new Color(31, 78, 121));
        panel.add(titulo, BorderLayout.NORTH);

        panel.add(grafica, BorderLayout.CENTER);

        JLabel pie = new JLabel("La grafica muestra el total de unidades por categoria. "
                + "Actualice los datos en la pestana Reportes.");
        pie.setForeground(Color.GRAY);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    /** Panel de auditoria (solo Administrador): historial de accesos. */
    private JPanel construirAuditoria() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Usuario", "Exito", "Fecha y hora"};
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(22);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Carga del historial de accesos
        String sql = "SELECT id_acceso, username, exito, fecha_hora "
                   + "FROM auditoria_acceso ORDER BY fecha_hora DESC LIMIT 100";
        try {
            PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                            rs.getInt("id_acceso"),
                            rs.getString("username"),
                            rs.getBoolean("exito") ? "OK" : "FALLIDO",
                            rs.getTimestamp("fecha_hora")});
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cargar la auditoria: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return panel;
    }

    /** Recarga los datos de la grafica desde la BD. */
    private void refrescarGrafica() {
        try {
            grafica.setDatos(articuloDAO.totalesPorCategoria());
        } catch (SQLException ex) {
            System.out.println("[DEBUG] Error al refrescar grafica: " + ex.getMessage());
        }
    }

    private void cerrarSesion() {
        int op = JOptionPane.showConfirmDialog(this, "Desea cerrar la sesion?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            Sesion.cerrar();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
