package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Proyeccion;
import apicuba.negocio.ServicioProyecciones;
import apicuba.negocio.ValidacionException;

import javax.swing.JComboBox;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Pantalla S18. Registrar / Editar Proyeccion - CUS-09. Tarjeta de 560 px. */
public class S18Proyeccion extends Pantalla {
    private static final long serialVersionUID = 1L;

    private final Proyeccion proyeccion;
    /** A. Anio */
    private final JComboBox<Object> anio;
    /** B. Renglon Productivo */
    private final JComboBox<Object> renglon;
    /** C. Produccion Proyectada (t) */
    private final Componentes.CampoTexto produccion = new Componentes.CampoTexto("0.00", 10);
    /** D. Documento de Referencia (perfil TL-3) */
    private final Componentes.CampoTexto documento =
            new Componentes.CampoTexto("Ej. Programa de Desarrollo Apícola 2030", 120);
    /** E. Observaciones (perfil TL-1) */
    private final Componentes.AreaTexto observaciones = new Componentes.AreaTexto(300, 3);

    /** proyeccion == null abre el formulario vacio; si no, en modo edicion (Anio y Renglon en solo lectura). */
    public S18Proyeccion(Proyeccion proyeccion) {
        super(560, true, false, false);
        this.proyeccion = proyeccion;
        boolean edicion = proyeccion != null;
        List<Item> renglones = new ArrayList<Item>();
        try {
            renglones = CatalogoDAO.renglones();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        List<Integer> anios = ServicioProyecciones.aniosEditables();
        if (edicion && !anios.contains(proyeccion.anio)) anios.add(0, proyeccion.anio);
        anio = Componentes.combo("-- Seleccionar año --", anios);
        renglon = Componentes.combo("-- Seleccionar renglón --", renglones);

        titulo(edicion ? "Editar Proyección" : "Registrar Proyección");
        subtitulo("Meta de producción de un renglón para un año, en toneladas.");
        separar(16);
        agregar(Componentes.fila(Componentes.campo("Año", true, anio), Componentes.campo("Renglón Productivo", true,
                renglon)));
        separar(12);
        agregar(Componentes.campo("Producción Proyectada (t)", true, produccion));
        separar(12);
        agregar(Componentes.campo("Documento de Referencia", true, documento));
        separar(12);
        agregar(Componentes.campo("Observaciones", false, observaciones));
        separar(20);
        // F. Cancelar    G. Guardar
        Componentes.Boton cancelar = Componentes.secundario("Cancelar");
        Componentes.Boton guardar = Componentes.primario("Guardar");
        agregar(Componentes.botones(cancelar, guardar));

        if (edicion) {
            anio.setSelectedItem(proyeccion.anio);
            for (int i = 0; i < renglon.getItemCount(); i++) {
                Object o = renglon.getItemAt(i);
                if (o instanceof Item && ((Item) o).id == proyeccion.idRenglon) renglon.setSelectedIndex(i);
            }
            anio.setEnabled(false);
            renglon.setEnabled(false);
            produccion.setText(proyeccion.produccionT.toPlainString());
            documento.setText(proyeccion.documentoReferencia);
            observaciones.setText(proyeccion.observaciones);
        }
        cancelar.addActionListener(e -> Ventana.ir(new S17GestionProyecciones()));
        guardar.addActionListener(e -> guardar());
    }

    @Override
    public Component primerFoco() {
        return proyeccion == null ? anio : produccion;
    }

    /** Lineas 8 a 12 de CUS-09 (y curso alterno 5 al editar). */
    private void guardar() {
        try {
            String mensaje = ServicioProyecciones.guardar(proyeccion == null ? 0 : proyeccion.id,
                    Componentes.<Integer>elegido(anio), Componentes.<Item>elegido(renglon), produccion.getText(),
                    documento.getText(), observaciones.getText());
            Alerta.exito(this, mensaje);
            Ventana.ir(new S17GestionProyecciones());
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
