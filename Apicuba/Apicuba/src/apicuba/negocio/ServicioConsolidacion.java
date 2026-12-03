package apicuba.negocio;

import apicuba.datos.BD;
import apicuba.datos.CatalogoDAO;
import apicuba.datos.Conexion;
import apicuba.datos.ConsolidacionDAO;
import apicuba.datos.ProductorDAO;
import apicuba.datos.RegistroDAO;
import apicuba.datos.TrazaDAO;
import apicuba.modelo.Consolidacion;
import apicuba.modelo.Item;
import apicuba.modelo.Productor;
import apicuba.modelo.RegistroProduccion;
import apicuba.modelo.SolicitudCorreccion;
import apicuba.util.Formato;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** CUS-02 Consolidar Informacion de Produccion (pantallas S10 y S11). Metodo MV-10. */
public final class ServicioConsolidacion {

    /** Fila del detalle por productor (S11-E). */
    public static final class FilaDetalle {
        public final String registroApicola;
        public final String productor;
        public final String municipio;
        public final Map<Integer, BigDecimal> kgPorRenglon = new LinkedHashMap<Integer, BigDecimal>();

        FilaDetalle(String registroApicola, String productor, String municipio) {
            this.registroApicola = registroApicola;
            this.productor = productor;
            this.municipio = municipio;
        }
    }

    /** Consolidacion calculada en pantalla, todavia sin guardar. */
    public static final class Calculo {
        public int mes;
        public int anio;
        public List<Item> renglones;
        public final Map<Integer, Integer> productoresPorRenglon = new LinkedHashMap<Integer, Integer>();
        public final Map<Integer, BigDecimal> totalKgPorRenglon = new LinkedHashMap<Integer, BigDecimal>();
        public final List<FilaDetalle> detalle = new ArrayList<FilaDetalle>();
        public final List<Productor> sinRegistro = new ArrayList<Productor>();
        public final List<RegistroProduccion> registros = new ArrayList<RegistroProduccion>();
        public boolean integridadCorrecta;
    }

    private ServicioConsolidacion() { }

    /** Avisos de correccion del menu S10 (elemento E). */
    public static List<String> avisosDeCorreccion() throws SQLException {
        List<String> avisos = new ArrayList<String>();
        for (SolicitudCorreccion s : ConsolidacionDAO.avisosDeCorreccion()) {
            avisos.add("Corrección solicitada en " + s.codigoConsolidacion + ": " + s.registrosSenalados
                    + " registros señalados. Motivo: " + s.motivo);
        }
        return avisos;
    }

