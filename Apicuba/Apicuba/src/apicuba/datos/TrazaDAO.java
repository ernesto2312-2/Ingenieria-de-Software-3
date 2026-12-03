package apicuba.datos;

import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Traza auditada (tabla traza_auditoria). Es de solo insercion: la aplicacion
 * nunca modifica ni borra sus filas.
 */
public final class TrazaDAO {

    private TrazaDAO() { }

    public static void anotar(Integer idUsuario, String nombreUsuario, String accion, String entidad,
                              String idObjeto, String anterior, String nuevo) throws SQLException {
        String nombre = nombreUsuario == null ? "" : nombreUsuario;
        if (nombre.length() > 20) nombre = nombre.substring(0, 20);
        String objeto = idObjeto;
        if (objeto != null && objeto.length() > 20) objeto = objeto.substring(0, 20);
        BD.actualizar("INSERT INTO traza_auditoria (fecha_hora, id_usuario, nombre_usuario, accion,"
                + " entidad, id_objeto, valor_anterior, valor_nuevo) VALUES (?,?,?,?,?,?,?,?)",
                LocalDateTime.now(), idUsuario, nombre, accion, entidad, objeto, anterior, nuevo);
    }
}
