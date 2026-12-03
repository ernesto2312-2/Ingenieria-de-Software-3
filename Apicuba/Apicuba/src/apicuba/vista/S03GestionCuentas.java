package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Usuario;
import apicuba.negocio.ServicioCuentas;
import apicuba.negocio.ValidacionException;
import apicuba.util.Texto;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pantalla S03. Gestion de Cuentas de Usuario (listado) - CUS-07. Tarjeta de 840 px. */
public class S03GestionCuentas extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** A. Buscar Usuario (perfil TL-4) */
    private final Componentes.CampoTexto buscar = new Componentes.CampoTexto("Usuario o nombre", 0);
    /** B. Rol */
    private final JComboBox<Object> rol;
    /** E. Tabla de cuentas */
    private final Tabla tabla = new Tabla("Usuario", "Nombre y Apellidos", "Rol", "Estado", "Acciones");
    private List<Usuario> cuentas = Collections.emptyList();

    public S03GestionCuentas() {
        super(840, true, false, false);
        List<Item> roles = new ArrayList<Item>();
        try {
            roles = CatalogoDAO.roles();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        rol = Componentes.combo("-- Todos --", roles);
        Componentes.limitar(buscar, 80, Texto.CARACTER_TL4, false);

        titulo("Gestión de Cuentas de Usuario");
        subtitulo("Cuentas de acceso del personal de la UEB y de los especialistas del CIAPI/UPR y de Apicuba.");
        separar(16);
        // C. Buscar    D. + Nueva Cuenta
        Componentes.Boton btnBuscar = Componentes.primario("Buscar");
        Componentes.Boton nueva = Componentes.primario("+ Nueva Cuenta");
        agregar(filtros(new JComponent[] {
            Componentes.campo("Buscar Usuario", false, buscar), Componentes.campo("Rol", false, rol)},
            new double[] {1.4, 1}, btnBuscar, nueva));
        separar(14);

        tabla.columnaEstado(3);
        tabla.columnaAcciones(4, fila -> {
            final Usuario u = cuentas.get(fila);
            List<Tabla.Accion> a = new ArrayList<Tabla.Accion>();
            // F. Editar
            a.add(new Tabla.Accion("Editar", Estilo.MIEL, () -> Ventana.ir(new S04Cuenta(u))));
            // G. Desactivar / Activar
            if ("Activo".equals(u.estado)) a.add(new Tabla.Accion("Desactivar", Estilo.ROJO, () -> desactivar(u)));
            else a.add(new Tabla.Accion("Activar", Estilo.MIEL, () -> activar(u)));
            return a;
        });
        tabla.anchos(150, 230, 170, 90, 150);
        agregar(tabla.enPanel(330));
        separar(16);
        // H. Volver al Menu
        Componentes.Boton volver = Componentes.secundario("Volver al Menú");
        agregar(Componentes.botones(volver));

        btnBuscar.addActionListener(e -> cargar());
        nueva.addActionListener(e -> Ventana.ir(new S04Cuenta(null)));
        volver.addActionListener(e -> Ventana.ir(new S02MenuInformatica()));
        cargar();
    }

    @Override
    public Component primerFoco() {
        return buscar;
    }

    /** Lineas 2 a 4 de CUS-07: carga las cuentas ordenadas por nombre de usuario y aplica los filtros. */
    private void cargar() {
        try {
            cuentas = ServicioCuentas.listar(buscar.getText(), Componentes.<Item>elegido(rol));
            tabla.limpiar();
            for (Usuario u : cuentas) tabla.agregar(u.nombreUsuario, u.nombreApellidos, u.rol, u.estado, "");
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }

    /** Curso alterno 9 y 10. */
    private void desactivar(Usuario u) {
        try {
            ServicioCuentas.comprobarNoEsPropia(u);
            if (!Alerta.confirmar(this, "¿Desea desactivar la cuenta de " + u.nombreUsuario
                    + "? El usuario no podrá iniciar sesión.")) return;
            ServicioCuentas.desactivar(u);
            cargar();
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }

    private void activar(Usuario u) {
        try {
            ServicioCuentas.activar(u);
            cargar();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
