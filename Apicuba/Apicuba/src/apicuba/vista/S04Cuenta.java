package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Usuario;
import apicuba.negocio.ServicioCuentas;
import apicuba.negocio.ValidacionException;

import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Pantalla S04. Registrar / Editar Cuenta de Usuario - CUS-07. Tarjeta de 580 px. */
public class S04Cuenta extends Pantalla {
    private static final long serialVersionUID = 1L;

    private final Usuario cuenta;
    /** A. Nombre y Apellidos */
    private final Componentes.CampoTexto nombre = new Componentes.CampoTexto("Ej. Rosa María Sosa Pérez", 80);
    /** B. Carne de Identidad */
    private final Componentes.CampoTexto carne = new Componentes.CampoTexto("11 dígitos", 11);
    /** C. Nombre de Usuario */
    private final Componentes.CampoTexto usuario = new Componentes.CampoTexto("Ej. apicuba.rsosa", 20);
    /** D. Rol Asignado */
    private final JComboBox<Object> rol;
    /** E. Contrasena */
    private final JPasswordField contrasena = Componentes.campoClave();
    /** F. Confirmar Contrasena */
    private final JPasswordField confirmar = Componentes.campoClave();
    /** G. Estado de la Cuenta */
    private final JComboBox<Object> estado = Componentes.combo(null, Arrays.asList("Activo", "Inactivo"));

    /** cuenta == null abre el formulario vacio (+ Nueva Cuenta); si no, en modo edicion. */
    public S04Cuenta(Usuario cuenta) {
        super(580, true, false, false);
        this.cuenta = cuenta;
        boolean edicion = cuenta != null;
        List<Item> roles = new ArrayList<Item>();
        try {
            roles = CatalogoDAO.roles();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        rol = Componentes.combo("-- Seleccionar rol --", roles);

        titulo(edicion ? "Editar Cuenta de Usuario" : "Registrar Cuenta de Usuario");
        subtitulo(edicion ? "Deje la contraseña vacía para conservar la actual."
                : "Los campos marcados con * son obligatorios.");
        separar(16);
        agregar(Componentes.campo("Nombre y Apellidos", true, nombre));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Carné de Identidad", true, carne),
                Componentes.campo("Nombre de Usuario", true, usuario)));
        separar(12);
        agregar(Componentes.campo("Rol Asignado", true, rol));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Contraseña", !edicion, contrasena),
                Componentes.campo("Confirmar Contraseña", !edicion, confirmar)));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Estado de la Cuenta", false, estado), new javax.swing.JLabel()));
        separar(22);
        // H. Cancelar    I. Guardar
        Componentes.Boton cancelar = Componentes.secundario("Cancelar");
        Componentes.Boton guardar = Componentes.primario("Guardar");
        agregar(Componentes.botones(cancelar, guardar));

        if (edicion) {
            nombre.setText(cuenta.nombreApellidos);
            carne.setText(cuenta.carne);
            carne.soloLectura(true);
            usuario.setText(cuenta.nombreUsuario);
            for (int i = 0; i < rol.getItemCount(); i++) {
                Object o = rol.getItemAt(i);
                if (o instanceof Item && ((Item) o).id == cuenta.idRol) rol.setSelectedIndex(i);
            }
            estado.setSelectedItem(cuenta.estado);
        }
        cancelar.addActionListener(e -> Ventana.ir(new S03GestionCuentas()));
        guardar.addActionListener(e -> guardar());
    }

    @Override
    public Component primerFoco() {
        return nombre;
    }

    /** Lineas 8 a 13 de CUS-07. */
    private void guardar() {
        try {
            String mensaje = ServicioCuentas.guardar(cuenta == null ? 0 : cuenta.id, nombre.getText(), carne.getText(),
                    usuario.getText(), Componentes.<Item>elegido(rol), new String(contrasena.getPassword()),
                    new String(confirmar.getPassword()), (String) estado.getSelectedItem());
            Alerta.exito(this, mensaje);
            Ventana.ir(new S03GestionCuentas());
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
