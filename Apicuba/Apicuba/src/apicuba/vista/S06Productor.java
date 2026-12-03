package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Productor;
import apicuba.negocio.ServicioProductores;
import apicuba.negocio.ValidacionException;

import javax.swing.JComboBox;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Pantalla S06. Registrar / Editar Productor - CUS-08. Tarjeta de 580 px. */
public class S06Productor extends Pantalla {
    private static final long serialVersionUID = 1L;

    private final Productor productor;
    /** A. No. de Registro Apicola */
    private final Componentes.CampoTexto registro = new Componentes.CampoTexto("AP-PR-NNNN", 10);
    /** B. Carne de Identidad */
    private final Componentes.CampoTexto carne = new Componentes.CampoTexto("11 dígitos", 11);
    /** C. Nombre y Apellidos */
    private final Componentes.CampoTexto nombre = new Componentes.CampoTexto("Ej. Juan Carlos Hernández Díaz", 80);
    /** D. Municipio */
    private final JComboBox<Object> municipio;
    /** E. Cantidad de Colmenas */
    private final Componentes.CampoTexto colmenas = new Componentes.CampoTexto("1 a 5 000", 6);
    /** F. Telefono de Contacto (perfil TL-5) */
    private final Componentes.CampoTexto telefono = new Componentes.CampoTexto("Ej. 52 34 56 78", 11);
    /** G. Estado */
    private final JComboBox<Object> estado = Componentes.combo(null, Arrays.asList("Activo", "Baja"));

    /** productor == null abre el formulario vacio (+ Nuevo Productor); si no, en modo edicion. */
    public S06Productor(Productor productor) {
        super(580, true, false, false);
        this.productor = productor;
        boolean edicion = productor != null;
        List<Item> municipios = new ArrayList<Item>();
        try {
            municipios = CatalogoDAO.municipios();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        municipio = Componentes.combo("-- Seleccionar municipio --", municipios);

        titulo(edicion ? "Editar Productor" : "Registrar Productor");
        subtitulo("Los campos marcados con * son obligatorios.");
        separar(16);
        agregar(Componentes.fila(Componentes.campo("No. de Registro Apícola", true, registro),
                Componentes.campo("Carné de Identidad", true, carne)));
        separar(12);
        agregar(Componentes.campo("Nombre y Apellidos", true, nombre));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Municipio", true, municipio),
                Componentes.campo("Cantidad de Colmenas", true, colmenas)));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Teléfono de Contacto", false, telefono),
                Componentes.campo("Estado", false, estado)));
        separar(22);
        // H. Cancelar    I. Guardar
        Componentes.Boton cancelar = Componentes.secundario("Cancelar");
        Componentes.Boton guardar = Componentes.primario("Guardar");
        agregar(Componentes.botones(cancelar, guardar));

        if (edicion) {
            registro.setText(productor.registroApicola);
            registro.soloLectura(true);
            carne.setText(productor.carne);
            nombre.setText(productor.nombreApellidos);
            for (int i = 0; i < municipio.getItemCount(); i++) {
                Object o = municipio.getItemAt(i);
                if (o instanceof Item && ((Item) o).id == productor.idMunicipio) municipio.setSelectedIndex(i);
            }
            colmenas.setText(String.valueOf(productor.cantidadColmenas));
            telefono.setText(productor.telefono == null ? "" : productor.telefono);
            estado.setSelectedItem(productor.estado);
        }
        cancelar.addActionListener(e -> Ventana.ir(new S05GestionProductores()));
        guardar.addActionListener(e -> guardar());
    }

    @Override
    public Component primerFoco() {
        return productor == null ? registro : carne;
    }

    /** Lineas 8 a 13 de CUS-08. */
    private void guardar() {
        try {
            String mensaje = ServicioProductores.guardar(productor == null ? 0 : productor.id, registro.getText(),
                    carne.getText(), nombre.getText(), Componentes.<Item>elegido(municipio), colmenas.getText(),
                    telefono.getText(), (String) estado.getSelectedItem());
            Alerta.exito(this, mensaje);
            Ventana.ir(new S05GestionProductores());
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
