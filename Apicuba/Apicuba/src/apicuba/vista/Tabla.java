package apicuba.vista;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla de la guia de estilo: encabezado #3B2A14, filas con borde inferior
 * #EFE3CC, fila seleccionada #FFF1D6, etiquetas de estado de color y acciones
 * por fila como enlaces subrayados. Si no hay filas muestra un texto.
 */
public class Tabla extends JTable {
    private static final long serialVersionUID = 1L;

    /** Accion por fila (enlace subrayado). */
    public static final class Accion {
        final String texto;
        final Color color;
        final Runnable ejecutar;

        public Accion(String texto, Color color, Runnable ejecutar) {
            this.texto = texto;
            this.color = color;
            this.ejecutar = ejecutar;
        }
    }

    /** Proveedor de las acciones de cada fila. */
    public interface Acciones {
        List<Accion> de(int fila);
    }

    /** Indica si una celda se muestra en negrita roja (#C62828). */
    public interface Resaltado {
        boolean rojo(int fila, int columna);
    }

    private final DefaultTableModel modelo;
    private String mensajeVacio = "No se encontraron registros con los criterios indicados";
    private int columnaEstado = -1;
    private int columnaAcciones = -1;
    private int columnaCasilla = -1;
    private int columnaRadio = -1;
    private Acciones acciones;
    private Resaltado resaltado;
    private final PanelAcciones panelAcciones = new PanelAcciones();

