package apicuba.vista;

import apicuba.util.Texto;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;

/** Componentes visuales de la guia de estilo (seccion 2.1). */
public final class Componentes {

    private Componentes() { }

    static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // ------------------------------------------------------------ botones

    /** Boton con esquinas de 5 px: primario, secundario o de advertencia. */
    public static class Boton extends JButton {
        private static final long serialVersionUID = 1L;
        private Color fondo;
        private Color texto;
        private Color borde;

        public Boton(String t, Color fondo, Color texto, Color borde) {
            super(t);
            this.fondo = fondo;
            this.texto = texto;
            this.borde = borde;
            setFont(Estilo.fuente(Font.BOLD, 12.5f));
            setForeground(texto);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            suavizar(g);
            boolean activo = isEnabled();
            Color f = activo ? fondo : Estilo.DESHABILITADO;
            if (activo && getModel().isPressed()) f = f.darker();
            g.setColor(f);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (borde != null && activo) {
                g.setColor(borde);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            if (isFocusOwner()) {
                g.setColor(new Color(0, 0, 0, 70));
                g.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 8, 8);
            }
            g.dispose();
            setForeground(activo ? texto : Estilo.TEXTO_DESHABILITADO);
            super.paintComponent(g0);
        }
    }

    public static Boton primario(String t) {
        return new Boton(t, Estilo.MIEL, Color.WHITE, null);
    }

    public static Boton secundario(String t) {
        return new Boton(t, Estilo.SECUNDARIO, Estilo.TEXTO_SECUNDARIO, null);
    }

    public static Boton advertencia(String t) {
        return new Boton(t, Estilo.ROJO, Color.WHITE, null);
    }

    /** Acceso secundario de advertencia (fondo #FDECEC, borde #F3B3B3, texto #C62828). */
    public static Boton advertenciaSecundario(String t) {
        return new Boton(t, Estilo.ROJO_CLARO, Estilo.ROJO, Estilo.ROJO_BORDE);
    }

    // ------------------------------------------------------------ tarjeta

    /** Tarjeta blanca con borde superior de 7 px, esquinas de 10 px y sombra suave. */
    public static class Tarjeta extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int ancho;
        private final Color colorBorde;

