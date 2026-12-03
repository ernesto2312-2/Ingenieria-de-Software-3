package apicuba.vista;

import apicuba.modelo.Consolidacion;
import apicuba.modelo.Item;
import apicuba.modelo.RegistroProduccion;
import apicuba.negocio.ServicioValidacion;
import apicuba.negocio.ValidacionException;
import apicuba.util.Formato;

import javax.swing.JComboBox;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pantalla S14. Solicitar Correccion de Datos - CUS-05 (extiende a CUS-03).
 * Pantalla de advertencia: tarjeta de 640 px con el borde superior y el titulo en #C62828.
 */
public class S14SolicitarCorreccion extends Pantalla {
    private static final long serialVersionUID = 1L;

    private final Consolidacion consolidacion;
    /** B. Registros con datos inconsistentes (seleccion multiple) */
    private final Tabla tabla = new Tabla("", "Registro", "Productor", "Renglón", "Cantidad (kg)");
    /** C. Motivo */
    private final JComboBox<Object> motivo;
    /** D. Descripcion del Error (perfil TL-2) */
    private final Componentes.AreaTexto descripcion = new Componentes.AreaTexto(500, 4);
    private List<RegistroProduccion> registros = Collections.emptyList();

    public S14SolicitarCorreccion(Consolidacion consolidacion) {
        super(640, true, true, false);
        this.consolidacion = consolidacion;
        List<Item> motivos = new ArrayList<Item>();
        try {
            registros = ServicioValidacion.registros(consolidacion);
            motivos = ServicioValidacion.motivos();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        motivo = Componentes.combo("-- Seleccionar motivo --", motivos);

        tituloAdvertencia("Solicitar Corrección de Datos");
        subtitulo("La consolidación se devolverá a la UEB con los registros señalados.");
        separar(16);
        // A. Consolidacion (solo lectura)
        Componentes.CampoTexto cons = new Componentes.CampoTexto(null, 0);
        cons.setText(consolidacion.codigo + " · Período " + Formato.periodo(consolidacion.mes, consolidacion.anio));
        cons.soloLectura(true);
        agregar(Componentes.campo("Consolidación", false, cons));
        separar(12);

        tabla.columnaCasilla(0);
        tabla.mensajeVacio(null);
        tabla.setRowSelectionAllowed(false);
        tabla.anchos(40, 120, 230, 80, 100);
        for (RegistroProduccion r : registros) {
            tabla.agregar(Boolean.FALSE, r.codigo, r.registroApicola + " · " + r.productor, r.renglon,
                    Formato.kg(r.cantidadKg));
        }
        agregar(Tabla.conTitulo("Registros con datos inconsistentes *", tabla.enPanel(170)));
        separar(12);
        agregar(Componentes.campo("Motivo", true, motivo));
        separar(12);
        agregar(Componentes.campo("Descripción del Error", true, descripcion));
        separar(20);
        // E. Cancelar    F. Enviar Solicitud de Correccion
        Componentes.Boton cancelar = Componentes.secundario("Cancelar");
        Componentes.Boton enviar = Componentes.advertencia("Enviar Solicitud de Corrección");
        agregar(Componentes.botones(cancelar, enviar));

        cancelar.addActionListener(e -> Ventana.ir(new S13ValidarProduccion()));
        enviar.addActionListener(e -> enviar());
    }

    @Override
    public Component primerFoco() {
        return tabla;
    }

    /** Lineas 2 a 8 de CUS-05. */
    private void enviar() {
        if (tabla.isEditing()) tabla.getCellEditor().stopCellEditing();
        List<RegistroProduccion> marcados = new ArrayList<RegistroProduccion>();
        for (int i = 0; i < registros.size(); i++) {
            if (Boolean.TRUE.equals(tabla.getValueAt(i, 0))) marcados.add(registros.get(i));
        }
        try {
            ServicioValidacion.solicitarCorreccion(consolidacion, marcados, Componentes.<Item>elegido(motivo),
                    descripcion.getText());
            Alerta.exito(this, "Se envió la solicitud de corrección de la consolidación " + consolidacion.codigo
                    + " a la UEB");
            Ventana.ir(new S13ValidarProduccion());
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
