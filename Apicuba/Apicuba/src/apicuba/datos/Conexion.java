package apicuba.datos;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Conexion unica a la base de datos embebida (Apache Derby).
 * La base se guarda en la carpeta "datos" junto a la aplicacion. Si no existe,
 * se crea con el esquema de la seccion 8, los catalogos de la seccion 2.2 y
 * los datos del documento de pruebas (seccion 1 de "Pruebas Apicuba").
 */
public final class Conexion {

    private static Connection conexion;

    private Conexion() { }

    public static synchronized Connection obtener() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            String ruta = System.getProperty("apicuba.bd",
                    new File(carpetaAplicacion(), "datos" + File.separator + "apicuba").getPath());
            File carpeta = new File(ruta).getAbsoluteFile().getParentFile();
            if (carpeta != null) carpeta.mkdirs();
            System.setProperty("derby.stream.error.file",
                    new File(carpeta, "derby.log").getAbsolutePath());
            conexion = DriverManager.getConnection("jdbc:derby:" + ruta + ";create=true");
            conexion.setAutoCommit(true);
            if (!existeEsquema(conexion)) {
                EsquemaBD.crear(conexion);
                DatosIniciales.cargar(conexion);
            }
        }
        return conexion;
    }

    /** Carpeta del Apicuba.jar; si se ejecuta desde un IDE, la carpeta de trabajo. */
    private static File carpetaAplicacion() {
        try {
            File origen = new File(Conexion.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (origen.isFile()) return origen.getParentFile();
        } catch (Exception e) {
            // se usa la carpeta de trabajo
        }
        return new File(System.getProperty("user.dir"));
    }

    private static boolean existeEsquema(Connection c) throws SQLException {
        ResultSet rs = c.getMetaData().getTables(null, null, "USUARIO", null);
        try {
            return rs.next();
        } finally {
            rs.close();
        }
    }

    public static synchronized void cerrar() {
        try {
            if (conexion != null) conexion.close();
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException e) {
            // Derby informa el cierre correcto con una excepcion (SQLState XJ015)
        }
        conexion = null;
    }

    /** Inicia una transaccion (los cambios que afectan a varias tablas, seccion 2.7). */
    public static void iniciarTransaccion(Connection c) throws SQLException {
        c.setAutoCommit(false);
    }

    public static void confirmar(Connection c) throws SQLException {
        c.commit();
        c.setAutoCommit(true);
    }

    public static void revertir(Connection c) {
        try {
            c.rollback();
            c.setAutoCommit(true);
        } catch (SQLException e) {
            // sin accion: la conexion ya no tiene una transaccion activa
        }
    }
}