        public Tarjeta(int ancho, boolean advertencia) {
            this.ancho = ancho;
            this.colorBorde = advertencia ? Estilo.ROJO : Estilo.MIEL;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(26 + 7, 30, 26, 30));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(ancho, d.height);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            suavizar(g);
            int w = getWidth(), h = getHeight();
            for (int i = 4; i >= 1; i--) {
                g.setColor(new Color(59, 42, 20, 6 * (5 - i)));
                g.fillRoundRect(i, i + 2, w - 2 * i, h - 2 * i, 20, 20);
            }
            g.setColor(colorBorde);
            g.fillRoundRect(0, 0, w - 4, h - 4, 20, 20);
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 7, w - 4, h - 11, 20, 20);
            g.fillRect(0, 7, w - 4, 12);
            g.dispose();
        }
    }

    // ------------------------------------------------------------ logotipo

    /** Logotipo: rectangulo #A86400, borde blanco de 1,5 px y el texto APICUBA. */
    public static class Logo extends JComponent {
        private static final long serialVersionUID = 1L;
        private final float tam;
        private final int relleno;

        public Logo(float tam, int relleno) {
            this.tam = tam;
            this.relleno = relleno;
            setFont(Estilo.fuente(Font.BOLD, tam));
            int w = getFontMetrics(getFont()).stringWidth("APICUBA") + 6 + relleno * 2;
            int h = getFontMetrics(getFont()).getHeight() + (int) (tam * 0.5f);
            setPreferredSize(new Dimension(w, h));
            setMaximumSize(getPreferredSize());
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            suavizar(g);
            g.setColor(Estilo.MIEL);
            g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            g.setFont(getFont());
            int x = relleno + 3;
            int y = (getHeight() + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2;
            String s = "APICUBA";
            for (int i = 0; i < s.length(); i++) {
                String c = s.substring(i, i + 1);
                g.drawString(c, x, y);
                x += g.getFontMetrics().stringWidth(c) + 1;
            }
            g.dispose();
        }
    }

    // ------------------------------------------------------------ etiquetas

    public static JLabel titulo(String t, boolean advertencia) {
        JLabel l = new JLabel(t);
        l.setFont(Estilo.titulo());
        l.setForeground(advertencia ? Estilo.ROJO : Estilo.OSCURO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel apoyo(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Estilo.apoyo());
        l.setForeground(Estilo.APOYO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Etiqueta de campo; los obligatorios llevan un asterisco al final. */
    public static JLabel etiqueta(String t, boolean obligatorio) {
        JLabel l = new JLabel(t + (obligatorio ? " *" : ""));
        l.setFont(Estilo.etiqueta());
        l.setForeground(Estilo.ETIQUETA);
        l.setBorder(new EmptyBorder(0, 0, 4, 0));
        return l;
    }

    public static JLabel texto(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Estilo.normal());
        l.setForeground(Estilo.TEXTO);
        return l;
    }

    /** Etiqueta de estado con su color (Registrado, Validado, En Correccion...). */
    public static class EtiquetaEstado extends JLabel {
        private static final long serialVersionUID = 1L;

        public EtiquetaEstado() {
            setFont(Estilo.fuente(Font.BOLD, 10f));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(2, 7, 2, 7));
            setOpaque(false);
        }

        public void estado(String e) {
            setText(e);
            setForeground(Estilo.coloresEstado(e)[1]);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            suavizar(g);
            g.setColor(Estilo.coloresEstado(getText())[0]);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    // ------------------------------------------------------------ campos

    static final Border BORDE_CAMPO = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Estilo.BORDE_CAMPO, 1), new EmptyBorder(8, 10, 8, 10));

    /** Filtro de documento: longitud maxima, caracteres aceptados y saltos de linea. */
    public static class Limite extends DocumentFilter {
        private final int max;
        private final Pattern aceptados;
        private final boolean multilinea;

        public Limite(int max, Pattern aceptados, boolean multilinea) {
            this.max = max;
            this.aceptados = aceptados;
            this.multilinea = multilinea;
        }

        private String depurar(String s) {
            if (s == null) return "";
            if (!multilinea) s = s.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ');
            if (aceptados == null) return s;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < s.length(); i++) {
                String c = s.substring(i, i + 1);
                if (aceptados.matcher(c).matches()) sb.append(c);
            }
            return sb.toString();
        }

        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
            replace(fb, off, 0, s, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
            String t = depurar(s);
            int disponible = max - (fb.getDocument().getLength() - len);
            if (disponible <= 0) t = "";
            else if (t.length() > disponible) t = t.substring(0, disponible);
            super.replace(fb, off, len, t, a);
        }
    }

    public static void limitar(JTextComponent c, int max, Pattern aceptados, boolean multilinea) {
        ((AbstractDocument) c.getDocument()).setDocumentFilter(new Limite(max, aceptados, multilinea));
    }

    /** Campo de texto con borde #E2C99A, fondo #FFFDF8 y texto de ejemplo. */
    public static class CampoTexto extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String ejemplo;

        public CampoTexto(String ejemplo, int max) {
            this.ejemplo = ejemplo;
            setFont(Estilo.normal());
            setForeground(Estilo.TEXTO);
            setBackground(Estilo.FONDO_CAMPO);
            setBorder(BORDE_CAMPO);
            if (max > 0) limitar(this, max, null, false);
        }

        /** Campo de solo lectura: fondo #EEEEEE, texto #555555 y sin foco. */
        public void soloLectura(boolean b) {
            setEditable(!b);
            setFocusable(!b);
            setBackground(b ? Estilo.SOLO_LECTURA : Estilo.FONDO_CAMPO);
            setForeground(b ? Estilo.APOYO : Estilo.TEXTO);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (getText().isEmpty() && ejemplo != null && isEditable()) {
                Graphics2D g = (Graphics2D) g0.create();
                suavizar(g);
                g.setColor(Estilo.PLACEHOLDER);
                g.setFont(getFont());
                Insets in = getInsets();
                g.drawString(ejemplo, in.left, in.top + g.getFontMetrics().getAscent());
                g.dispose();
            }
        }
    }

    public static JPasswordField campoClave() {
        JPasswordField p = new JPasswordField();
        p.setFont(Estilo.normal());
        p.setBackground(Estilo.FONDO_CAMPO);
        p.setBorder(BORDE_CAMPO);
        return p;
    }

    /** Campo multilinea con contador "n / maximo" (perfiles TL-1 y TL-2). */
    public static class AreaTexto extends JPanel {
        private static final long serialVersionUID = 1L;
        public final JTextArea area = new JTextArea(3, 20);
        private final JLabel contador = new JLabel();
        private final int max;

        public AreaTexto(int max, int filas) {
            super(new BorderLayout(0, 2));
            this.max = max;
            setOpaque(false);
            area.setRows(filas);
            area.setFont(Estilo.normal());
            area.setForeground(Estilo.TEXTO);
            area.setBackground(Estilo.FONDO_CAMPO);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setBorder(new EmptyBorder(7, 9, 7, 9));
            limitar(area, max, null, true);
            JScrollPane sp = new JScrollPane(area);
            sp.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_CAMPO, 1));
            add(sp, BorderLayout.CENTER);
            contador.setFont(Estilo.fuente(Font.PLAIN, 10f));
            contador.setForeground(Estilo.APOYO);
            contador.setHorizontalAlignment(SwingConstants.RIGHT);
            add(contador, BorderLayout.SOUTH);
            area.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { contar(); }
                public void removeUpdate(DocumentEvent e) { contar(); }
                public void changedUpdate(DocumentEvent e) { contar(); }
            });
            // Tab recorre los campos en lugar de insertar una tabulacion
            area.setFocusTraversalKeys(java.awt.KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
            area.setFocusTraversalKeys(java.awt.KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
            contar();
        }

        private void contar() {
            contador.setText(Texto.longitud(area.getText()) + " / " + max);
        }

        public String getText() {
            return area.getText();
        }

        public void setText(String t) {
            area.setText(t == null ? "" : t);
        }
    }

    /** Lista desplegable con el valor "-- Seleccionar ... --" mientras no se elija nada (valor null). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> JComboBox<Object> combo(String vacio, List<T> valores) {
        JComboBox<Object> c = new JComboBox<Object>();
        if (vacio != null) c.addItem(new Vacio(vacio));
        for (T v : valores) c.addItem(v);
        c.setFont(Estilo.normal());
        c.setBackground(Estilo.FONDO_CAMPO);
        final ListCellRenderer base = new DefaultListCellRenderer();
        c.setRenderer(new ListCellRenderer<Object>() {
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel,
                                                          boolean foco) {
                JLabel l = (JLabel) base.getListCellRendererComponent(list, value, index, sel, foco);
                l.setBorder(new EmptyBorder(5, 8, 5, 8));
                if (value instanceof Vacio && !sel) l.setForeground(Estilo.PLACEHOLDER);
                return l;
            }
        });
        return c;
    }

    /** Valor de la lista que representa "sin seleccion" o "todos". */
    public static final class Vacio {
        private final String texto;

        Vacio(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    /** Valor elegido de la lista; null si esta en "-- Seleccionar --" o "-- Todos --". */
    @SuppressWarnings("unchecked")
    public static <T> T elegido(JComboBox<Object> c) {
        Object o = c.getSelectedItem();
        return (o == null || o instanceof Vacio) ? null : (T) o;
    }

    // ------------------------------------------------------------ disposicion

    /** Bloque etiqueta + campo, con la etiqueta encima del campo. */
    public static JPanel campo(String etiqueta, boolean obligatorio, JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(etiqueta(etiqueta, obligatorio), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /** Fila con varios bloques del mismo ancho. */
    public static JPanel fila(JComponent... bloques) {
        JPanel p = new JPanel(new GridLayout(1, bloques.length, 14, 0));
        p.setOpaque(false);
        for (JComponent b : bloques) p.add(b);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /** Fila de botones alineada a la derecha. */
    public static JPanel botones(JComponent... bs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        for (JComponent b : bs) p.add(b);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    public static Component espacio(int alto) {
        Component c = Box.createVerticalStrut(alto);
        ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // ------------------------------------------------------------ menus

    /** Opcion de menu: tarjeta blanca con borde #A86400; toda la tarjeta es el area de clic. */
    public static class OpcionMenu extends JPanel {
        private static final long serialVersionUID = 1L;
        private boolean encima;

        public OpcionMenu(String titulo, String descripcion, final Runnable accion) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
            JLabel t = new JLabel(titulo);
            t.setFont(Estilo.fuente(Font.BOLD, 13f));
            t.setForeground(Estilo.OSCURO);
            JLabel d = new JLabel("<html>" + descripcion + "</html>");
            d.setFont(Estilo.apoyo());
            d.setForeground(Estilo.APOYO);
            add(t);
            add(Box.createVerticalStrut(6));
            add(d);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    accion.run();
                }

                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            suavizar(g);
            g.setColor(encima ? Estilo.FONDO_CAMPO : Color.WHITE);
            g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            g.setColor(Estilo.MIEL);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            g.dispose();
        }
    }

    /** Franja de aviso #FDECEC con texto #C62828 (aviso de correccion de S10). */
    public static JLabel franjaAviso(String texto) {
        JLabel l = new JLabel("<html>" + texto + "</html>") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                suavizar(g);
                g.setColor(Estilo.ROJO_CLARO);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g.setColor(Estilo.ROJO_BORDE);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g.dispose();
                super.paintComponent(g0);
            }
        };
        l.setFont(Estilo.fuente(Font.BOLD, 12f));
        l.setForeground(Estilo.ROJO);
        l.setBorder(new EmptyBorder(9, 12, 9, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, l.getPreferredSize().height + 4));
        return l;
    }
}
