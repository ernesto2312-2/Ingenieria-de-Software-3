package apicuba.negocio;

import apicuba.datos.BD;
import apicuba.datos.CatalogoDAO;
import apicuba.datos.Conexion;
import apicuba.datos.ConsolidacionDAO;
import apicuba.datos.RegistroDAO;
import apicuba.datos.TrazaDAO;
import apicuba.datos.UsuarioDAO;
import apicuba.modelo.Consolidacion;
import apicuba.modelo.Item;
import apicuba.modelo.RegistroProduccion;
import apicuba.modelo.Usuario;
import apicuba.util.BCrypt;
import apicuba.util.Formato;
import apicuba.util.Texto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CUS-03 Validar Informacion de Produccion (S12, S13) y su extension
 * CUS-05 Solicitar Correccion de Datos (S14). Metodos MV-7, MV-9, MV-11 y MV-12.
 */
public final class ServicioValidacion {

    public static final String SIN_SELECCION = "Debe seleccionar una consolidación pendiente de validación.";
    public static final String CONTRASENA_INCORRECTA = "La contraseña no es correcta. La validación no fue firmada.";

    private ServicioValidacion() { }

    public static List<Consolidacion> pendientes() throws SQLException {
        return ConsolidacionDAO.pendientes();
    }

    /** Cantidad que se muestra entre parentesis en la opcion 1 del menu S12. */
    public static int contarPendientes() throws SQLException {
        return ConsolidacionDAO.contarPendientes();
    }

    public static List<RegistroProduccion> registros(Consolidacion c) throws SQLException {
        return RegistroDAO.deConsolidacion(c.id);
    }

    /** MV-11 paso 1: totales por renglon de los registros de la consolidacion (formula de MV-10 paso 4). */
    public static Map<String, BigDecimal> totales(List<RegistroProduccion> registros) throws SQLException {
        Map<String, BigDecimal> t = new LinkedHashMap<String, BigDecimal>();
        for (Item r : CatalogoDAO.renglones()) {
            BigDecimal suma = null;
            for (RegistroProduccion reg : registros) {
                if (reg.idRenglon == r.id) suma = (suma == null ? reg.cantidadKg : suma.add(reg.cantidadKg));
            }
            if (suma != null) t.put(r.nombre, suma);
        }
        return t;
    }

    /**
     * Lineas 6 a 8 del curso normal de CUS-03: comprueba la seleccion, las observaciones
     * (TL-1) y la contrasena (MV-9). Devuelve el texto de la confirmacion de la firma.
     */
    public static String prepararFirma(Consolidacion c, String observaciones, String contrasena)
            throws ValidacionException, SQLException {
        // 6. Consolidacion seleccionada y observaciones
        if (c == null) throw new ValidacionException(SIN_SELECCION);
        Validaciones.observaciones(Texto.normalizar(observaciones, true), 500);

        // 7. Contrasena escrita y correcta (misma regla de bloqueo que CUS-06)
        if (contrasena == null || contrasena.isEmpty()) {
            throw new ValidacionException("Debe escribir su contraseña para firmar la validación.");
        }
        Usuario u = UsuarioDAO.porId(Sesion.id());
        if (!BCrypt.verificar(contrasena, u.contrasenaHash)) {
            int intentos = u.intentosFallidos + 1;
            TrazaDAO.anotar(u.id, u.nombreUsuario, "Intento fallido de firma", "consolidacion", c.codigo, null, null);
            if (intentos >= 3) {
                UsuarioDAO.cambiarEstado(u.id, "Inactivo", 3);
                TrazaDAO.anotar(u.id, u.nombreUsuario, "Desactivación", "usuario", u.nombreUsuario,
                        "Activo", "Inactivo (3 intentos fallidos)");
                throw new ValidacionException(CONTRASENA_INCORRECTA, true);
            }
            UsuarioDAO.cambiarIntentos(u.id, intentos);
            throw new ValidacionException(CONTRASENA_INCORRECTA);
        }
        UsuarioDAO.cambiarIntentos(u.id, 0);

        // 8. Confirmacion
        return "¿Desea aprobar y firmar la consolidación " + c.codigo + "? Esta acción no se puede deshacer.";
    }

