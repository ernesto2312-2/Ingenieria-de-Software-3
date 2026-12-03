package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Productor;
import apicuba.negocio.ServicioProductores;
import apicuba.negocio.ValidacionException;
import apicuba.util.Formato;
import apicuba.util.Texto;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pantalla S05. Gestion de Productores (listado) - CUS-08. Tarjeta de 860 px. */
public class S05GestionProductores extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** A. Buscar Productor (perfil TL-4) */
    private final Componentes.CampoTexto buscar = new Componentes.CampoTexto("Nombre, carné o registro", 0);
    /** B. Municipio */
    private final JComboBox<Object> municipio;
    /** E. Tabla de productores */
    private final Tabla tabla = new Tabla("Registro", "Nombre y Apellidos", "Municipio", "Colmenas", "Estado",
            "Acciones");
    private List<Productor> productores = Collections.emptyList();

    public S05GestionProductores() {
        super(860, true, false, false);
        List<Item> municipios = new ArrayList<Item>();
        try {
            municipios = CatalogoDAO.municipios();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        municipio = Componentes.combo("-- Todos --", municipios);
        Componentes.limitar(buscar, 80, Texto.CARACTER_TL4, false);

        titulo("Gestión de Productores");
        subtitulo("Catálogo de los productores apícolas que entregan su producción a la UEB.");
        separar(16);
        // C. Buscar    D. + Nuevo Productor
        Componentes.Boton btnBuscar = Componentes.primario("Buscar");
        Componentes.Boton nuevo = Componentes.primario("+ Nuevo Productor");
        agregar(filtros(new JComponent[] {
            Componentes.campo("Buscar Productor", false, buscar), Componentes.campo("Municipio", false, municipio)},
            new double[] {1.4, 1}, btnBuscar, nuevo));
        separar(14);

        tabla.columnaEstado(4);
        tabla.columnaAcciones(5, fila -> {
            final Productor p = productores.get(fila);
            List<Tabla.Accion> a = new ArrayList<Tabla.Accion>();
            // F. Editar
            a.add(new Tabla.Accion("Editar", Estilo.MIEL, () -> Ventana.ir(new S06Productor(p))));
            // G. Dar de baja / Reactivar
            if ("Activo".equals(p.estado)) a.add(new Tabla.Accion("Dar de baja", Estilo.ROJO, () -> darDeBaja(p)));
            else a.add(new Tabla.Accion("Reactivar", Estilo.MIEL, () -> reactivar(p)));
            return a;
        });
        tabla.anchos(95, 230, 150, 70, 80, 150);
        agregar(tabla.enPanel(330));
        separar(16);
        // H. Volver al Menu
        Componentes.Boton volver = Componentes.secundario("Volver al Menú");
        agregar(Componentes.botones(volver));

        btnBuscar.addActionListener(e -> cargar());
        nuevo.addActionListener(e -> Ventana.ir(new S06Productor(null)));
        volver.addActionListener(e -> Ventana.ir(new S02MenuInformatica()));
        cargar();
    }

    @Override
    public Component primerFoco() {
        return buscar;
    }

    /** Lineas 2 a 4 de CUS-08. */
    private void cargar() {
        try {
            productores = ServicioProductores.listar(buscar.getText(), Componentes.<Item>elegido(municipio));
            tabla.limpiar();
            for (Productor p : productores) {
                tabla.agregar(p.registroApicola, p.nombreApellidos, p.municipio, Formato.entero(p.cantidadColmenas),
                        p.estado, "");
            }
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }

    /** Curso alterno 6: baja con registros pendientes o con confirmacion. */
    private void darDeBaja(Productor p) {
        try {
            ServicioProductores.comprobarBaja(p);
            if (!Alerta.confirmar(this, "¿Desea dar de baja al productor " + p.nombreApellidos
                    + "? No se podrán registrar nuevas entregas suyas.")) return;
            ServicioProductores.darDeBaja(p);
            cargar();
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }

    private void reactivar(Productor p) {
        try {
            ServicioProductores.reactivar(p);
            cargar();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
