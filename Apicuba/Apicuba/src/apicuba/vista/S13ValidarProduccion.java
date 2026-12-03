package apicuba.vista;

import apicuba.modelo.Consolidacion;
import apicuba.modelo.RegistroProduccion;
import apicuba.negocio.ServicioValidacion;
import apicuba.negocio.ValidacionException;
import apicuba.util.Formato;

import javax.swing.JLabel;
import javax.swing.JPasswordField;
import java.awt.Component;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Pantalla S13. Validar Informacion de Produccion - CUS-03. Tarjeta de 880 px.
 * Rechazar y Solicitar Correccion es el punto de extension "Datos inconsistentes" (CUS-05).
 */
public class S13ValidarProduccion extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** A. Consolidaciones pendientes (seleccion unica) */
    private final Tabla pendientes = new Tabla("", "Código", "Período", "Consolidada por", "Fecha", "Estado");
    /** B. Detalle de la consolidacion */
    private final Tabla detalle = new Tabla("Registro", "Productor", "Renglón", "Cantidad (kg)", "kg / colmena");
    private final JLabel totales = new JLabel(" ");
    /** C. Observaciones de la Validacion (perfil TL-1, hasta 500) */
    private final Componentes.AreaTexto observaciones = new Componentes.AreaTexto(500, 3);
    /** D. Contrasena para firmar */
    private final JPasswordField contrasena = Componentes.campoClave();
    /** F. Rechazar y Solicitar Correccion    G. Aprobar y Firmar */
    private final Componentes.Boton rechazar = Componentes.advertenciaSecundario("Rechazar y Solicitar Corrección");
    private final Componentes.Boton aprobar = Componentes.primario("Aprobar y Firmar");

    private List<Consolidacion> lista = Collections.emptyList();
    private List<RegistroProduccion> registros = Collections.emptyList();

    public S13ValidarProduccion() {
        super(880, true, false, false);
        titulo("Validar Información de Producción");
        subtitulo("Revise el detalle y apruebe con su firma, o rechace y solicite la corrección de los datos.");
        separar(16);

        pendientes.mensajeVacio("No hay consolidaciones pendientes de validación");
        pendientes.columnaRadio(0);
        pendientes.columnaEstado(5);
        pendientes.anchos(40, 130, 80, 150, 140, 170);
        agregar(Tabla.conTitulo("Consolidaciones pendientes *", pendientes.enPanel(130)));
        separar(14);

        detalle.mensajeVacio(null);
        detalle.setRowSelectionAllowed(false);
        detalle.anchos(120, 280, 90, 110, 110);
        // las filas que superan el umbral muestran el kg / colmena en negrita #C62828 (MV-7, MV-11 paso 2)
        detalle.resaltado((fila, col) -> col == 4 && fila < registros.size() && registros.get(fila).superaUmbral());
        agregar(Tabla.conTitulo("Detalle de la consolidación", detalle.enPanel(170)));
        separar(6);
        totales.setFont(Estilo.fuente(Font.BOLD, 12f));
        totales.setForeground(Estilo.OSCURO);
        agregar(totales);
        separar(14);

        agregar(Componentes.campo("Observaciones de la Validación", false, observaciones));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Contraseña para firmar", true, contrasena), new JLabel()));
        separar(20);
        // E. Volver
        Componentes.Boton volver = Componentes.secundario("Volver");
        agregar(Componentes.botones(volver, rechazar, aprobar));

        pendientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarDetalle();
        });
        volver.addActionListener(e -> Ventana.ir(new S12MenuEspecialistaCiapi()));
        rechazar.addActionListener(e -> rechazar());
        aprobar.addActionListener(e -> aprobar());
        cargar();
    }

    @Override
    public Component primerFoco() {
        return pendientes;
    }

    /** Linea 2: consolidaciones Pendientes de Validacion, de la mas antigua a la mas reciente; selecciona la primera. */
    private void cargar() {
        try {
            lista = ServicioValidacion.pendientes();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        pendientes.limpiar();
        for (Consolidacion c : lista) {
            pendientes.agregar("", c.codigo, Formato.periodo(c.mes, c.anio), c.usuarioConsolida,
                    Formato.fechaHora(c.fecha), c.estado);
        }
        // curso alterno 6: sin consolidaciones pendientes, F y G deshabilitados
        rechazar.setEnabled(!lista.isEmpty());
        aprobar.setEnabled(!lista.isEmpty());
        if (!lista.isEmpty()) pendientes.setRowSelectionInterval(0, 0);
        else cargarDetalle();
    }

    private Consolidacion seleccionada() {
        int f = pendientes.getSelectedRow();
        return f < 0 || f >= lista.size() ? null : lista.get(f);
    }

    /** Linea 4: registros de la consolidacion con su rendimiento y los totales por renglon. */
    private void cargarDetalle() {
        pendientes.repaint();
        detalle.limpiar();
        Consolidacion c = seleccionada();
        if (c == null) {
            registros = Collections.emptyList();
            totales.setText(" ");
            return;
        }
        try {
            registros = ServicioValidacion.registros(c);
            for (RegistroProduccion r : registros) {
                detalle.agregar(r.codigo, r.registroApicola + " · " + r.productor, r.renglon, Formato.kg(r.cantidadKg),
                        Formato.kg(r.rendimiento().setScale(1, RoundingMode.HALF_UP)));
            }
            StringBuilder t = new StringBuilder("Totales por renglón:  ");
            boolean primero = true;
            for (Map.Entry<String, BigDecimal> e : ServicioValidacion.totales(registros).entrySet()) {
                if (!primero) t.append("   ·   ");
                t.append(e.getKey()).append(" ").append(Formato.kg(e.getValue())).append(" kg (")
                        .append(Formato.t(Formato.aToneladas(e.getValue()))).append(" t)");
                primero = false;
            }
            totales.setText(t.toString());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }

    /** Curso alterno 1: punto de extension "Datos inconsistentes" -> CUS-05 (S14). */
    private void rechazar() {
        Consolidacion c = seleccionada();
        if (c == null) {
            Alerta.advertencia(this, ServicioValidacion.SIN_SELECCION);
            return;
        }
        Ventana.ir(new S14SolicitarCorreccion(c));
    }

    /** Lineas 5 a 12 de CUS-03. */
    private void aprobar() {
        Consolidacion c = seleccionada();
        try {
            String confirmacion = ServicioValidacion.prepararFirma(c, observaciones.getText(),
                    new String(contrasena.getPassword()));
            // 9. Aceptar / Cancelar (curso alterno 5: permanece con los datos escritos)
            if (!Alerta.confirmar(this, confirmacion)) return;
            ServicioValidacion.firmar(c, observaciones.getText());
            Alerta.exito(this, "Se validó y firmó exitosamente la consolidación " + c.codigo);
            observaciones.setText("");
            contrasena.setText("");
            cargar();
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
            if (e.cerrarSesion) {
                // tercer fallo consecutivo: misma regla de bloqueo de CUS-06
                Alerta.advertencia(this, apicuba.negocio.ServicioAutenticacion.BLOQUEADA);
                Ventana.cerrarSesion();
            }
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
