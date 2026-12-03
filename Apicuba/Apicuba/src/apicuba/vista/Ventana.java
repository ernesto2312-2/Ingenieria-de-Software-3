package apicuba.vista;

import apicuba.datos.Conexion;
import apicuba.negocio.ServicioAutenticacion;
import apicuba.negocio.Sesion;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

/** Ventana unica de la aplicacion: muestra una pantalla a la vez (S01 a S18). */
public final class Ventana {

    private static JFrame marco;

    private Ventana() { }

    public static JFrame marco() {
        return marco;
    }

    public static void iniciar() {
        Alerta.configurar();
        marco = new JFrame("Sistema de Gestión de Información de Producción Apícola · UEB Apícola Pinar del Río");
        marco.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        marco.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ServicioAutenticacion.cerrarSesion();
                Conexion.cerrar();
                marco.dispose();
                System.exit(0);
            }
        });
        marco.setIconImage(icono());
        marco.setMinimumSize(new Dimension(1000, 680));
        marco.setSize(1220, 820);
        marco.setLocationRelativeTo(null);
        ir(new S01Autenticacion());
        marco.setVisible(true);
    }

    /** Muestra una pantalla y coloca el foco en su primer campo editable. */
    public static void ir(Pantalla p) {
        marco.setContentPane(p);
        marco.revalidate();
        marco.repaint();
        final Component foco = p.primerFoco();
        if (foco != null) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    foco.requestFocusInWindow();
                }
            });
        }
    }

    /** Abre el menu principal del rol de la cuenta autenticada (S02, S10, S12 o S15). */
    public static void irAlMenu() {
        String rol = Sesion.rol();
        if (Sesion.ROL_INFORMATICA.equals(rol)) ir(new S02MenuInformatica());
        else if (Sesion.ROL_RESPONSABLE.equals(rol)) ir(new S10MenuResponsable());
        else if (Sesion.ROL_CIAPI.equals(rol)) ir(new S12MenuEspecialistaCiapi());
        else if (Sesion.ROL_APICUBA.equals(rol)) ir(new S15MenuEspecialistaApicuba());
    }

    /** Cerrar Sesion (elemento B de los menus): registra el cierre y regresa a S01. */
    public static void cerrarSesion() {
        ServicioAutenticacion.cerrarSesion();
        ir(new S01Autenticacion());
    }

    private static BufferedImage icono() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Componentes.suavizar(g);
        g.setColor(Estilo.MIEL);
        g.fillRoundRect(1, 1, 30, 30, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(Estilo.fuente(java.awt.Font.BOLD, 20f));
        g.drawString("A", 9, 24);
        g.dispose();
        new ImageIcon(img);
        return img;
    }
}
