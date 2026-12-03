package apicuba.negocio;

import apicuba.datos.BD;
import apicuba.datos.TrazaDAO;
import apicuba.datos.UsuarioDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Usuario;
import apicuba.util.BCrypt;
import apicuba.util.Texto;

import java.sql.SQLException;
import java.util.List;

/** CUS-07 Gestionar Cuentas de Usuario (pantallas S03 y S04). */
public final class ServicioCuentas {

    public static final String PROPIA_CUENTA = "No puede desactivar su propia cuenta.";

    private ServicioCuentas() { }

    /** Lineas 3 y 4: filtra el listado (S03). */
    public static List<Usuario> listar(String criterio, Item rol) throws SQLException {
        return UsuarioDAO.listar(Texto.normalizar(criterio, false), rol == null ? 0 : rol.id);
    }

    /**
     * Lineas 8 a 13 (registro) y curso alterno 8 (edicion). Si id es 0 se crea
     * una cuenta nueva. Devuelve el mensaje de exito.
     */
    public static String guardar(int id, String nombreApellidos, String carne, String nombreUsuario, Item rol,
                                 String contrasena, String confirmacion, String estado)
            throws ValidacionException, SQLException {
        boolean edicion = id != 0;
        String nombre = Texto.normalizar(nombreApellidos, false);
        String ci = Texto.normalizar(carne, false);
        String usuario = Texto.normalizar(nombreUsuario, false);
        String clave = contrasena == null || contrasena.isEmpty() ? null : contrasena;
        String conf = confirmacion == null || confirmacion.isEmpty() ? null : confirmacion;
        // al editar, la contrasena vacia significa que no cambia (deja de ser obligatoria)
        boolean cambiaClave = !edicion || clave != null || conf != null;

        // 8. Campos obligatorios (A a F)
        if (cambiaClave) Validaciones.obligatorios(nombre, ci, usuario, rol, clave, conf);
        else Validaciones.obligatorios(nombre, ci, usuario, rol);

        // 9. Nombre y apellidos; carne con 11 digitos, fecha valida y unico (MV-8, MV-2, MV-6)
        if (!Validaciones.nombreValido(nombre)) throw new ValidacionException(Validaciones.NOMBRE_INVALIDO);
        if (!edicion) {
            if (!Validaciones.carneValido(ci)) throw new ValidacionException(Validaciones.CARNE_INVALIDO);
            if (UsuarioDAO.contarCarne(ci, id) > 0)
                throw new ValidacionException("Ya existe una cuenta registrada con ese carné de identidad.");
        }

        // 10. Nombre de usuario con formato valido y unico (MV-8, MV-6)
        if (!Validaciones.nombreUsuarioValido(usuario)) {
            throw new ValidacionException("El nombre de usuario debe tener entre 4 y 20 caracteres "
                    + "(minúsculas, números, punto o guion bajo, sin espacios).");
        }
        if (UsuarioDAO.contarNombreUsuario(usuario, id) > 0) {
            throw new ValidacionException("El nombre de usuario ya existe. Elija un nombre de usuario diferente.");
        }

        // 11. Contrasena y confirmacion (MV-9 paso 1)
        if (cambiaClave) {
            if (!Validaciones.contrasenaValida(clave)) {
                throw new ValidacionException("La contraseña debe tener al menos 8 caracteres "
                        + "e incluir al menos una letra y un número.");
            }
            if (!clave.equals(conf)) throw new ValidacionException("La contraseña y su confirmación no coinciden.");
        }

        Usuario anterior = edicion ? UsuarioDAO.porId(id) : null;
        if (edicion && id == Sesion.id() && "Inactivo".equals(estado)) {
            // regla 8.3: no se desactiva la cuenta con la que se inicio la sesion
            throw new ValidacionException(PROPIA_CUENTA);
        }

        // 12. Almacena la cuenta con la contrasena cifrada (MV-9 paso 2)
        Usuario u = new Usuario();
        u.id = id;
        u.nombreApellidos = nombre;
        u.carne = edicion ? anterior.carne : ci;
        u.nombreUsuario = usuario;
        u.contrasenaHash = cambiaClave ? BCrypt.hash(clave) : anterior.contrasenaHash;
        u.idRol = rol.id;
        u.estado = estado == null ? "Activo" : estado;
        u.intentosFallidos = edicion ? anterior.intentosFallidos : 0;
        if (edicion && "Activo".equals(u.estado) && !"Activo".equals(anterior.estado)) u.intentosFallidos = 0;
        try {
            if (edicion) {
                UsuarioDAO.actualizar(u);
                TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Edición", "usuario", u.nombreUsuario,
                        describir(anterior), describir(UsuarioDAO.porId(id)));
                return "Se actualizó exitosamente";
            }
            u.id = UsuarioDAO.insertar(u);
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Registro", "usuario", u.nombreUsuario,
                    null, describir(UsuarioDAO.porId(u.id)));
            // 13.
            return "Se registró exitosamente la cuenta " + u.nombreUsuario;
        } catch (SQLException e) {
            // MV-6 paso 3: la restriccion de unicidad rechazo el segundo guardado simultaneo
            if (BD.esDuplicado(e)) {
                throw new ValidacionException("El nombre de usuario ya existe. Elija un nombre de usuario diferente.");
            }
            throw e;
        }
    }

    /** true si la cuenta es la de la sesion iniciada (curso alterno 10). */
    public static void comprobarNoEsPropia(Usuario u) throws ValidacionException {
        if (u.id == Sesion.id()) throw new ValidacionException(PROPIA_CUENTA);
    }

    /** Curso alterno 9: desactivacion (despues de la confirmacion). */
    public static void desactivar(Usuario u) throws ValidacionException, SQLException {
        comprobarNoEsPropia(u);
        UsuarioDAO.cambiarEstado(u.id, "Inactivo", u.intentosFallidos);
        TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Desactivación", "usuario", u.nombreUsuario,
                "Activo", "Inactivo");
    }

    /** Curso alterno 9: activacion directa; pone en cero el contador de intentos. */
    public static void activar(Usuario u) throws SQLException {
        UsuarioDAO.cambiarEstado(u.id, "Activo", 0);
        TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Activación", "usuario", u.nombreUsuario,
                "Inactivo", "Activo");
    }

    private static String describir(Usuario u) {
        if (u == null) return null;
        return "nombre=" + u.nombreApellidos + "; carne=" + u.carne + "; usuario=" + u.nombreUsuario
                + "; rol=" + u.rol + "; estado=" + u.estado;
    }
}
