package apicuba.vista;

import apicuba.negocio.ServicioAutenticacion;
import apicuba.negocio.ValidacionException;

import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;

/**
 * Pantalla S01. Autenticacion (CUS-06 Autenticarse).
 * Tarjeta de 380 px, sin barra superior. Enter en la Contrasena equivale a Ingresar.
 */
public class S01Autenticacion extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** A. Nombre de Usuario */
    private final Componentes.CampoTexto usuario = new Componentes.CampoTexto(null, 0);
    /** B. Contrasena */
    private final JPasswordField contrasena = Componentes.campoClave();
    /** C. Ingresar */
    private final Componentes.Boton ingresar = Componentes.primario("Ingresar");

    public S01Autenticacion() {
        super(380, false, false, false);
        Componentes.Logo logo = new Componentes.Logo(22f, 18);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel ueb = new JLabel("UEB APÍCOLA PINAR DEL RÍO · EMPRESA APICUBA", SwingConstants.CENTER);
        ueb.setFont(Estilo.fuente(Font.PLAIN, 10f));
        ueb.setForeground(Estilo.APOYO);
        ueb.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel titulo = Componentes.titulo("Autenticación", false);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        javax.swing.JPanel cabecera = new javax.swing.JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new javax.swing.BoxLayout(cabecera, javax.swing.BoxLayout.Y_AXIS));
        cabecera.add(logo);
        cabecera.add(javax.swing.Box.createVerticalStrut(8));
        cabecera.add(ueb);
        cabecera.add(javax.swing.Box.createVerticalStrut(18));
        cabecera.add(titulo);
        cabecera.add(javax.swing.Box.createVerticalStrut(16));
        cabecera.setMaximumSize(new Dimension(Integer.MAX_VALUE, cabecera.getPreferredSize().height));
        agregar(cabecera);
        agregar(Componentes.campo("Nombre de Usuario", true, usuario));
        separar(12);
        agregar(Componentes.campo("Contraseña", true, contrasena));
        separar(20);
        ingresar.setAlignmentX(Component.LEFT_ALIGNMENT);
        ingresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, ingresar.getPreferredSize().height));
        agregar(ingresar);

        ingresar.addActionListener(e -> ingresar());
        // Enter dentro del ultimo campo (Contrasena) equivale a pulsar Ingresar
        contrasena.addActionListener(e -> ingresar());
    }

    @Override
    public Component primerFoco() {
        return usuario;
    }

    /** Lineas 3 a 8 del curso normal de CUS-06. */
    private void ingresar() {
        try {
            ServicioAutenticacion.iniciarSesion(usuario.getText(), new String(contrasena.getPassword()));
            Ventana.irAlMenu();
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
            // permanece en S01 con el Nombre de Usuario escrito y la Contrasena vacia
            contrasena.setText("");
            (usuario.getText().trim().isEmpty() ? usuario : contrasena).requestFocusInWindow();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
