package apicuba.datos;

import apicuba.modelo.Item;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Lectura de los catalogos predefinidos (seccion 2.2). */
public final class CatalogoDAO {

    private CatalogoDAO() { }

    private static final BD.Mapeo<Item> ITEM = new BD.Mapeo<Item>() {
        public Item mapear(ResultSet rs) throws SQLException {
            return new Item(rs.getInt(1), rs.getString(2));
        }
    };

    public static List<Item> roles() throws SQLException {
        return BD.consultar("SELECT id_rol, nombre FROM rol ORDER BY id_rol", ITEM);
    }

    public static List<Item> municipios() throws SQLException {
        return BD.consultar("SELECT id_municipio, nombre FROM municipio ORDER BY nombre", ITEM);
    }

    public static List<Item> motivos() throws SQLException {
        return BD.consultar("SELECT id_motivo, descripcion FROM motivo_correccion ORDER BY id_motivo", ITEM);
    }

    public static List<Item> renglones() throws SQLException {
        return BD.consultar("SELECT id_renglon, nombre, umbral_rendimiento FROM renglon ORDER BY id_renglon",
            new BD.Mapeo<Item>() {
                public Item mapear(ResultSet rs) throws SQLException {
                    return new Item(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3));
                }
            });
    }

    public static Item renglon(int id) throws SQLException {
        for (Item r : renglones()) if (r.id == id) return r;
        return null;
    }
}
