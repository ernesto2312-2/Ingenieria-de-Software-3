package apicuba.datos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Utilidades de acceso JDBC comunes a todos los DAO. */
public final class BD {

    /** Convierte una fila del ResultSet en un objeto. */
    public interface Mapeo<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    private BD() { }

    public static Connection con() throws SQLException {
        return Conexion.obtener();
    }

    private static void parametros(PreparedStatement ps, Object... p) throws SQLException {
        for (int i = 0; i < p.length; i++) {
            Object v = p[i];
            if (v == null) ps.setNull(i + 1, tipo(ps, i + 1));
            else if (v instanceof LocalDateTime) ps.setTimestamp(i + 1, Timestamp.valueOf((LocalDateTime) v));
            else if (v instanceof BigDecimal) ps.setBigDecimal(i + 1, (BigDecimal) v);
            else if (v instanceof Boolean) ps.setBoolean(i + 1, (Boolean) v);
            else if (v instanceof Integer) ps.setInt(i + 1, (Integer) v);
            else if (v instanceof Long) ps.setLong(i + 1, (Long) v);
            else ps.setString(i + 1, v.toString());
        }
    }

    private static int tipo(PreparedStatement ps, int i) {
        try {
            return ps.getParameterMetaData().getParameterType(i);
        } catch (SQLException e) {
            return Types.VARCHAR;
        }
    }

    public static int actualizar(String sql, Object... p) throws SQLException {
        PreparedStatement ps = con().prepareStatement(sql);
        try {
            parametros(ps, p);
            return ps.executeUpdate();
        } finally {
            ps.close();
        }
    }

    /** Inserta y devuelve la clave autogenerada. */
    public static int insertar(String sql, Object... p) throws SQLException {
        PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        try {
            parametros(ps, p);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            try {
                return rs.next() ? rs.getInt(1) : -1;
            } finally {
                rs.close();
            }
        } finally {
            ps.close();
        }
    }

    public static <T> List<T> consultar(String sql, Mapeo<T> m, Object... p) throws SQLException {
        PreparedStatement ps = con().prepareStatement(sql);
        try {
            parametros(ps, p);
            ResultSet rs = ps.executeQuery();
            try {
                List<T> lista = new ArrayList<T>();
                while (rs.next()) lista.add(m.mapear(rs));
                return lista;
            } finally {
                rs.close();
            }
        } finally {
            ps.close();
        }
    }

    public static <T> T uno(String sql, Mapeo<T> m, Object... p) throws SQLException {
        List<T> l = consultar(sql, m, p);
        return l.isEmpty() ? null : l.get(0);
    }

    /** Devuelve el primer valor entero de la consulta (COUNT, MAX...). */
    public static int entero(String sql, Object... p) throws SQLException {
        Integer v = uno(sql, new Mapeo<Integer>() {
            public Integer mapear(ResultSet rs) throws SQLException {
                return rs.getInt(1);
            }
        }, p);
        return v == null ? 0 : v;
    }

    public static LocalDateTime fecha(ResultSet rs, String col) throws SQLException {
        Timestamp t = rs.getTimestamp(col);
        return t == null ? null : t.toLocalDateTime();
    }

    /** true si el error es la violacion de una restriccion de unicidad (SQLState 23505). */
    public static boolean esDuplicado(SQLException e) {
        return "23505".equals(e.getSQLState());
    }
}
