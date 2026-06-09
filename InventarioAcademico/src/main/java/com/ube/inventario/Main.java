package com.ube.inventario;

import com.ube.inventario.db.ConexionBD;
import com.ube.inventario.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicacion de escritorio.
 * Lanza la ventana de login dentro del Event Dispatch Thread de Swing.
 */
public class Main {

    public static void main(String[] args) {
        // Aspecto nativo del sistema operativo
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("[DEBUG] No se pudo aplicar el Look&Feel del sistema.");
        }

        // Cierra la conexion a la BD al terminar la aplicacion
        Runtime.getRuntime().addShutdownHook(new Thread(ConexionBD::cerrar));

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
