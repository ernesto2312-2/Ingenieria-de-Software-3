package apicuba.negocio;

import apicuba.datos.TrazaDAO;
import apicuba.datos.UsuarioDAO;
import apicuba.modelo.Usuario;
import apicuba.util.BCrypt;
import apicuba.util.Texto;

import java.sql.SQLException;

/**
 * CUS-06 Autenticarse (pantalla S01). Aplica el metodo MV-9 (verificacion de la
 * contrasena con bcrypt, contador de intentos fallidos y bloqueo al tercero).
 */
public final class ServicioAutenticacion {

    public static final String CREDENCIALES = "Nombre de usuario o contraseña incorrectos. "
            + "Por favor, verifique sus datos e intente nuevamente.";
    public static final String BLOQUEADA = "La cuenta ha sido desactivada por 3 intentos fallidos consecutivos. "
            + "Contacte al Personal de Informática.";
    public static final String INACTIVA = "Su cuenta se encuentra inactiva. Contacte al Personal de Informática.";

    private ServicioAutenticacion() { }

    /**
     * Lineas 4 a 8 del curso normal. Devuelve la cuenta autenticada; su rol
     * decide el menu que abre la interfaz (S02, S10, S12 o S15).
     */
    public static Usuario iniciarSesion(String nombreUsuario, String contrasena)
            throws ValidacionException, SQLException {
        String nombre = Texto.normalizar(nombreUsuario, false);
        // 4. Campos obligatorios (curso alterno 1)
        Validaciones.obligatorios(nombre, contrasena == null || contrasena.isEmpty() ? null : contrasena);

        // 5. Busca la cuenta sin distinguir mayusculas y compara la contrasena cifrada
        Usuario u = UsuarioDAO.porNombreUsuario(nombre);
        if (u == null) {
            // usuario inexistente: no se cuenta ningun intento (MV-9 paso 4)
            TrazaDAO.anotar(null, nombre, "Intento fallido", "usuario", null, null, null);
            throw new ValidacionException(CREDENCIALES);
        }
        if (!BCrypt.verificar(contrasena, u.contrasenaHash)) {
            if ("Activo".equals(u.estado)) {
                int intentos = u.intentosFallidos + 1;
                TrazaDAO.anotar(u.id, u.nombreUsuario, "Intento fallido", "usuario", u.nombreUsuario, null, null);
                if (intentos >= 3) {
                    // curso alterno 3: bloqueo por intentos fallidos
                    UsuarioDAO.cambiarEstado(u.id, "Inactivo", 3);
                    TrazaDAO.anotar(u.id, u.nombreUsuario, "Desactivación", "usuario", u.nombreUsuario,
                            "Activo", "Inactivo (3 intentos fallidos)");
                    throw new ValidacionException(BLOQUEADA);
                }
                UsuarioDAO.cambiarIntentos(u.id, intentos);
            } else {
                TrazaDAO.anotar(u.id, u.nombreUsuario, "Intento fallido", "usuario", u.nombreUsuario, null, null);
            }
            // curso alterno 2
            throw new ValidacionException(CREDENCIALES);
        }

        // 6. La cuenta debe estar Activa (curso alterno 4)
        if (!"Activo".equals(u.estado)) {
            throw new ValidacionException(INACTIVA);
        }

        // 7. Pone en cero el contador y registra el inicio de sesion
        UsuarioDAO.cambiarIntentos(u.id, 0);
        u.intentosFallidos = 0;
        TrazaDAO.anotar(u.id, u.nombreUsuario, "Inicio de sesión", "usuario", u.nombreUsuario, null, null);

        // 8. Sesion iniciada con el rol de la cuenta
        Sesion.iniciar(u);
        return u;
    }

    /** Lineas 9 y 10: registra el cierre en la traza e invalida la sesion. */
    public static void cerrarSesion() {
        if (Sesion.usuario() == null) return;
        try {
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Cierre de sesión", "usuario",
                    Sesion.nombreUsuario(), null, null);
        } catch (SQLException e) {
            // el cierre de la sesion no depende de la traza
        }
        Sesion.cerrar();
    }
}
