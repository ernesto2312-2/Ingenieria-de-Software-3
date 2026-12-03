package apicuba.vista;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridLayout;

/**
 * Base de los menus principales (S02, S10, S12 y S15): tarjeta de 880 px con
 * las opciones del rol en una rejilla y el pie de pagina centrado.
 */
abstract class Menu extends Pantalla {
    private static final long serialVersionUID = 1L;

    private final JPanel rejilla;

    protected Menu(String titulo, String subtitulo, int columnas) {
        super(880, true, false, true);
        titulo(titulo);
        subtitulo(subtitulo);
        separar(18);
        rejilla = new JPanel(new GridLayout(0, columnas, 14, 14));
        rejilla.setOpaque(false);
    }

    protected void opcion(String titulo, String descripcion, Runnable accion) {
        rejilla.add(new Componentes.OpcionMenu(titulo, descripcion, accion));
    }

    /** Se llama al final del constructor de cada menu. */
    protected void terminar() {
        rejilla.setMaximumSize(new Dimension(Integer.MAX_VALUE, rejilla.getPreferredSize().height));
        agregar(rejilla);
    }
}
