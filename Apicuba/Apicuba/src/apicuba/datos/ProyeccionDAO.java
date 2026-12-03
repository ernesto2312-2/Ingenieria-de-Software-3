package apicuba.datos;

import apicuba.modelo.Proyeccion;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Acceso a la tabla proyeccion (S16, S17, S18). */
public final class ProyeccionDAO {

    private ProyeccionDAO() { }

    private static final String SELECT = "SELECT p.id_proyeccion, p.anio, p.id_renglon, g.nombre AS renglon,"
            + " p.produccion_t, p.documento_referencia, p.observaciones"
            + " FROM proyeccion p JOIN renglon g ON g.id_renglon = p.id_renglon";

    private static final BD.Mapeo<Proyeccion> MAPEO = new BD.Mapeo<Proyeccion>() {
        public Proyeccion mapear(ResultSet rs) throws SQLException {
            Proyeccion p = new Proyeccion();
            p.id = rs.getInt("id_proyeccion");
            p.anio = rs.getInt("anio");
            p.idRenglon = rs.getInt("id_renglon");
            p.renglon = rs.getString("renglon");
            p.produccionT = rs.getBigDecimal("produccion_t");
            p.documentoReferencia = rs.getString("documento_referencia");
            p.observaciones = rs.getString("observaciones");
            return p;
        }
    };

    /** Listado de S17 ordenado por anio y renglon (0 = todos). */
    public static List<Proyeccion> listar(int idRenglon, int anio) throws SQLException {
        return BD.consultar(SELECT + " WHERE (? = 0 OR p.id_renglon = ?) AND (? = 0 OR p.anio = ?)"
                + " ORDER BY p.anio, p.id_renglon", MAPEO, idRenglon, idRenglon, anio, anio);
    }

    public static Proyeccion porAnioRenglon(int anio, int idRenglon) throws SQLException {
        return BD.uno(SELECT + " WHERE p.anio = ? AND p.id_renglon = ?", MAPEO, anio, idRenglon);
    }

    public static int contarDuplicados(int anio, int idRenglon, int excluirId) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM proyeccion WHERE anio = ? AND id_renglon = ? AND id_proyeccion <> ?",
                anio, idRenglon, excluirId);
    }

    public static int insertar(Proyeccion p) throws SQLException {
        return BD.insertar("INSERT INTO proyeccion (anio, id_renglon, produccion_t, documento_referencia,"
                + " observaciones) VALUES (?,?,?,?,?)",
                p.anio, p.idRenglon, p.produccionT, p.documentoReferencia, p.observaciones);
    }

    public static void actualizar(Proyeccion p) throws SQLException {
        BD.actualizar("UPDATE proyeccion SET produccion_t = ?, documento_referencia = ?, observaciones = ?"
                + " WHERE id_proyeccion = ?", p.produccionT, p.documentoReferencia, p.observaciones, p.id);
    }

    public static void eliminar(int id) throws SQLException {
        BD.actualizar("DELETE FROM proyeccion WHERE id_proyeccion = ?", id);
    }
}