    /** Lineas 4 a 9 del curso normal: valida el periodo y calcula la consolidacion sin guardarla. */
    public static Calculo calcular(Integer mes, Integer anio) throws ValidacionException, SQLException {
        // 4. Mes y anio seleccionados y periodo no futuro (MV-5)
        Validaciones.obligatorios(mes, anio);
        Validaciones.periodoNoFuturo(mes, anio);

        // 5. Sin consolidacion Pendiente o Validada y sin registros En Correccion (MV-10 pasos 1 y 2)
        if (ConsolidacionDAO.periodoCerrado(mes, anio)) {
            throw new ValidacionException("El período " + Formato.periodo(mes, anio)
                    + " ya tiene una consolidación pendiente de validación o validada.");
        }
        int enCorreccion = RegistroDAO.contarDelPeriodo(mes, anio, ServicioRegistro.EN_CORRECCION);
        if (enCorreccion > 0) {
            throw new ValidacionException("Existen " + enCorreccion
                    + " registros en corrección para el período. Deben corregirse antes de consolidar.");
        }

        // 6. Registros en estado Registrado del periodo (MV-10 paso 3; caso de uso incluido CUS-01)
        List<RegistroProduccion> registros = RegistroDAO.delPeriodo(mes, anio, ServicioRegistro.REGISTRADO);
        if (registros.isEmpty()) {
            throw new ValidacionException(
                    "No existen registros de producción pendientes de consolidar para el período seleccionado.");
        }

        Calculo c = new Calculo();
        c.mes = mes;
        c.anio = anio;
        c.renglones = CatalogoDAO.renglones();
        c.registros.addAll(registros);

        // 7. Por renglon: productores distintos y total en kg (MV-10 paso 4)
        for (Item r : c.renglones) {
            Set<Integer> productores = new HashSet<Integer>();
            BigDecimal total = BigDecimal.ZERO;
            for (RegistroProduccion reg : registros) {
                if (reg.idRenglon == r.id) {
                    productores.add(reg.idProductor);
                    total = total.add(reg.cantidadKg);
                }
            }
            if (!productores.isEmpty()) {
                c.productoresPorRenglon.put(r.id, productores.size());
                c.totalKgPorRenglon.put(r.id, total);
            }
        }

        // 8. Detalle por productor (paso 5) ordenado por municipio y nombre, y productores sin registro (paso 6)
        Map<Integer, FilaDetalle> filas = new LinkedHashMap<Integer, FilaDetalle>();
        for (RegistroProduccion reg : registros) {
            FilaDetalle f = filas.get(reg.idProductor);
            if (f == null) {
                f = new FilaDetalle(reg.registroApicola, reg.productor, reg.municipio);
                filas.put(reg.idProductor, f);
            }
            BigDecimal previo = f.kgPorRenglon.get(reg.idRenglon);
            f.kgPorRenglon.put(reg.idRenglon, previo == null ? reg.cantidadKg : previo.add(reg.cantidadKg));
        }
        c.detalle.addAll(filas.values());
        Collections.sort(c.detalle, new Comparator<FilaDetalle>() {
            public int compare(FilaDetalle a, FilaDetalle b) {
                int m = a.municipio.compareTo(b.municipio);
                return m != 0 ? m : a.productor.compareTo(b.productor);
            }
        });
        for (Productor p : ProductorDAO.activosPorMunicipio()) {
            if (!filas.containsKey(p.id)) c.sinRegistro.add(p);
        }

        // 9. Control de integridad (paso 7): la suma del detalle es igual al total de cada renglon
        c.integridadCorrecta = true;
        for (Map.Entry<Integer, BigDecimal> e : c.totalKgPorRenglon.entrySet()) {
            BigDecimal suma = BigDecimal.ZERO;
            for (FilaDetalle f : c.detalle) {
                BigDecimal v = f.kgPorRenglon.get(e.getKey());
                if (v != null) suma = suma.add(v);
            }
            if (suma.compareTo(e.getValue()) != 0) c.integridadCorrecta = false;
        }
        if (!c.integridadCorrecta) {
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Incidencia de integridad", "consolidacion",
                    "CON-" + anio + "-" + String.format("%02d", mes), null,
                    "La suma del detalle por productor no coincide con el total del renglón");
        }
        return c;
    }

    /** Mensaje de confirmacion del curso alterno 6, o null si todos los productores activos reportaron. */
    public static String confirmacionSinRegistro(Calculo c) {
        if (c.sinRegistro.isEmpty()) return null;
        return "Hay " + c.sinRegistro.size()
                + " productores activos sin registro en el período. ¿Desea enviar la consolidación de todos modos?";
    }

    /**
     * Lineas 11 a 13 (y curso alterno 4): guarda la consolidacion en una sola
     * transaccion (MV-10 paso 8). Devuelve el codigo de la consolidacion.
     */
    public static String enviarAValidacion(Calculo calculado) throws ValidacionException, SQLException {
        // se repiten los controles con los datos actuales antes de guardar
        Calculo c = calcular(calculado.mes, calculado.anio);
        // MV-10 paso 7: sin el control de integridad superado no se envia (el boton queda deshabilitado)
        if (!c.integridadCorrecta) return null;

        Connection con = BD.con();
        Conexion.iniciarTransaccion(con);
        try {
            Consolidacion devuelta = ConsolidacionDAO.conCorreccionSolicitada(c.mes, c.anio);
            int version = ConsolidacionDAO.ultimaVersion(c.mes, c.anio) + 1;
            String codigo = "CON-" + c.anio + "-" + String.format("%02d", c.mes)
                    + (version > 1 ? "-" + (char) ('A' + version - 1) : "");
            LocalDateTime ahora = LocalDateTime.now();
            // 11. Consolidacion con sus totales por renglon y la relacion de registros incluidos
            int id = ConsolidacionDAO.insertar(codigo, c.mes, c.anio, version, Sesion.id(), ahora);
            for (Map.Entry<Integer, BigDecimal> e : c.totalKgPorRenglon.entrySet()) {
                ConsolidacionDAO.insertarTotal(id, e.getKey(), c.productoresPorRenglon.get(e.getKey()), e.getValue());
            }
            for (RegistroProduccion r : c.registros) {
                ConsolidacionDAO.insertarRegistro(id, r.id);
            }
            // 12. Los registros incluidos pasan a Consolidado
            ConsolidacionDAO.cambiarEstadoRegistros(id, ServicioRegistro.CONSOLIDADO);
            // curso alterno 4: la consolidacion devuelta pasa a Sustituida
            if (devuelta != null) {
                ConsolidacionDAO.cambiarEstado(devuelta.id, ConsolidacionDAO.SUSTITUIDA);
                TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Sustitución", "consolidacion",
                        devuelta.codigo, ConsolidacionDAO.CORRECCION, ConsolidacionDAO.SUSTITUIDA);
            }
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Consolidación", "consolidacion", codigo, null,
                    "periodo=" + Formato.periodo(c.mes, c.anio) + "; registros=" + c.registros.size()
                            + "; estado=" + ConsolidacionDAO.PENDIENTE);
            Conexion.confirmar(con);
            // 13.
            return codigo;
        } catch (SQLException e) {
            Conexion.revertir(con);
            throw e;
        } catch (RuntimeException e) {
            Conexion.revertir(con);
            throw e;
        }
    }
}
