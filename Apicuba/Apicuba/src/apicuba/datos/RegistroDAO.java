package apicuba.datos;

import apicuba.modelo.RegistroProduccion;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Acceso a la tabla registro_produccion (S07, S08, S09, S11, S13, S14, S16). */
public final class RegistroDAO {

    private RegistroDAO() { }

    private static final String SELECT = "SELECT r.id_registro, r.codigo, r.fecha_entrega, r.id_productor,"
            + " p.registro_apicola, p.nombre_apellidos AS productor, m.nombre AS municipio,"
            + " r.id_renglon, g.nombre AS renglon, g.umbral_rendimiento, r.periodo_mes, r.periodo_anio,"
            + " r.cantidad_kg, r.colmenas_produccion, r.observaciones, r.rendimiento_confirmado, r.estado,"
            + " r.id_usuario_registro, u.nombre_usuario"
            + " FROM registro_produccion r"
            + " JOIN productor p ON p.id_productor = r.id_productor"
            + " JOIN municipio m ON m.id_municipio = p.id_municipio"
            + " JOIN renglon g ON g.id_renglon = r.id_renglon"
            + " JOIN usuario u ON u.id_usuario = r.id_usuario_registro";

    private static final BD.Mapeo<RegistroProduccion> MAPEO = new BD.Mapeo<RegistroProduccion>() {
        public RegistroProduccion mapear(ResultSet rs) throws SQLException {
            RegistroProduccion r = new RegistroProduccion();
            r.id = rs.getInt("id_registro");
            r.codigo = rs.getString("codigo").trim();
            r.fechaEntrega = BD.fecha(rs, "fecha_entrega");
            r.idProductor = rs.getInt("id_productor");
            r.registroApicola = rs.getString("registro_apicola").trim();
            r.productor = rs.getString("productor");
            r.municipio = rs.getString("municipio");
            r.idRenglon = rs.getInt("id_renglon");
            r.renglon = rs.getString("renglon");
            r.umbral = rs.getBigDecimal("umbral_rendimiento");
            r.mes = rs.getInt("periodo_mes");
            r.anio = rs.getInt("periodo_anio");
            r.cantidadKg = rs.getBigDecimal("cantidad_kg");
            r.colmenasProduccion = rs.getInt("colmenas_produccion");
            r.observaciones = rs.getString("observaciones");
            r.rendimientoConfirmado = rs.getBoolean("rendimiento_confirmado");
            r.estado = rs.getString("estado");
            r.idUsuarioRegistro = rs.getInt("id_usuario_registro");
            r.usuarioRegistro = rs.getString("nombre_usuario");
            return r;
        }
    };

    public static RegistroProduccion porId(int id) throws SQLException {
        return BD.uno(SELECT + " WHERE r.id_registro = ?", MAPEO, id);
    }

    /** Listado de S07: periodo obligatorio, renglon y estado opcionales; codigo descendente. */
    public static List<RegistroProduccion> listar(int mes, int anio, int idRenglon, String estado) throws SQLException {
        return BD.consultar(SELECT + " WHERE r.periodo_mes = ? AND r.periodo_anio = ?"
                + " AND (? = 0 OR r.id_renglon = ?) AND (CAST(? AS VARCHAR(13)) = '' OR r.estado = ?) ORDER BY r.codigo DESC",
                MAPEO, mes, anio, idRenglon, idRenglon, estado == null ? "" : estado, estado == null ? "" : estado);
    }

    /** Registros de un periodo en un estado dado. */
    public static List<RegistroProduccion> delPeriodo(int mes, int anio, String estado) throws SQLException {
        return BD.consultar(SELECT + " WHERE r.periodo_mes = ? AND r.periodo_anio = ? AND r.estado = ?"
                + " ORDER BY r.codigo", MAPEO, mes, anio, estado);
    }

