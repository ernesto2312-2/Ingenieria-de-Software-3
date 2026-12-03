package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.RegistroProduccion;
import apicuba.negocio.ServicioRegistro;
import apicuba.negocio.ValidacionException;
import apicuba.negocio.Validaciones;
import apicuba.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import java.awt.Component;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Pantalla S07. Registros de Produccion (listado) - CUS-01. Tarjeta de 900 px.
 * Abierta desde S10 o S12 funciona en modo consulta: oculta + Nuevo Registro (E) y Corregir (G).
 */
public class S07RegistrosProduccion extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** Menu que abrio la pantalla (a el regresa Volver al Menu). */
    public enum Origen { INFORMATICA, RESPONSABLE, CIAPI }

    private final Origen origen;
    private final boolean consulta;
    /** A. Periodo (mes y anio) */
    private final JComboBox<Object> mes;
    private final JComboBox<Object> anio;
    /** B. Renglon */
    private final JComboBox<Object> renglon;
    /** C. Estado */
    private final JComboBox<Object> estado = Componentes.combo("-- Todos --", Arrays.asList(
            ServicioRegistro.REGISTRADO, ServicioRegistro.CONSOLIDADO, ServicioRegistro.EN_CORRECCION,
            ServicioRegistro.VALIDADO));
    /** F. Tabla de registros */
    private final Tabla tabla = new Tabla("Código", "Productor", "Renglón", "Período", "Cantidad (kg)", "Estado",
            "Acciones");
    private List<RegistroProduccion> registros = Collections.emptyList();

    public S07RegistrosProduccion(Origen origen) {
        super(900, true, false, false);
        this.origen = origen;
        this.consulta = origen != Origen.INFORMATICA;
        List<Item> renglones = new ArrayList<Item>();
        try {
            renglones = CatalogoDAO.renglones();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        renglon = Componentes.combo("-- Todos --", renglones);
        mes = Componentes.combo("-- Mes --", Arrays.asList(Formato.MESES));
        List<Integer> anios = new ArrayList<Integer>();
        LocalDate hoy = LocalDate.now();
        for (int a = Validaciones.PRIMER_ANIO; a <= hoy.getYear(); a++) anios.add(a);
        anio = Componentes.combo("-- Año --", anios);
        // valor inicial: el mes en curso
        mes.setSelectedIndex(hoy.getMonthValue());
        anio.setSelectedItem(hoy.getYear());

        titulo(consulta ? "Registros de Producción (consulta)" : "Registros de Producción");
        subtitulo(consulta ? "Entregas registradas de todos los productores."
                : "Datos de producción entregados por los productores (miel, cera y propóleo).");
        separar(16);
        // D. Buscar    E. + Nuevo Registro
        Componentes.Boton btnBuscar = Componentes.primario("Buscar");
        Componentes.Boton nuevo = Componentes.primario("+ Nuevo Registro");
        JComponent periodo = Componentes.campo("Período", true, Componentes.fila(mes, anio));
        if (consulta) {
            agregar(filtros(new JComponent[] {periodo, Componentes.campo("Renglón", false, renglon),
                Componentes.campo("Estado", false, estado)}, new double[] {1.6, 1, 1}, btnBuscar));
        } else {
            agregar(filtros(new JComponent[] {periodo, Componentes.campo("Renglón", false, renglon),
                Componentes.campo("Estado", false, estado)}, new double[] {1.6, 1, 1}, btnBuscar, nuevo));
        }
        separar(14);

        tabla.columnaEstado(5);
        tabla.columnaAcciones(6, fila -> {
            final RegistroProduccion r = registros.get(fila);
            List<Tabla.Accion> a = new ArrayList<Tabla.Accion>();
            // G. Corregir: solo Registrado o En Correccion, y no en modo consulta
            if (!consulta && (ServicioRegistro.REGISTRADO.equals(r.estado)
                    || ServicioRegistro.EN_CORRECCION.equals(r.estado))) {
                a.add(new Tabla.Accion("Corregir", Estilo.MIEL, () -> Ventana.ir(new S08RegistrarProduccion(r))));
            }
            // H. Acuse
            a.add(new Tabla.Accion("Acuse", Estilo.MIEL, () -> Ventana.ir(new S09AcuseRecibo(r.id, origen))));
            return a;
        });
        tabla.anchos(110, 250, 75, 70, 95, 105, 120);
        agregar(tabla.enPanel(330));
        separar(16);
        // I. Volver al Menu
        Componentes.Boton volver = Componentes.secundario("Volver al Menú");
        agregar(Componentes.botones(volver));

        btnBuscar.addActionListener(e -> buscar());
        nuevo.addActionListener(e -> Ventana.ir(new S08RegistrarProduccion(null)));
        volver.addActionListener(e -> volverAlMenu());
        buscar();
    }

    @Override
    public Component primerFoco() {
        return mes;
    }

    /** D. Aplica los filtros A, B y C; los registros se ordenan por codigo descendente. */
    private void buscar() {
        try {
            Integer m = mes.getSelectedIndex() > 0 ? mes.getSelectedIndex() : null;
            Integer a = Componentes.elegido(anio);
            registros = ServicioRegistro.listar(m, a, Componentes.<Item>elegido(renglon),
                    Componentes.<String>elegido(estado));
            tabla.limpiar();
            for (RegistroProduccion r : registros) {
                tabla.agregar(r.codigo, r.registroApicola + " · " + r.productor, r.renglon,
                        Formato.periodo(r.mes, r.anio), Formato.kg(r.cantidadKg), r.estado, "");
            }
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }

    private void volverAlMenu() {
        if (origen == Origen.RESPONSABLE) Ventana.ir(new S10MenuResponsable());
        else if (origen == Origen.CIAPI) Ventana.ir(new S12MenuEspecialistaCiapi());
        else Ventana.ir(new S02MenuInformatica());
    }
}
