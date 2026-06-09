package com.ube.inventario.ui;

import com.ube.inventario.dao.ArticuloDAO;
import com.ube.inventario.model.Articulo;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Map;

/**
 * Formulario (JDialog) para crear o editar un articulo. Demuestra el uso de
 * JTextField, JComboBox, JSpinner y JCheckBox, con validacion de tipos y
 * rangos antes de enviar a la base de datos.
 */
public class ArticuloDialog extends JDialog {

    private final JTextField txtCodigo = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JComboBox<String> cboCategoria = new JComboBox<>();
    private final JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(0, 0, 99999, 1));
    private final JSpinner spnMinimo = new JSpinner(new SpinnerNumberModel(0, 0, 99999, 1));
    private final JComboBox<String> cboEstado =
            new JComboBox<>(new String[]{"DISPONIBLE", "EN_USO", "BAJA"});
    private final JCheckBox chkHoy = new JCheckBox("Registrar con la fecha de hoy", true);

    private final ArticuloDAO dao = new ArticuloDAO();
    private Map<String, Integer> categorias;
    private final Articulo edicion;   // null si es alta
    private boolean guardado = false;

    public ArticuloDialog(Frame padre, Articulo edicion) {
        super(padre, true);
        this.edicion = edicion;
        setTitle(edicion == null ? "Nuevo articulo" : "Editar articulo");
        setSize(420, 360);
        setLocationRelativeTo(padre);
        construirUI();
        cargarCategorias();
        if (edicion != null) {
            precargar(edicion);
        }
    }

    private void construirUI() {
        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 5, 15));

        form.add(new JLabel("Codigo:"));      form.add(txtCodigo);
        form.add(new JLabel("Nombre:"));       form.add(txtNombre);
        form.add(new JLabel("Categoria:"));    form.add(cboCategoria);
        form.add(new JLabel("Cantidad:"));     form.add(spnCantidad);
        form.add(new JLabel("Stock minimo:")); form.add(spnMinimo);
        form.add(new JLabel("Estado:"));       form.add(cboEstado);
        form.add(new JLabel("Fecha:"));        form.add(chkHoy);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(new Color(31, 78, 121));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        JButton btnCancelar = new JButton("Cancelar");

        JPanel sur = new JPanel();
        sur.add(btnGuardar);
        sur.add(btnCancelar);

        add(form, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void cargarCategorias() {
        try {
            categorias = dao.listarCategorias();
            for (String nombre : categorias.keySet()) {
                cboCategoria.addItem(nombre);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron cargar las categorias: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void precargar(Articulo a) {
        txtCodigo.setText(a.getCodigo());
        txtNombre.setText(a.getNombre());
        cboCategoria.setSelectedItem(a.getCategoria());
        spnCantidad.setValue(a.getCantidad());
        spnMinimo.setValue(a.getStockMinimo());
        cboEstado.setSelectedItem(a.getEstado());
        chkHoy.setSelected(false);
    }

    /** Valida los campos y persiste el articulo. */
    private void guardar() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();

        // Validaciones de campos obligatorios y rangos
        if (codigo.isEmpty() || nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El codigo y el nombre son obligatorios.",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cantidad = (int) spnCantidad.getValue();
        int minimo = (int) spnMinimo.getValue();
        if (minimo > cantidad) {
            int op = JOptionPane.showConfirmDialog(this,
                    "El stock minimo es mayor que la cantidad. El articulo quedara "
                    + "en alerta. Desea continuar?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (op != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Articulo a = (edicion == null) ? new Articulo() : edicion;
        a.setCodigo(codigo);
        a.setNombre(nombre);
        String cat = (String) cboCategoria.getSelectedItem();
        a.setCategoria(cat);
        a.setIdCategoria(categorias.getOrDefault(cat, 1));
        a.setCantidad(cantidad);
        a.setStockMinimo(minimo);
        a.setEstado((String) cboEstado.getSelectedItem());
        if (edicion == null || chkHoy.isSelected()) {
            a.setFechaRegistro(LocalDate.now());
        }

        try {
            if (edicion == null) {
                dao.insertar(a);
            } else {
                dao.actualizar(a);
            }
            guardado = true;
            JOptionPane.showMessageDialog(this, "Articulo guardado correctamente.",
                    "Exito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (java.sql.SQLException ex) {
            // Manejo de excepciones en la capa de UI con mensaje amigable
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar. Verifique que el codigo no este duplicado.\n\n"
                    + "Detalle: " + ex.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean fueGuardado() {
        return guardado;
    }
}
