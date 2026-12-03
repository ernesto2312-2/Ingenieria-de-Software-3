package apicuba.datos;

import apicuba.modelo.Consolidacion;
import apicuba.modelo.SolicitudCorreccion;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Acceso a consolidacion, consolidacion_total, consolidacion_registro,
 * validacion_firma, solicitud_correccion y solicitud_registro.
 */
public final class ConsolidacionDAO {

    private ConsolidacionDAO() { }

    public static final String PENDIENTE = "Pendiente de Validación";
    public static final String VALIDADA = "Validada";
    public static final String CORRECCION = "Corrección Solicitada";
    public static final String SUSTITUIDA = "Sustituida";

    private static final String SELECT = "SELECT c.id_consolidacion, c.codigo, c.periodo_mes, c.periodo_anio,"
            + " c.version, c.estado, c.id_usuario_consolida, u.nombre_usuario, c.fecha_consolidacion"
            + " FROM consolidacion c JOIN usuario u ON u.id_usuario = c.id_usuario_consolida";

    private static final BD.Mapeo<Consolidacion> MAPEO = new BD.Mapeo<Consolidacion>() {
        public Consolidacion mapear(ResultSet rs) throws SQLException {
            Consolidacion c = new Consolidacion();
            c.id = rs.getInt("id_consolidacion");
            c.codigo = rs.getString("codigo");
            c.mes = rs.getInt("periodo_mes");
            c.anio = rs.getInt("periodo_anio");
            c.version = rs.getInt("version");
            c.estado = rs.getString("estado");
            c.idUsuarioConsolida = rs.getInt("id_usuario_consolida");
            c.usuarioConsolida = rs.getString("nombre_usuario");
            c.fecha = BD.fecha(rs, "fecha_consolidacion");
            return c;
        }
    };

    public static Consolidacion porId(int id) throws SQLException {
        return BD.uno(SELECT + " WHERE c.id_consolidacion = ?", MAPEO, id);
    }

    /** Consolidaciones Pendientes de Validacion, de la mas antigua a la mas reciente (S13-A). */
    public static List<Consolidacion> pendientes() throws SQLException {
        return BD.consultar(SELECT + " WHERE c.estado = ? ORDER BY c.fecha_consolidacion, c.id_consolidacion",
                MAPEO, PENDIENTE);
    }

