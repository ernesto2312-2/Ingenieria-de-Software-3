package apicuba.vista;

import javax.swing.JOptionPane;
import javax.swing.UIManager;
import java.awt.Component;

/**
 * Mensajes de alerta (seccion 2.1) hechos con JOptionPane: cuadro modal con el
 * titulo "Mensaje de alerta!!", icono de advertencia, exito o pregunta, y los
 * botones Aceptar (y Cancelar en las alertas de confirmacion). Cerrar con la X
 * equivale a Aceptar en las informativas y a Cancelar en las de confirmacion.
 */
public final class Alerta {

    private static final String TITULO = "Mensaje de alerta!!";

    private Alerta() { }

    static void configurar() {
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.yesButtonText", "Aceptar");
        UIManager.put("OptionPane.noButtonText", "Cancelar");
        UIManager.put("OptionPane.messageFont", Estilo.fuente(java.awt.Font.PLAIN, 13f));
        UIManager.put("OptionPane.buttonFont", Estilo.fuente(java.awt.Font.BOLD, 12.5f));
        UIManager.put("OptionPane.background", new javax.swing.plaf.ColorUIResource(0xFA, 0xFA, 0xFA));
        UIManager.put("Panel.background", new javax.swing.plaf.ColorUIResource(0xFA, 0xFA, 0xFA));
    }

    /** Ajusta el texto a un cuadro de 460 px de ancho. */
    private static String html(String m) {
        String t = m.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return "<html><body style='width: 330px'>" + t + "</body></html>";
    }

    /** Alerta de advertencia (errores de validacion). */
    public static void advertencia(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, html(mensaje), TITULO, JOptionPane.WARNING_MESSAGE);
    }

    /** Alerta de exito. */
    public static void exito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, html(mensaje), TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Alerta de confirmacion: true con Aceptar; false con Cancelar o con la X. */
    public static boolean confirmar(Component padre, String mensaje) {
        Object[] opciones = {"Aceptar", "Cancelar"};
        int r = JOptionPane.showOptionDialog(padre, html(mensaje), TITULO, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        return r == 0;
    }

    /** Fallo tecnico de la base de datos o del sistema de archivos (no forma parte de las validaciones). */
    public static void errorTecnico(Component padre, Exception e) {
        JOptionPane.showMessageDialog(padre, html("Ocurrió un error al acceder a la base de datos: "
                + e.getMessage()), TITULO, JOptionPane.ERROR_MESSAGE);
    }
}
