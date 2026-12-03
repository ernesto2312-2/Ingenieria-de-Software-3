package apicuba.negocio;

/**
 * Error de validacion: su mensaje es el texto literal de la alerta que
 * indica la especificacion para la pantalla.
 */
public class ValidacionException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Accion que la interfaz debe tomar despues de mostrar la alerta (por ejemplo cerrar la sesion). */
    public final boolean cerrarSesion;

    public ValidacionException(String mensaje) {
        this(mensaje, false);
    }

    public ValidacionException(String mensaje, boolean cerrarSesion) {
        super(mensaje);
        this.cerrarSesion = cerrarSesion;
    }
}
