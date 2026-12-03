package apicuba.datos;

import apicuba.modelo.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** Acceso a la tabla usuario (S01, S03, S04). */
public final class UsuarioDAO {

    private UsuarioDAO() { }

    private static final String SELECT = "SELECT u.id_usuario, u.nombre_apellidos, u.carne, u.nombre_usuario,"
            + " u.contrasena_hash, u.id_rol, r.nombre AS rol, u.estado, u.intentos_fallidos"
            + " FROM usuario u JOIN rol r ON r.id_rol = u.id_rol";

    private static final BD.Mapeo<Usuario> MAPEO = new BD.Mapeo<Usuario>() {
        public Usuario mapear(ResultSet rs) throws SQLException {
            Usuario u = new Usuario();
            u.id = rs.getInt("id_usuario");
            u.nombreApellidos = rs.getString("nombre_apellidos");
            u.carne = rs.getString("carne");
            u.nombreUsuario = rs.getString("nombre_usuario");
            u.contrasenaHash = rs.getString("contrasena_hash");
            u.idRol = rs.getInt("id_rol");
            u.rol = rs.getString("rol");
            u.estado = rs.getString("estado");
            u.intentosFallidos = rs.getInt("intentos_fallidos");
            return u;
        }
    };

    /** Busca por nombre de usuario sin distinguir mayusculas. */
    public static Usuario porNombreUsuario(String nombre) throws SQLException {
        return BD.uno(SELECT + " WHERE LOWER(u.nombre_usuario) = LOWER(?)", MAPEO, nombre);
    }

    public static Usuario porId(int id) throws SQLException {
        return BD.uno(SELECT + " WHERE u.id_usuario = ?", MAPEO, id);
    }

    /** Listado de S03: filtro parcial por usuario o nombre, y rol exacto (0 = todos). */
    public static List<Usuario> listar(String criterio, int idRol) throws SQLException {
        String c = "%" + (criterio == null ? "" : criterio.toLowerCase()) + "%";
        return BD.consultar(SELECT + " WHERE (LOWER(u.nombre_usuario) LIKE ? OR LOWER(u.nombre_apellidos) LIKE ?)"
                + " AND (? = 0 OR u.id_rol = ?) ORDER BY u.nombre_usuario", MAPEO, c, c, idRol, idRol);
    }

    /** MV-6: cantidad de cuentas con ese carne (excluyendo la propia al editar). */
    public static int contarCarne(String carne, int excluirId) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM usuario WHERE carne = ? AND id_usuario <> ?", carne, excluirId);
    }

    /** MV-6: cantidad de cuentas con ese nombre de usuario, sin distinguir mayusculas. */
    public static int contarNombreUsuario(String nombre, int excluirId) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM usuario WHERE LOWER(nombre_usuario) = LOWER(?) AND id_usuario <> ?",
                nombre, excluirId);
    }

    public static int insertar(Usuario u) throws SQLException {
        return BD.insertar("INSERT INTO usuario (nombre_apellidos, carne, nombre_usuario, contrasena_hash, id_rol,"
                + " estado, intentos_fallidos, fecha_creacion) VALUES (?,?,?,?,?,?,?,?)",
                u.nombreApellidos, u.carne, u.nombreUsuario.toLowerCase(), u.contrasenaHash, u.idRol,
                u.estado, u.intentosFallidos, LocalDateTime.now());
    }

    public static void actualizar(Usuario u) throws SQLException {
        BD.actualizar("UPDATE usuario SET nombre_apellidos = ?, nombre_usuario = ?, contrasena_hash = ?, id_rol = ?,"
                + " estado = ?, intentos_fallidos = ? WHERE id_usuario = ?",
                u.nombreApellidos, u.nombreUsuario.toLowerCase(), u.contrasenaHash, u.idRol, u.estado,
                u.intentosFallidos, u.id);
    }

    public static void cambiarEstado(int id, String estado, int intentos) throws SQLException {
        BD.actualizar("UPDATE usuario SET estado = ?, intentos_fallidos = ? WHERE id_usuario = ?", estado, intentos, id);
    }

    public static void cambiarIntentos(int id, int intentos) throws SQLException {
        BD.actualizar("UPDATE usuario SET intentos_fallidos = ? WHERE id_usuario = ?", intentos, id);
    }
}
