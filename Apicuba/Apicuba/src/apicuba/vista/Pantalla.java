package apicuba.vista;

import apicuba.negocio.Sesion;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Base de todas las pantallas: fondo #FBF5EA, barra superior (excepto en S01)
 * y una tarjeta blanca centrada horizontalmente del ancho que indica la
 * descripcion de cada pantalla.
 */
public abstract class Pantalla extends JPanel {
    private static final long serialVersionUID = 1L;

    protected final Componentes.Tarjeta tarjeta;
    private final JPanel fondo;

    protected Pantalla(int anchoTarjeta, boolean barraSuperior, boolean advertencia, boolean pie) {
        super(new BorderLayout());
        if (barraSuperior) add(barraSuperior(), BorderLayout.NORTH);
        tarjeta = new Componentes.Tarjeta(anchoTarjeta, advertencia);
        fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Estilo.FONDO);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.NORTH;
        gc.insets = new Insets(barraSuperior ? 26 : 70, 20, 10, 20);
        fondo.add(tarjeta, gc);
        if (pie) {
            JLabel p = new JLabel("UEB Apícola Pinar del Río · Empresa Apicuba © 2026", SwingConstants.CENTER);
            p.setFont(Estilo.fuente(Font.PLAIN, 10f));
            p.setForeground(Estilo.PIE);
            gc.gridy = 1;
            gc.insets = new Insets(6, 0, 10, 0);
            fondo.add(p, gc);
        }
        gc.gridy = 2;
        gc.weighty = 1;
        fondo.add(Box.createVerticalGlue(), gc);
        JScrollPane sp = new JScrollPane(fondo);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);
    }

    /** Componente que recibe el foco al abrir la pantalla (primer campo editable). */
    public Component primerFoco() {
        return null;
    }

    /** Titulo de la tarjeta (19 px, negrita, #3B2A14). */
    protected void titulo(String t) {
        tarjeta.add(Componentes.titulo(t, false));
    }

    protected void tituloAdvertencia(String t) {
        tarjeta.add(Componentes.titulo(t, true));
    }

    protected void subtitulo(String t) {
        tarjeta.add(Componentes.espacio(3));
        tarjeta.add(Componentes.apoyo(t));
    }

    protected void agregar(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjeta.add(c);
    }

    protected void separar(int alto) {
        tarjeta.add(Componentes.espacio(alto));
    }

    /**
     * Fila de filtros de los listados: campos con su etiqueta (ancho segun su peso)
     * y, a la derecha, los botones alineados con los campos.
     */
    protected JPanel filtros(JComponent[] campos, double[] pesos, JComponent... botones) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.SOUTH;
        gc.insets = new Insets(0, 0, 0, 12);
        int x = 0;
        for (int i = 0; i < campos.length; i++) {
            gc.gridx = x++;
            gc.weightx = pesos[i];
            p.add(campos[i], gc);
        }
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        for (int i = 0; i < botones.length; i++) {
            gc.gridx = x++;
            gc.insets = new Insets(0, 0, 0, i == botones.length - 1 ? 0 : 10);
            p.add(botones[i], gc);
        }
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /** Barra superior: logotipo y nombre del sistema a la izquierda; usuario, rol y Cerrar Sesion a la derecha. */
    private JComponent barraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilo.OSCURO);
        barra.setBorder(new EmptyBorder(9, 20, 9, 20));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);
        izq.add(new Componentes.Logo(12f, 6));
        JLabel sistema = new JLabel("Sistema de Gestión de Información de Producción Apícola");
        sistema.setFont(Estilo.fuente(Font.BOLD, 13f));
        sistema.setForeground(Color.WHITE);
        izq.add(sistema);

        JPanel der = new JPanel();
        der.setOpaque(false);
        der.setLayout(new BoxLayout(der, BoxLayout.X_AXIS));
        // Elemento A: usuario y rol en sesion
        JLabel usuario = new JLabel(Sesion.usuario() == null ? ""
                : "Usuario: " + Sesion.nombreUsuario() + " (" + Sesion.rol() + ")");
        usuario.setFont(Estilo.fuente(Font.BOLD, 13f));
        usuario.setForeground(Color.WHITE);
        der.add(usuario);
        der.add(Box.createHorizontalStrut(14));
        // Elemento B: Cerrar Sesion
        Componentes.Boton cerrar = new Componentes.Boton("Cerrar Sesión", Estilo.OSCURO, Color.WHITE,
                Estilo.BORDE_BARRA);
        cerrar.setFont(Estilo.fuente(Font.BOLD, 10f));
        cerrar.setBorder(new EmptyBorder(5, 10, 5, 10));
        cerrar.addActionListener(e -> Ventana.cerrarSesion());
        der.add(cerrar);

        barra.add(izq, BorderLayout.WEST);
        barra.add(der, BorderLayout.EAST);
        return barra;
    }
}
