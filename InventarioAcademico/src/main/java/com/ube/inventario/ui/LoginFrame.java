package com.ube.inventario.ui;

import com.ube.inventario.dao.UsuarioDAO;
import com.ube.inventario.model.Usuario;
import com.ube.inventario.util.Sesion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/**
 * Ventana de inicio de sesion (formulario 100% grafico). Valida las
 * credenciales contra la base de datos y, segun el rol, abre el panel principal.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsuario = new JTextField(16);
    private final JPasswordField txtClave = new JPasswordField(16);
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginFrame() {
        setTitle("Inventario Academico - Inicio de sesion");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(420, 300);
        setLocationRelativeTo(null);   // centrar
        setResizable(false);
        construirUI();
    }

    private void construirUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        JLabel titulo = new JLabel("SISTEMA DE INVENTARIO ACADEMICO");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 15));
        titulo.setForeground(new Color(31, 78, 121));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        panel.add(titulo, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Usuario:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        panel.add(txtUsuario, c);

        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Contrasena:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        panel.add(txtClave, c);

        JButton btnEntrar = new JButton("Ingresar");
        btnEntrar.setBackground(new Color(31, 78, 121));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFocusPainted(false);
        btnEntrar.setPreferredSize(new Dimension(120, 32));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        panel.add(btnEntrar, c);

        JLabel ayuda = new JLabel("<html><center>Pruebas: admin/admin123 - "
                + "operador/oper123 - consulta/cons123</center></html>");
        ayuda.setFont(new Font("SansSerif", Font.PLAIN, 10));
        ayuda.setForeground(Color.GRAY);
        c.gridy = 4;
        panel.add(ayuda, c);

        add(panel);

        // Eventos: boton e Enter sobre la clave
        btnEntrar.addActionListener(e -> autenticar());
        txtClave.addActionListener(e -> autenticar());
    }

    /** Valida credenciales y abre el panel principal segun el rol. */
    private void autenticar() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());

        if (usuario.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese usuario y contrasena.",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Usuario u = usuarioDAO.autenticar(usuario, clave);
            if (u == null) {
                JOptionPane.showMessageDialog(this,
                        "Credenciales incorrectas o usuario inactivo.",
                        "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Sesion en memoria con el rol asignado
            Sesion.iniciar(u);
            JOptionPane.showMessageDialog(this,
                    "Bienvenido(a), " + u.getNombre() + "\nRol: " + u.getRol(),
                    "Acceso concedido", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new PrincipalFrame().setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar a la base de datos.\n"
                    + "Verifique que MySQL este activo en localhost.\n\nDetalle: "
                    + ex.getMessage(),
                    "Error de conexion", JOptionPane.ERROR_MESSAGE);
        }
    }
}