    /** Lineas 10 a 12: firma, consolidacion Validada y registros Validado en una transaccion (MV-11 paso 6). */
    public static void firmar(Consolidacion c, String observaciones) throws ValidacionException, SQLException {
        Consolidacion actual = ConsolidacionDAO.porId(c.id);
        if (actual == null || !ConsolidacionDAO.PENDIENTE.equals(actual.estado)) {
            throw new ValidacionException(SIN_SELECCION);
        }
        String obs = Texto.normalizar(observaciones, true);
        Connection con = BD.con();
        Conexion.iniciarTransaccion(con);
        try {
            LocalDateTime ahora = LocalDateTime.now().withNano(0);
            String codigoVerif = codigoVerificacion(actual, ConsolidacionDAO.totales(actual.id),
                    Sesion.nombreUsuario(), ahora);
            ConsolidacionDAO.insertarFirma(actual.id, Sesion.id(), ahora, obs, codigoVerif);
            ConsolidacionDAO.cambiarEstado(actual.id, ConsolidacionDAO.VALIDADA);
            ConsolidacionDAO.cambiarEstadoRegistros(actual.id, ServicioRegistro.VALIDADO);
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Firma", "consolidacion", actual.codigo,
                    ConsolidacionDAO.PENDIENTE, ConsolidacionDAO.VALIDADA + "; codigo=" + codigoVerif);
            Conexion.confirmar(con);
        } catch (SQLException e) {
            Conexion.revertir(con);
            throw e;
        } catch (RuntimeException e) {
            Conexion.revertir(con);
            throw e;
        }
    }

    /**
     * MV-11 paso 5: SHA-256 (hexadecimal minusculo) de
     * codigo|AAAA-MM|renglon=total_kg;...|usuario|AAAA-MM-DDTHH:MM:SS
     * con los totales en orden alfabetico del renglon.
     */
    public static String codigoVerificacion(Consolidacion c, List<Object[]> totalesAlfabeticos, String usuario,
                                            LocalDateTime fecha) {
        StringBuilder t = new StringBuilder();
        for (Object[] fila : totalesAlfabeticos) {
            if (t.length() > 0) t.append(';');
            t.append(fila[0]).append('=').append(((BigDecimal) fila[1]).setScale(1, RoundingMode.HALF_UP).toPlainString());
        }
        String cadena = c.codigo + "|" + c.anio + "-" + String.format("%02d", c.mes) + "|" + t + "|" + usuario
                + "|" + Formato.fechaHoraFirma(fecha);
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(cadena.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : h) hex.append(String.format("%02x", b & 0xff));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // ------------------------------------------------------------ CUS-05

    public static List<Item> motivos() throws SQLException {
        return CatalogoDAO.motivos();
    }

    /**
     * CUS-05, lineas 3 a 8: valida la solicitud (MV-12) y devuelve la consolidacion
     * a la UEB en una sola transaccion.
     */
    public static void solicitarCorreccion(Consolidacion c, List<RegistroProduccion> marcados, Item motivo,
                                           String descripcion) throws ValidacionException, SQLException {
        // 3. Al menos un registro marcado y motivo elegido
        if (marcados == null || marcados.isEmpty()) {
            throw new ValidacionException("Debe señalar al menos un registro con datos inconsistentes.");
        }
        Validaciones.obligatorios(motivo);
        // 4. Descripcion del error, perfil TL-2
        String desc = Texto.normalizar(descripcion, true);
        Validaciones.descripcionError(desc);

        Consolidacion actual = ConsolidacionDAO.porId(c.id);
        if (actual == null || !ConsolidacionDAO.PENDIENTE.equals(actual.estado)) {
            throw new ValidacionException(SIN_SELECCION);
        }
        List<Integer> deLaConsolidacion = new ArrayList<Integer>();
        for (RegistroProduccion r : RegistroDAO.deConsolidacion(actual.id)) deLaConsolidacion.add(r.id);

        Connection con = BD.con();
        Conexion.iniciarTransaccion(con);
        try {
            // 5. Consolidacion en Correccion Solicitada y solicitud guardada
            ConsolidacionDAO.cambiarEstado(actual.id, ConsolidacionDAO.CORRECCION);
            int idSolicitud = ConsolidacionDAO.insertarSolicitud(actual.id, Sesion.id(), LocalDateTime.now(),
                    motivo.id, desc);
            // 6. Registros marcados En Correccion y los demas Registrado
            ConsolidacionDAO.cambiarEstadoRegistros(actual.id, ServicioRegistro.REGISTRADO);
            StringBuilder senalados = new StringBuilder();
            for (RegistroProduccion r : marcados) {
                if (!deLaConsolidacion.contains(r.id)) continue; // regla 8.3
                ConsolidacionDAO.insertarRegistroSenalado(idSolicitud, r.id);
                RegistroDAO.cambiarEstado(r.id, ServicioRegistro.EN_CORRECCION);
                if (senalados.length() > 0) senalados.append(", ");
                senalados.append(r.codigo);
            }
            // 7. Traza (el aviso de S10 se obtiene de las consolidaciones en Correccion Solicitada)
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Solicitud de corrección", "consolidacion",
                    actual.codigo, ConsolidacionDAO.PENDIENTE, ConsolidacionDAO.CORRECCION + "; motivo="
                            + motivo.nombre + "; registros=" + senalados);
            Conexion.confirmar(con);
        } catch (SQLException e) {
            Conexion.revertir(con);
            throw e;
        } catch (RuntimeException e) {
            Conexion.revertir(con);
            throw e;
        }
    }
}
