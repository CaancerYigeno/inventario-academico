package com.ube.inventario.ui;

import com.ube.inventario.dao.ArticuloDAO;
import com.ube.inventario.model.Articulo;
import com.ube.inventario.model.Rol;
import com.ube.inventario.util.Sesion;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel de reportes filtrados. Contiene una JTable poblada desde la BD,
 * filtros dinamicos (texto, categoria y estado) que se traducen a consultas
 * SQL parametrizadas, y acciones (nuevo/editar/eliminar) habilitadas segun rol.
 */
public class ReportePanel extends JPanel {

    private final ArticuloDAO dao = new ArticuloDAO();

    private final JTextField txtBuscar = new JTextField(14);
    private final JComboBox<String> cboCategoria = new JComboBox<>();
    private final JComboBox<String> cboEstado =
            new JComboBox<>(new String[]{"(Todos)", "DISPONIBLE", "EN_USO", "BAJA"});

    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JLabel lblResumen = new JLabel(" ");

    private final JButton btnNuevo = new JButton("Nuevo");
    private final JButton btnEditar = new JButton("Editar");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnRefrescar = new JButton("Refrescar");

    private final Runnable alCambiarDatos;   // callback para refrescar la grafica

    public ReportePanel(Runnable alCambiarDatos) {
        this.alCambiarDatos = alCambiarDatos;
        setLayout(new BorderLayout(8, 8));

        // --- Barra de filtros ---
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Buscar:"));
        filtros.add(txtBuscar);
        filtros.add(new JLabel("Categoria:"));
        filtros.add(cboCategoria);
        filtros.add(new JLabel("Estado:"));
        filtros.add(cboEstado);
        filtros.add(btnRefrescar);
        add(filtros, BorderLayout.NORTH);

        // --- Tabla ---
        String[] cols = {"ID", "Codigo", "Nombre", "Categoria", "Cantidad",
                         "Stock min.", "Estado", "Fecha"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        pintarAlertas();
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // --- Acciones y resumen ---
        JPanel sur = new JPanel(new BorderLayout());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnNuevo);
        acciones.add(btnEditar);
        acciones.add(btnEliminar);
        sur.add(acciones, BorderLayout.WEST);
        lblResumen.setHorizontalAlignment(SwingConstants.RIGHT);
        sur.add(lblResumen, BorderLayout.EAST);
        add(sur, BorderLayout.SOUTH);

        cargarCategorias();
        aplicarPermisos();
        registrarEventos();
        recargar();
    }

    /** Resalta en rojo claro las filas en alerta (cantidad <= stock minimo). */
    private void pintarAlertas() {
        DefaultTableCellRenderer render = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foco, fila, col);
                try {
                    int cantidad = Integer.parseInt(t.getValueAt(fila, 4).toString());
                    int minimo = Integer.parseInt(t.getValueAt(fila, 5).toString());
                    if (!sel) {
                        c.setBackground(cantidad <= minimo ? new Color(255, 220, 220) : Color.WHITE);
                    }
                } catch (NumberFormatException ex) {
                    if (!sel) {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        };
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(render);
        }
    }

    private void cargarCategorias() {
        cboCategoria.addItem("(Todas)");
        try {
            for (String nombre : dao.listarCategorias().keySet()) {
                cboCategoria.addItem(nombre);
            }
        } catch (SQLException ex) {
            // se mostrara el error al recargar
        }
    }

    /** Habilita/deshabilita botones segun el rol (control de visibilidad). */
    private void aplicarPermisos() {
        Rol rol = Sesion.getUsuario() != null ? Sesion.getUsuario().getRol() : Rol.CONSULTA;
        boolean puedeEditar = (rol == Rol.ADMINISTRADOR || rol == Rol.OPERADOR);
        boolean puedeEliminar = (rol == Rol.ADMINISTRADOR);

        btnNuevo.setEnabled(puedeEditar);
        btnEditar.setEnabled(puedeEditar);
        btnEliminar.setEnabled(puedeEliminar);
    }

    private void registrarEventos() {
        btnRefrescar.addActionListener(e -> recargar());
        // Filtro dinamico al escribir o cambiar combos
        txtBuscar.addActionListener(e -> recargar());
        cboCategoria.addActionListener(e -> recargar());
        cboEstado.addActionListener(e -> recargar());

        btnNuevo.addActionListener(e -> nuevo());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
    }

    /** Consulta la BD con los filtros activos y repuebla la tabla. */
    private void recargar() {
        try {
            String texto = txtBuscar.getText();
            String cat = (String) cboCategoria.getSelectedItem();
            String est = (String) cboEstado.getSelectedItem();

            List<Articulo> lista = dao.listar(texto, cat, est);
            modelo.setRowCount(0);
            int alertas = 0;
            for (Articulo a : lista) {
                modelo.addRow(new Object[]{
                        a.getId(), a.getCodigo(), a.getNombre(), a.getCategoria(),
                        a.getCantidad(), a.getStockMinimo(), a.getEstado(),
                        a.getFechaRegistro()});
                if (a.enAlerta()) {
                    alertas++;
                }
            }
            lblResumen.setText("Articulos: " + lista.size()
                    + "  |  En alerta: " + alertas + "   ");
            if (alCambiarDatos != null) {
                alCambiarDatos.run();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar el reporte: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void nuevo() {
        ArticuloDialog d = new ArticuloDialog((java.awt.Frame)
                javax.swing.SwingUtilities.getWindowAncestor(this), null);
        d.setVisible(true);
        if (d.fueGuardado()) {
            recargar();
        }
    }

    private void editar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un articulo en la tabla.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Articulo a = new Articulo();
        a.setId(Integer.parseInt(modelo.getValueAt(fila, 0).toString()));
        a.setCodigo(modelo.getValueAt(fila, 1).toString());
        a.setNombre(modelo.getValueAt(fila, 2).toString());
        a.setCategoria(modelo.getValueAt(fila, 3).toString());
        a.setCantidad(Integer.parseInt(modelo.getValueAt(fila, 4).toString()));
        a.setStockMinimo(Integer.parseInt(modelo.getValueAt(fila, 5).toString()));
        a.setEstado(modelo.getValueAt(fila, 6).toString());

        ArticuloDialog d = new ArticuloDialog((java.awt.Frame)
                javax.swing.SwingUtilities.getWindowAncestor(this), a);
        d.setVisible(true);
        if (d.fueGuardado()) {
            recargar();
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un articulo en la tabla.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
        String nombre = modelo.getValueAt(fila, 2).toString();
        int op = JOptionPane.showConfirmDialog(this,
                "Eliminar el articulo \"" + nombre + "\"?",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            try {
                dao.eliminar(id);
                recargar();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "No se pudo eliminar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
