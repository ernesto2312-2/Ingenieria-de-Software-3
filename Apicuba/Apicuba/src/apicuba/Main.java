package apicuba;

import apicuba.datos.Conexion;
import apicuba.vista.Ventana;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.SQLException;

/**
 * Sistema de Gestion de Informacion de Produccion Apicola
 * UEB Apicola Pinar del Rio · Empresa Apicuba
 *
 * Aplicacion de escritorio en Java Swing. Abre la base de datos embebida
 * (la crea con los datos iniciales la primera vez) y muestra la pantalla S01.
 */
public final class Main {

    private Main() { }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // se mantiene el aspecto por defecto
        }
        try {
            Conexion.obtener();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "No se pudo abrir la base de datos: " + e.getMessage(),
                    "Mensaje de alerta!!", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Ventana.iniciar();
            }
        });
    }
}