    public Tabla(String... columnas) {
        modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return c == columnaCasilla;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == columnaCasilla ? Boolean.class : Object.class;
            }
        };
        setModel(modelo);
        setFont(Estilo.tabla());
        setRowHeight(30);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(Estilo.SELECCION);
        setSelectionForeground(Estilo.TEXTO);
        setBackground(Color.WHITE);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setDefaultRenderer(new Encabezado());
        getTableHeader().setPreferredSize(new Dimension(10, 30));
        setDefaultRenderer(Object.class, new Celda());

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Accion a = accionEn(e.getPoint());
                if (a != null) a.ejecutar.run();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(accionEn(e.getPoint()) != null
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public DefaultTableModel modelo() {
        return modelo;
    }

    public void limpiar() {
        modelo.setRowCount(0);
    }

    public void agregar(Object... fila) {
        modelo.addRow(fila);
    }

    public void mensajeVacio(String m) {
        mensajeVacio = m;
    }

    public void columnaEstado(int c) {
        columnaEstado = c;
    }

    public void columnaAcciones(int c, Acciones a) {
        columnaAcciones = c;
        acciones = a;
    }

    /** Columna de seleccion multiple con casillas. */
    public void columnaCasilla(int c) {
        columnaCasilla = c;
        getColumnModel().getColumn(c).setCellRenderer(new Casilla());
    }

    /** Columna de seleccion unica con boton de opcion. */
    public void columnaRadio(int c) {
        columnaRadio = c;
    }

    public void resaltado(Resaltado r) {
        resaltado = r;
    }

    public void anchos(int... w) {
        for (int i = 0; i < w.length && i < getColumnCount(); i++) {
            if (w[i] > 0) getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
    }

    /** Envuelve la tabla en un panel con borde y alto fijo. */
    public JScrollPane enPanel(int alto) {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createLineBorder(Estilo.LINEA_TABLA));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setPreferredSize(new Dimension(100, alto));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        return sp;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (getRowCount() == 0 && mensajeVacio != null) {
            Graphics2D g = (Graphics2D) g0.create();
            Componentes.suavizar(g);
            g.setFont(Estilo.fuente(Font.ITALIC, 12f));
            g.setColor(Estilo.APOYO);
            int w = g.getFontMetrics().stringWidth(mensajeVacio);
            g.drawString(mensajeVacio, Math.max(10, (getWidth() - w) / 2), 34);
            g.dispose();
        }
    }

    private Accion accionEn(Point p) {
        int fila = rowAtPoint(p);
        int col = columnAtPoint(p);
        if (fila < 0 || col != columnaAcciones || acciones == null) return null;
        Rectangle r = getCellRect(fila, col, false);
        panelAcciones.cargar(acciones.de(fila), false);
        panelAcciones.setBounds(0, 0, r.width, r.height);
        panelAcciones.doLayout();
        Component c = panelAcciones.getComponentAt(p.x - r.x, p.y - r.y);
        if (c instanceof JLabel) {
            int i = panelAcciones.indice((JLabel) c);
            return i >= 0 ? panelAcciones.actuales.get(i) : null;
        }
        return null;
    }

    // ------------------------------------------------------------ renderers

    private static final class Encabezado extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
            l.setBackground(Estilo.OSCURO);
            l.setForeground(Color.WHITE);
            l.setFont(Estilo.fuente(Font.BOLD, 11f));
            l.setBorder(new EmptyBorder(0, 7, 0, 7));
            l.setOpaque(true);
            return l;
        }
    }

    private static final javax.swing.border.Border LINEA =
            BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.LINEA_TABLA);

    private final class Celda extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final Componentes.EtiquetaEstado etiqueta = new Componentes.EtiquetaEstado();
        private final JPanel contEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 6));

        Celda() {
            contEstado.add(etiqueta);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            Color fondo = isRowSelected(r) ? Estilo.SELECCION : Color.WHITE;
            JComponent comp;
            if (c == columnaEstado && v != null) {
                etiqueta.estado(v.toString());
                contEstado.setBackground(fondo);
                comp = contEstado;
            } else if (c == columnaAcciones && acciones != null) {
                panelAcciones.cargar(acciones.de(r), true);
                panelAcciones.setBackground(fondo);
                comp = panelAcciones;
            } else {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
                if (c == columnaRadio) l.setText(isRowSelected(r) ? "◉" : "○");
                l.setBackground(fondo);
                l.setOpaque(true);
                boolean rojo = resaltado != null && resaltado.rojo(r, c);
                l.setForeground(rojo ? Estilo.ROJO : Estilo.TEXTO);
                l.setFont(rojo ? Estilo.fuente(Font.BOLD, 11.5f) : Estilo.tabla());
                l.setBorder(BorderFactory.createCompoundBorder(LINEA, new EmptyBorder(0, 7, 0, 7)));
                l.setHorizontalAlignment(c == columnaRadio ? SwingConstants.CENTER : SwingConstants.LEFT);
                return l;
            }
            comp.setBorder(LINEA);
            return comp;
        }
    }

    private final class Casilla implements TableCellRenderer {
        private final JLabel l = new JLabel();

        Casilla() {
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(Estilo.fuente(Font.PLAIN, 15f));
            l.setOpaque(true);
            l.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.LINEA_TABLA));
        }

        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            l.setText(Boolean.TRUE.equals(v) ? "☑" : "☐");
            l.setForeground(Boolean.TRUE.equals(v) ? Estilo.ROJO : Estilo.APOYO);
            l.setBackground(Boolean.TRUE.equals(v) ? Estilo.SELECCION : Color.WHITE);
            return l;
        }
    }

    /** Enlaces subrayados de una fila (A86400 para editar/activar; C62828 para eliminar/desactivar). */
    private static final class PanelAcciones extends JPanel {
        private static final long serialVersionUID = 1L;
        final List<Accion> actuales = new ArrayList<Accion>();
        private final List<JLabel> etiquetas = new ArrayList<JLabel>();

        PanelAcciones() {
            super(new FlowLayout(FlowLayout.LEFT, 8, 7));
            setOpaque(true);
        }

        void cargar(List<Accion> lista, boolean pintar) {
            removeAll();
            actuales.clear();
            etiquetas.clear();
            for (Accion a : lista) {
                JLabel l = new JLabel("<html><u>" + a.texto + "</u></html>");
                l.setFont(Estilo.fuente(Font.BOLD, 11f));
                l.setForeground(a.color);
                add(l);
                actuales.add(a);
                etiquetas.add(l);
            }
            if (!pintar) setBackground(Color.WHITE);
        }

        int indice(JLabel l) {
            return etiquetas.indexOf(l);
        }
    }

    /** Panel con titulo de seccion encima de una tabla. */
    public static JPanel conTitulo(String titulo, JComponent contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(Componentes.etiqueta(titulo, false), BorderLayout.NORTH);
        p.add(contenido, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
}