    public static int contarPendientes() throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM consolidacion WHERE estado = ?", PENDIENTE);
    }

    /** MV-5 paso 3 y MV-10 paso 1: el periodo tiene consolidacion Pendiente o Validada. */
    public static boolean periodoCerrado(int mes, int anio) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM consolidacion WHERE periodo_mes = ? AND periodo_anio = ?"
                + " AND estado IN (?, ?)", mes, anio, PENDIENTE, VALIDADA) > 0;
    }

    /** true si el periodo tiene una consolidacion Validada (estado del mes en S16-E). */
    public static boolean periodoValidado(int mes, int anio) throws SQLException {
        return BD.entero("SELECT COUNT(*) FROM consolidacion WHERE periodo_mes = ? AND periodo_anio = ?"
                + " AND estado = ?", mes, anio, VALIDADA) > 0;
    }

    public static Consolidacion conCorreccionSolicitada(int mes, int anio) throws SQLException {
        return BD.uno(SELECT + " WHERE c.periodo_mes = ? AND c.periodo_anio = ? AND c.estado = ?",
                MAPEO, mes, anio, CORRECCION);
    }

    public static int ultimaVersion(int mes, int anio) throws SQLException {
        return BD.entero("SELECT COALESCE(MAX(version), 0) FROM consolidacion WHERE periodo_mes = ?"
                + " AND periodo_anio = ?", mes, anio);
    }

    public static int insertar(String codigo, int mes, int anio, int version, int idUsuario, LocalDateTime fecha)
            throws SQLException {
        return BD.insertar("INSERT INTO consolidacion (codigo, periodo_mes, periodo_anio, version, estado,"
                + " id_usuario_consolida, fecha_consolidacion) VALUES (?,?,?,?,?,?,?)",
                codigo, mes, anio, version, PENDIENTE, idUsuario, fecha);
    }

    public static void insertarTotal(int idConsolidacion, int idRenglon, int productores, BigDecimal totalKg)
            throws SQLException {
        BD.actualizar("INSERT INTO consolidacion_total (id_consolidacion, id_renglon, productores_reportaron,"
                + " total_kg) VALUES (?,?,?,?)", idConsolidacion, idRenglon, productores, totalKg);
    }

    public static void insertarRegistro(int idConsolidacion, int idRegistro) throws SQLException {
        BD.actualizar("INSERT INTO consolidacion_registro (id_consolidacion, id_registro) VALUES (?,?)",
                idConsolidacion, idRegistro);
    }

    public static void cambiarEstado(int idConsolidacion, String estado) throws SQLException {
        BD.actualizar("UPDATE consolidacion SET estado = ? WHERE id_consolidacion = ?", estado, idConsolidacion);
    }

    /** Cambia el estado de todos los registros incluidos en la consolidacion. */
    public static void cambiarEstadoRegistros(int idConsolidacion, String estado) throws SQLException {
        BD.actualizar("UPDATE registro_produccion SET estado = ? WHERE id_registro IN"
                + " (SELECT id_registro FROM consolidacion_registro WHERE id_consolidacion = ?)",
                estado, idConsolidacion);
    }

    /** Totales guardados por renglon, en orden alfabetico del renglon: {nombre, total_kg}. */
    public static List<Object[]> totales(int idConsolidacion) throws SQLException {
        return BD.consultar("SELECT g.nombre, t.total_kg, t.productores_reportaron FROM consolidacion_total t"
                + " JOIN renglon g ON g.id_renglon = t.id_renglon WHERE t.id_consolidacion = ? ORDER BY g.nombre",
            new BD.Mapeo<Object[]>() {
                public Object[] mapear(ResultSet rs) throws SQLException {
                    return new Object[] {rs.getString(1), rs.getBigDecimal(2), rs.getInt(3)};
                }
            }, idConsolidacion);
    }

    public static void insertarFirma(int idConsolidacion, int idUsuario, LocalDateTime fecha, String observaciones,
                                     String codigoVerificacion) throws SQLException {
        BD.actualizar("INSERT INTO validacion_firma (id_consolidacion, id_usuario, fecha_firma, observaciones,"
                + " codigo_verificacion) VALUES (?,?,?,?,?)",
                idConsolidacion, idUsuario, fecha, observaciones, codigoVerificacion);
    }

    public static int insertarSolicitud(int idConsolidacion, int idUsuario, LocalDateTime fecha, int idMotivo,
                                        String descripcion) throws SQLException {
        return BD.insertar("INSERT INTO solicitud_correccion (id_consolidacion, id_usuario, fecha_solicitud,"
                + " id_motivo, descripcion) VALUES (?,?,?,?,?)", idConsolidacion, idUsuario, fecha, idMotivo,
                descripcion);
    }

    public static void insertarRegistroSenalado(int idSolicitud, int idRegistro) throws SQLException {
        BD.actualizar("INSERT INTO solicitud_registro (id_solicitud, id_registro) VALUES (?,?)",
                idSolicitud, idRegistro);
    }

    /** Avisos de correccion del menu S10: consolidaciones en Correccion Solicitada. */
    public static List<SolicitudCorreccion> avisosDeCorreccion() throws SQLException {
        return BD.consultar("SELECT s.id_solicitud, c.codigo, m.descripcion, s.descripcion,"
                + " (SELECT COUNT(*) FROM solicitud_registro sr WHERE sr.id_solicitud = s.id_solicitud)"
                + " FROM consolidacion c JOIN solicitud_correccion s ON s.id_consolidacion = c.id_consolidacion"
                + " JOIN motivo_correccion m ON m.id_motivo = s.id_motivo WHERE c.estado = ?"
                + " ORDER BY c.periodo_anio, c.periodo_mes",
            new BD.Mapeo<SolicitudCorreccion>() {
                public SolicitudCorreccion mapear(ResultSet rs) throws SQLException {
                    SolicitudCorreccion s = new SolicitudCorreccion();
                    s.id = rs.getInt(1);
                    s.codigoConsolidacion = rs.getString(2);
                    s.motivo = rs.getString(3);
                    s.descripcion = rs.getString(4);
                    s.registrosSenalados = rs.getInt(5);
                    return s;
                }
            }, CORRECCION);
    }
}
