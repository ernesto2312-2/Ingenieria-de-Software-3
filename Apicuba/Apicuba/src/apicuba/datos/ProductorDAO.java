package apicuba.datos;

import apicuba.modelo.Productor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Acceso a la tabla productor (S05, S06 y lista Productor de S08). */
public final class ProductorDAO {

    private ProductorDAO() { }

    private static final String SELECT = "SELECT p.id_productor, p.registro_apicola, p.carne, p.nombre_apellidos,"
            + " p.id_municipio, m.nombre AS municipio, p.cantidad_colmenas, p.telefono, p.estado"
            + " FROM productor p JOIN municipio m ON m.id_municipio = p.id_municipio";

    private static final BD.Mapeo<Productor> MAPEO = new BD.Mapeo<Productor>() {
        public Productor mapear(ResultSet rs) throws SQLException {
            Productor p = new Productor();
            p.id = rs.getInt("id_productor");
            p.registroApicola = rs.getString("registro_apicola").trim();
            p.carne = rs.getString("carne");
            p.nombreApellidos = rs.getString("nombre_apellidos");
            p.idMunicipio = rs.getInt("id_municipio");
            p.municipio = rs.getString("municipio");
            p.cantidadColmenas = rs.getInt("cantidad_colmenas");
            p.telefono = rs.getString("telefono");
            p.estado = rs.getString("estado");
            return p;
        }
    };

    public static Productor porId(int id) throws SQLException {
        return BD.uno(SELECT + " WHERE p.id_productor = ?", MAPEO, id);
    }

    /** Listado de S05: filtro parcial por nombre, carne o registro, y municipio exacto (0 = todos). */
    public static List<Productor> listar(String criterio, int idMunicipio) throws SQLException {
        String c = "%" + (criterio == null ? "" : criterio.toLowerCase()) + "%";
        return BD.consultar(SELECT + " WHERE (LOWER(p.nombre_apellidos) LIKE ? OR p.carne LIKE ?"
                + " OR LOWER(p.registro_apicola) LIKE ?) AND (? = 0 OR p.id_municipio = ?)"
                + " ORDER BY p.nombre_apellidos", MAPEO, c, c, c, idMunicipio, idMunicipio);
    }

    public static List<Productor> activos() throws SQLException {
        return BD.consultar(SELECT + " WHERE p.estado = 'Activo' ORDER BY p.registro_apicola", MAPEO);
    }

    /** Productores activos ordenados por municipio y nombre (S11-F). */
    public static List<Productor> activosPorMunicipio() throws SQLException {
        return BD.consultar(SELECT + " WHERE p.estado = 'Activo' ORDER BY m.nombre, p.nombre_apellidos", MAPEO);
    }

    public static int contarRegistro(String registro, int excluirId) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM productor WHERE registro_apicola = ? AND id_productor <> ?",
                registro, excluirId);
    }

    public static int contarCarne(String carne, int excluirId) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM productor WHERE carne = ? AND id_productor <> ?", carne, excluirId);
    }

    /** Registros del productor en estado Registrado o En Correccion (regla 8.3). */
    public static int contarPendientes(int idProductor) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM registro_produccion WHERE id_productor = ?"
                + " AND estado IN ('Registrado','En Corrección')", idProductor);
    }

    public static int insertar(Productor p) throws SQLException {
        return BD.insertar("INSERT INTO productor (registro_apicola, carne, nombre_apellidos, id_municipio,"
                + " cantidad_colmenas, telefono, estado) VALUES (?,?,?,?,?,?,?)",
                p.registroApicola, p.carne, p.nombreApellidos, p.idMunicipio, p.cantidadColmenas, p.telefono, p.estado);
    }

    public static void actualizar(Productor p) throws SQLException {
        BD.actualizar("UPDATE productor SET carne = ?, nombre_apellidos = ?, id_municipio = ?, cantidad_colmenas = ?,"
                + " telefono = ?, estado = ? WHERE id_productor = ?",
                p.carne, p.nombreApellidos, p.idMunicipio, p.cantidadColmenas, p.telefono, p.estado, p.id);
    }

    public static void cambiarEstado(int id, String estado) throws SQLException {
        BD.actualizar("UPDATE productor SET estado = ? WHERE id_productor = ?", estado, id);
    }
}
