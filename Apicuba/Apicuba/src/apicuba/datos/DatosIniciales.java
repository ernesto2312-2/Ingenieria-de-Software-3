package apicuba.datos;

import apicuba.modelo.Consolidacion;
import apicuba.negocio.ServicioValidacion;
import apicuba.util.BCrypt;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Carga inicial de la base de datos:
 *  1) Catalogos predefinidos que se cargan al instalar el sistema (seccion 2.2).
 *  2) Datos de prueba de la seccion 1 del documento "Pruebas Apicuba", con el
 *     estado que exigen las condiciones de ejecucion de las 69 pruebas.
 */
public final class DatosIniciales {

    private DatosIniciales() { }

    // identificadores de los catalogos
    static final int MIEL = 1, CERA = 2, PROPOLEO = 3;
    static final int INFORMATICA = 1, RESPONSABLE = 2, CIAPI = 3, APICUBA = 4;

    public static void cargar(Connection c) throws SQLException {
        boolean auto = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            catalogos();
            datosDePrueba();
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(auto);
        }
    }

    // ------------------------------------------------------- seccion 2.2

    private static void catalogos() throws SQLException {
        String[] roles = {"Personal de Informática", "Responsable de la UEB", "Especialista CIAPI/UPR",
            "Especialista Apicuba"};
        for (int i = 0; i < roles.length; i++) BD.actualizar("INSERT INTO rol VALUES (?,?)", i + 1, roles[i]);

        String[] municipios = {"Consolación del Sur", "Guane", "La Palma", "Los Palacios", "Mantua",
            "Minas de Matahambre", "Pinar del Río", "San Juan y Martínez", "San Luis", "Sandino", "Viñales"};
        for (int i = 0; i < municipios.length; i++)
            BD.actualizar("INSERT INTO municipio VALUES (?,?)", i + 1, municipios[i]);

        BD.actualizar("INSERT INTO renglon VALUES (?,?,?)", MIEL, "Miel", new BigDecimal("30.00"));
        BD.actualizar("INSERT INTO renglon VALUES (?,?,?)", CERA, "Cera", new BigDecimal("2.00"));
        BD.actualizar("INSERT INTO renglon VALUES (?,?,?)", PROPOLEO, "Propóleo", new BigDecimal("0.50"));

        String[] motivos = {"Cantidad fuera de rango", "Período incorrecto", "Productor incorrecto",
            "Renglón incorrecto", "Registro duplicado", "Otro"};
        for (int i = 0; i < motivos.length; i++)
            BD.actualizar("INSERT INTO motivo_correccion VALUES (?,?)", i + 1, motivos[i]);
    }

    // ------------------------------------------ datos del plan de pruebas

    private static void datosDePrueba() throws SQLException {
        // Cuentas de usuario
        int jperez = usuario("Javier Pérez Molina", "88091412345", "informatica.jperez", "Apicuba2026",
                INFORMATICA, "Activo", 0);
        int lgomez = usuario("Luis Gómez Fernández", "79030512346", "ueb.lgomez", "Ueb2026pr",
                RESPONSABLE, "Activo", 0);
        int mtorres = usuario("Marta Torres Delgado", "82111712340", "ciapi.mtorres", "Ciapi2026v",
                CIAPI, "Activo", 0);
        usuario("Alina Díaz Suárez", "90062812349", "apicuba.adiaz", "Meta2030ap", APICUBA, "Activo", 0);
        usuario("Raúl Ruiz Castillo", "75120912341", "ueb.rruiz", "Ruiz2026ab", RESPONSABLE, "Inactivo", 0);
        usuario("Cuenta de Prueba Ciapi", "91010112342", "ciapi.prueba", "Prueba2026x", CIAPI, "Activo", 2);

        // Productores (municipios: 1 Consolacion del Sur, 2 Guane, 4 Los Palacios, 8 San Juan y Martinez, 11 Vinales)
        int p0102 = productor("AP-PR-0102", "70052012347", "Pedro Luis Martínez Rojas", 8, 85, "48765432");
        int p0118 = productor("AP-PR-0118", "76081512348", "Ana Delia Cabrera León", 11, 60, "48791122");
        int p0125 = productor("AP-PR-0125", "68042312344", "Reinaldo Pérez Valdés", 2, 40, null);
        int p0131 = productor("AP-PR-0131", "84070212343", "Yusleidy Hernández Pino", 1, 50, "52671430");
        productor("AP-PR-0140", "80112512345", "Osmany Rodríguez Lazo", 4, 70, null);

        // 05/2026: CON-2026-05 Validada
        List<Integer> may = lista(
            registro("REG-2026-0201", "2026-06-03T09:10", p0102, MIEL, 5, "1530.0", 85, null, false, jperez),
            registro("REG-2026-0202", "2026-06-03T09:40", p0118, MIEL, 5, "1080.0", 60, null, false, jperez),
            registro("REG-2026-0203", "2026-06-04T10:05", p0125, MIEL, 5, "640.0", 40, null, false, jperez),
            registro("REG-2026-0204", "2026-06-04T10:30", p0102, CERA, 5, "85.0", 85, null, false, jperez));
        int con05 = consolidacion("CON-2026-05", 5, 2026, "Validada", lgomez, "2026-06-10T14:00", may);
        firma(con05, mtorres, "ciapi.mtorres", "2026-06-18T11:20:00", "Datos coherentes con el período.");

        // 06/2026: CON-2026-06 Validada
        List<Integer> jun = lista(
            registro("REG-2026-0240", "2026-07-02T09:00", p0102, MIEL, 6, "1700.0", 85, null, false, jperez),
            registro("REG-2026-0241", "2026-07-02T09:25", p0118, MIEL, 6, "1200.0", 60, null, false, jperez),
            registro("REG-2026-0242", "2026-07-03T08:50", p0125, MIEL, 6, "720.0", 40, null, false, jperez),
            registro("REG-2026-0243", "2026-07-03T09:15", p0118, CERA, 6, "60.0", 60, null, false, jperez));
        int con06 = consolidacion("CON-2026-06", 6, 2026, "Validada", lgomez, "2026-07-09T15:30", jun);
        firma(con06, mtorres, "ciapi.mtorres", "2026-07-20T10:00:00", null);

        // 07/2026: CON-2026-07 Pendiente de Validacion, con REG-2026-0287 (Miel, 38,5 kg por colmena)
        List<Integer> jul = lista(
            registro("REG-2026-0286", "2026-08-04T09:05", p0102, MIEL, 7, "1615.0", 85, null, false, jperez),
            registro("REG-2026-0287", "2026-08-04T09:30", p0118, MIEL, 7, "2310.0", 60,
                    "Entrega declarada por la productora.", true, jperez),
            registro("REG-2026-0288", "2026-08-05T10:10", p0125, MIEL, 7, "760.0", 40, null, false, jperez));
        consolidacion("CON-2026-07", 7, 2026, "Pendiente de Validación", lgomez, "2026-08-11T13:45", jul);

        // 08/2026: CON-2026-08 Validada
        List<Integer> ago = lista(
            registro("REG-2026-0330", "2026-09-02T09:00", p0102, MIEL, 8, "1445.0", 85, null, false, jperez),
            registro("REG-2026-0331", "2026-09-02T09:20", p0118, MIEL, 8, "1020.0", 60, null, false, jperez),
            registro("REG-2026-0332", "2026-09-03T08:40", p0125, MIEL, 8, "600.0", 40, null, false, jperez),
            registro("REG-2026-0333", "2026-09-03T09:00", p0102, CERA, 8, "76.5", 85, null, false, jperez));
        int con08 = consolidacion("CON-2026-08", 8, 2026, "Validada", lgomez, "2026-09-10T14:10", ago);
        firma(con08, mtorres, "ciapi.mtorres", "2026-09-22T09:30:00", "Validado sin observaciones de fondo.");

        // 09/2026: sin consolidar (la consolidacion fue devuelta) y con 2 registros En Correccion
        int r375 = registro("REG-2026-0375", "2026-10-02T09:10", p0118, MIEL, 9, "1150.0", 60, null, false, jperez);
        int r376 = registro("REG-2026-0376", "2026-10-02T09:30", p0118, CERA, 9, "58.0", 60, null, false, jperez);
        int r377 = registro("REG-2026-0377", "2026-10-03T10:00", p0131, MIEL, 9, "980.0", 50, null, false, jperez);
        int con09 = consolidacion("CON-2026-09", 9, 2026, "Corrección Solicitada", lgomez, "2026-10-09T15:00",
                lista(r375, r376, r377));
        solicitud(con09, mtorres, "2026-10-16T10:40", 2,
                "Las entregas de miel y cera de la productora corresponden a agosto y no a septiembre.",
                lista(r375, r376), lista(r377));

        // 10/2026: REG-2026-0418 En Correccion (consolidacion devuelta) y registros en estado Registrado
        int r418 = registro("REG-2026-0418", "2026-11-03T09:05", p0118, MIEL, 10, "2400.0", 60,
                "Miel de floración de campanilla.", true, jperez);
        int r419 = registro("REG-2026-0419", "2026-11-03T09:25", p0118, CERA, 10, "55.0", 60, null, false, jperez);
        int con10 = consolidacion("CON-2026-10", 10, 2026, "Corrección Solicitada", lgomez, "2026-11-06T14:20",
                lista(r418, r419));
        solicitud(con10, mtorres, "2026-11-10T11:15", 1,
                "La cantidad de miel declarada supera el rendimiento esperado de las colmenas de la productora.",
                lista(r418), lista(r419));

        // Entregas tardias de septiembre, en estado Registrado
        registro("REG-2026-0420", "2026-11-11T09:00", p0131, CERA, 9, "45.0", 50, null, false, jperez);
        registro("REG-2026-0421", "2026-11-11T09:20", p0131, PROPOLEO, 9, "6.5", 50, null, false, jperez);

        // Proyecciones: Miel 2026, Propoleo 2026 y Miel 2028 (1 500,00 t)
        proyeccion(2026, MIEL, "45.00", "Programa de Desarrollo Apícola 2030", null);
        proyeccion(2026, PROPOLEO, "0.40", "Programa de Desarrollo Apícola 2030", null);
        proyeccion(2028, MIEL, "1500.00", "Programa de Desarrollo Apícola 2030", "Meta provincial aprobada.");
    }

    // ------------------------------------------------------- auxiliares

    private static List<Integer> lista(Integer... ids) {
        List<Integer> l = new ArrayList<Integer>();
        for (Integer i : ids) l.add(i);
        return l;
    }

    private static LocalDateTime f(String iso) {
        return LocalDateTime.parse(iso);
    }

    private static int usuario(String nombre, String carne, String usuario, String clave, int rol, String estado,
                               int intentos) throws SQLException {
        return BD.insertar("INSERT INTO usuario (nombre_apellidos, carne, nombre_usuario, contrasena_hash, id_rol,"
                + " estado, intentos_fallidos, fecha_creacion) VALUES (?,?,?,?,?,?,?,?)",
                nombre, carne, usuario, BCrypt.hash(clave), rol, estado, intentos, f("2026-05-04T08:00"));
    }

    private static int productor(String registro, String carne, String nombre, int municipio, int colmenas,
                                 String telefono) throws SQLException {
        return BD.insertar("INSERT INTO productor (registro_apicola, carne, nombre_apellidos, id_municipio,"
                + " cantidad_colmenas, telefono, estado) VALUES (?,?,?,?,?,?,'Activo')",
                registro, carne, nombre, municipio, colmenas, telefono);
    }

    private static int registro(String codigo, String fecha, int productor, int renglon, int mes, String kg,
                                int colmenas, String obs, boolean confirmado, int usuario) throws SQLException {
        return BD.insertar("INSERT INTO registro_produccion (codigo, fecha_entrega, id_productor, id_renglon,"
                + " periodo_mes, periodo_anio, cantidad_kg, colmenas_produccion, observaciones,"
                + " rendimiento_confirmado, estado, id_usuario_registro) VALUES (?,?,?,?,?,2026,?,?,?,?,'Registrado',?)",
                codigo, f(fecha), productor, renglon, mes, new BigDecimal(kg), colmenas, obs, confirmado, usuario);
    }

    private static int consolidacion(String codigo, int mes, int anio, String estado, int usuario, String fecha,
                                     List<Integer> registros) throws SQLException {
        int id = BD.insertar("INSERT INTO consolidacion (codigo, periodo_mes, periodo_anio, version, estado,"
                + " id_usuario_consolida, fecha_consolidacion) VALUES (?,?,?,1,?,?,?)",
                codigo, mes, anio, estado, usuario, f(fecha));
        Map<Integer, BigDecimal> totales = new LinkedHashMap<Integer, BigDecimal>();
        Map<Integer, Set<Integer>> productores = new LinkedHashMap<Integer, Set<Integer>>();
        for (Integer r : registros) {
            BD.actualizar("INSERT INTO consolidacion_registro VALUES (?,?)", id, r);
            int renglon = BD.entero("SELECT id_renglon FROM registro_produccion WHERE id_registro = ?", r);
            int prod = BD.entero("SELECT id_productor FROM registro_produccion WHERE id_registro = ?", r);
            BigDecimal kg = BD.uno("SELECT cantidad_kg FROM registro_produccion WHERE id_registro = ?",
                new BD.Mapeo<BigDecimal>() {
                    public BigDecimal mapear(java.sql.ResultSet rs) throws SQLException {
                        return rs.getBigDecimal(1);
                    }
                }, r);
            totales.put(renglon, totales.containsKey(renglon) ? totales.get(renglon).add(kg) : kg);
            if (!productores.containsKey(renglon)) productores.put(renglon, new LinkedHashSet<Integer>());
            productores.get(renglon).add(prod);
        }
        for (Map.Entry<Integer, BigDecimal> e : totales.entrySet()) {
            BD.actualizar("INSERT INTO consolidacion_total VALUES (?,?,?,?)", id, e.getKey(),
                    productores.get(e.getKey()).size(), e.getValue());
        }
        String estadoRegistros = "Validada".equals(estado) ? "Validado" : "Consolidado";
        for (Integer r : registros) {
            BD.actualizar("UPDATE registro_produccion SET estado = ? WHERE id_registro = ?", estadoRegistros, r);
        }
        return id;
    }

    private static void firma(int idConsolidacion, int usuario, String nombreUsuario, String fecha, String obs)
            throws SQLException {
        Consolidacion c = ConsolidacionDAO.porId(idConsolidacion);
        LocalDateTime fh = f(fecha);
        String codigo = ServicioValidacion.codigoVerificacion(c, ConsolidacionDAO.totales(idConsolidacion),
                nombreUsuario, fh);
        ConsolidacionDAO.insertarFirma(idConsolidacion, usuario, fh, obs, codigo);
    }

    private static void solicitud(int idConsolidacion, int usuario, String fecha, int motivo, String descripcion,
                                  List<Integer> senalados, List<Integer> liberados) throws SQLException {
        int id = ConsolidacionDAO.insertarSolicitud(idConsolidacion, usuario, f(fecha), motivo, descripcion);
        for (Integer r : senalados) {
            ConsolidacionDAO.insertarRegistroSenalado(id, r);
            RegistroDAO.cambiarEstado(r, "En Corrección");
        }
        for (Integer r : liberados) RegistroDAO.cambiarEstado(r, "Registrado");
    }

    private static void proyeccion(int anio, int renglon, String t, String documento, String obs)
            throws SQLException {
        BD.actualizar("INSERT INTO proyeccion (anio, id_renglon, produccion_t, documento_referencia, observaciones)"
                + " VALUES (?,?,?,?,?)", anio, renglon, new BigDecimal(t), documento, obs);
    }
}
