package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Proyeccion;
import apicuba.negocio.ServicioProyecciones;
import apicuba.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pantalla S17. Gestion de Proyecciones 2030 (listado) - CUS-09. Tarjeta de 840 px. */
public class S17GestionProyecciones extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** A. Renglon */
    private final JComboBox<Object> renglon;
    /** B. Anio */
    private final JComboBox<Object> anio = Componentes.combo("-- Todos --", ServicioProyecciones.aniosProyeccion());
    /** E. Tabla de proyecciones */
    private final Tabla tabla = new Tabla("Año", "Renglón", "Proyección (t)", "Documento de referencia", "Acciones");
    private List<Proyeccion> proyecciones = Collections.emptyList();

    public S17GestionProyecciones() {
        super(840, true, false, false);
        List<Item> renglones = new ArrayList<Item>();
        try {
            renglones = CatalogoDAO.renglones();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        renglon = Componentes.combo("-- Todos --", renglones);

        titulo("Gestión de Proyecciones 2030");
        subtitulo("Producción proyectada de cada renglón y año, que sirve de meta en los reportes comparativos.");
        separar(16);
        // C. Buscar    D. + Nueva Proyeccion
        Componentes.Boton buscar = Componentes.primario("Buscar");
        Componentes.Boton nueva = Componentes.primario("+ Nueva Proyección");
        agregar(filtros(new JComponent[] {Componentes.campo("Renglón", false, renglon),
            Componentes.campo("Año", false, anio)}, new double[] {1, 1}, buscar, nueva));
        separar(14);

        tabla.columnaAcciones(4, fila -> {
            final Proyeccion p = proyecciones.get(fila);
            List<Tabla.Accion> a = new ArrayList<Tabla.Accion>();
            // F. Editar y G. Eliminar: no aparecen en los anios anteriores al anio en curso
            if (ServicioProyecciones.editable(p)) {
                a.add(new Tabla.Accion("Editar", Estilo.MIEL, () -> Ventana.ir(new S18Proyeccion(p))));
                a.add(new Tabla.Accion("Eliminar", Estilo.ROJO, () -> eliminar(p)));
            }
            return a;
        });
        tabla.anchos(60, 90, 110, 330, 140);
        agregar(tabla.enPanel(300));
        separar(16);
        // H. Volver al Menu
        Componentes.Boton volver = Componentes.secundario("Volver al Menú");
        agregar(Componentes.botones(volver));

        buscar.addActionListener(e -> cargar());
        nueva.addActionListener(e -> Ventana.ir(new S18Proyeccion(null)));
        volver.addActionListener(e -> Ventana.ir(new S15MenuEspecialistaApicuba()));
        cargar();
    }

    @Override
    public Component primerFoco() {
        return renglon;
    }

    /** Lineas 2 a 4 de CUS-09: proyecciones ordenadas por anio y renglon. */
    private void cargar() {
        try {
            proyecciones = ServicioProyecciones.listar(Componentes.<Item>elegido(renglon),
                    Componentes.<Integer>elegido(anio));
            tabla.limpiar();
            for (Proyeccion p : proyecciones) {
                tabla.agregar(p.anio, p.renglon, Formato.t(p.produccionT), p.documentoReferencia, "");
            }
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }

    /** Curso alterno 6. */
    private void eliminar(Proyeccion p) {
        if (!Alerta.confirmar(this, "¿Desea eliminar la proyección de " + p.renglon + " para el año " + p.anio + "?")) {
            return;
        }
        try {
            ServicioProyecciones.eliminar(p);
            cargar();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