    public static int contarDelPeriodo(int mes, int anio, String estado) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM registro_produccion WHERE periodo_mes = ? AND periodo_anio = ?"
                + " AND estado = ?", mes, anio, estado);
    }

    /** Registros incluidos en una consolidacion (consolidacion_registro). */
    public static List<RegistroProduccion> deConsolidacion(int idConsolidacion) throws SQLException {
        return BD.consultar(SELECT + " JOIN consolidacion_registro cr ON cr.id_registro = r.id_registro"
                + " WHERE cr.id_consolidacion = ? ORDER BY r.codigo", MAPEO, idConsolidacion);
    }

    /** Registros Validados de un renglon y un anio (MV-13). */
    public static List<RegistroProduccion> validados(int idRenglon, int anio) throws SQLException {
        return BD.consultar(SELECT + " WHERE r.id_renglon = ? AND r.periodo_anio = ? AND r.estado = 'Validado'"
                + " ORDER BY r.periodo_mes", MAPEO, idRenglon, anio);
    }

    /** MV-6: registros con la misma clave (productor, renglon, periodo), sin contar el propio. */
    public static int contarDuplicados(int idProductor, int idRenglon, int mes, int anio, int excluirId)
            throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM registro_produccion WHERE id_productor = ? AND id_renglon = ?"
                + " AND periodo_mes = ? AND periodo_anio = ? AND id_registro <> ?",
                idProductor, idRenglon, mes, anio, excluirId);
    }

    /** Siguiente codigo REG-AAAA-NNNN (el consecutivo se reinicia cada anio). */
    public static String siguienteCodigo(int anio) throws SQLException {
        String prefijo = "REG-" + anio + "-";
        int max = BD.entero("SELECT COALESCE(MAX(CAST(SUBSTR(codigo, 10, 4) AS INT)), 0)"
                + " FROM registro_produccion WHERE codigo LIKE ?", prefijo + "%");
        return prefijo + String.format("%04d", max + 1);
    }

    public static int insertar(RegistroProduccion r) throws SQLException {
        return BD.insertar("INSERT INTO registro_produccion (codigo, fecha_entrega, id_productor, id_renglon,"
                + " periodo_mes, periodo_anio, cantidad_kg, colmenas_produccion, observaciones,"
                + " rendimiento_confirmado, estado, id_usuario_registro) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                r.codigo, r.fechaEntrega, r.idProductor, r.idRenglon, r.mes, r.anio, r.cantidadKg,
                r.colmenasProduccion, r.observaciones, r.rendimientoConfirmado, r.estado, r.idUsuarioRegistro);
    }

    /** Correccion de un registro (CUS-01, curso alterno 8): vuelve a Registrado. */
    public static void corregir(RegistroProduccion r) throws SQLException {
        BD.actualizar("UPDATE registro_produccion SET id_productor = ?, id_renglon = ?, periodo_mes = ?,"
                + " periodo_anio = ?, cantidad_kg = ?, colmenas_produccion = ?, observaciones = ?,"
                + " rendimiento_confirmado = ?, estado = 'Registrado' WHERE id_registro = ?",
                r.idProductor, r.idRenglon, r.mes, r.anio, r.cantidadKg, r.colmenasProduccion, r.observaciones,
                r.rendimientoConfirmado, r.id);
    }

    public static void cambiarEstado(int idRegistro, String estado) throws SQLException {
        BD.actualizar("UPDATE registro_produccion SET estado = ? WHERE id_registro = ?", estado, idRegistro);
    }

    /** Motivo y descripcion de la ultima solicitud que senalo al registro (subtitulo de S08). */
    public static String[] ultimaSolicitud(int idRegistro) throws SQLException {
        return BD.uno("SELECT m.descripcion, s.descripcion FROM solicitud_registro sr"
                + " JOIN solicitud_correccion s ON s.id_solicitud = sr.id_solicitud"
                + " JOIN motivo_correccion m ON m.id_motivo = s.id_motivo"
                + " WHERE sr.id_registro = ? ORDER BY s.fecha_solicitud DESC",
            new BD.Mapeo<String[]>() {
                public String[] mapear(ResultSet rs) throws SQLException {
                    return new String[] {rs.getString(1), rs.getString(2)};
                }
            }, idRegistro);
    }
}
