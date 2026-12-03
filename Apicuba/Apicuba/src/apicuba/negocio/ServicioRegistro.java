package apicuba.negocio;

import apicuba.datos.BD;
import apicuba.datos.ConsolidacionDAO;
import apicuba.datos.ProductorDAO;
import apicuba.datos.RegistroDAO;
import apicuba.datos.TrazaDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Productor;
import apicuba.modelo.RegistroProduccion;
import apicuba.util.Formato;
import apicuba.util.Texto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** CUS-01 Registrar Datos de Produccion (pantallas S07, S08 y S09). */
public final class ServicioRegistro {

    public static final String REGISTRADO = "Registrado";
    public static final String CONSOLIDADO = "Consolidado";
    public static final String EN_CORRECCION = "En Corrección";
    public static final String VALIDADO = "Validado";

    /** Resultado de validar el formulario S08: el registro listo y, si hace falta, la confirmacion MV-7. */
    public static final class Resultado {
        public final RegistroProduccion registro;
        public final String confirmacion;

        Resultado(RegistroProduccion registro, String confirmacion) {
            this.registro = registro;
            this.confirmacion = confirmacion;
        }
    }

    private ServicioRegistro() { }

    /** Listado de S07 (filtros A, B y C). */
    public static List<RegistroProduccion> listar(Integer mes, Integer anio, Item renglon, String estado)
            throws ValidacionException, SQLException {
        if (mes == null || anio == null) throw new ValidacionException("Debe seleccionar el período a consultar.");
        return RegistroDAO.listar(mes, anio, renglon == null ? 0 : renglon.id, estado);
    }

    /** Codigo que se muestra al abrir S08 (REG-AAAA-NNNN con el anio en curso). */
    public static String codigoNuevo() throws SQLException {
        return RegistroDAO.siguienteCodigo(LocalDate.now().getYear());
    }

    public static List<Productor> productoresActivos() throws SQLException {
        return ProductorDAO.activos();
    }

    /** Motivo y descripcion de la solicitud que devolvio el registro (subtitulo de S08). */
    public static String[] motivoCorreccion(RegistroProduccion r) throws SQLException {
        return EN_CORRECCION.equals(r.estado) ? RegistroDAO.ultimaSolicitud(r.id) : null;
    }

    /**
     * Lineas 6 a 10 del curso normal (y curso alterno 8 al corregir).
     * idRegistro es 0 para un registro nuevo.
     */
    public static Resultado validar(int idRegistro, LocalDateTime fechaEntrega, Productor productor, Item renglon,
                                    Integer mes, Integer anio, String cantidad, String colmenas,
                                    String observaciones) throws ValidacionException, SQLException {
        String cant = Texto.normalizar(cantidad, false);
        String col = Texto.normalizar(colmenas, false);
        String obs = Texto.normalizar(observaciones, true);

        // 6. Campos obligatorios C a H (MV-1)
        Validaciones.obligatorios(productor, renglon, mes, anio, cant, col);

        // 7. Periodo no futuro y no consolidado (MV-5)
        Validaciones.periodoNoFuturo(mes, anio);
        if (ConsolidacionDAO.periodoCerrado(mes, anio)) {
            throw new ValidacionException("El período " + Formato.periodo(mes, anio) + " ya fue consolidado. "
                    + "Los cambios solo pueden hacerse mediante una solicitud de corrección.");
        }

        // 8. Cantidad (MV-3), colmenas (MV-4, tope leido de la base de datos) y observaciones (TL-1)
        BigDecimal kg = Validaciones.cantidadKg(cant);
        if (kg == null) {
            throw new ValidacionException("La cantidad debe ser un número mayor que 0 y menor que 100 000, "
                    + "con un decimal como máximo.");
        }
        Productor p = ProductorDAO.porId(productor.id);
        Integer colmenasProd = Validaciones.enteroEnRango(col, 1, p.cantidadColmenas);
        if (colmenasProd == null) {
            throw new ValidacionException("Las colmenas en producción deben ser un número entero entre 1 y "
                    + p.cantidadColmenas + ", cantidad registrada para el productor.");
        }
        Validaciones.observaciones(obs, 300);

        // 9. Registro duplicado (MV-6); al corregir se excluye el propio registro
        if (RegistroDAO.contarDuplicados(p.id, renglon.id, mes, anio, idRegistro) > 0) {
            throw new ValidacionException("Ya existe un registro de " + renglon.nombre + " del productor para el período "
                    + Formato.periodo(mes, anio) + ".");
        }

        RegistroProduccion r = new RegistroProduccion();
        r.id = idRegistro;
        r.fechaEntrega = fechaEntrega;
        r.idProductor = p.id;
        r.idRenglon = renglon.id;
        r.renglon = renglon.nombre;
        r.umbral = renglon.umbral;
        r.mes = mes;
        r.anio = anio;
        r.cantidadKg = kg;
        r.colmenasProduccion = colmenasProd;
        r.observaciones = obs;
        r.estado = REGISTRADO;
        r.idUsuarioRegistro = Sesion.id();

        // 10. Rendimiento atipico (MV-7): se compara sin redondear
        String confirmacion = null;
        if (r.superaUmbral()) {
            confirmacion = "El rendimiento de " + Formato.kg(r.rendimiento().setScale(1, RoundingMode.HALF_UP))
                    + " kg por colmena supera el valor de referencia de " + Formato.sinCeros(renglon.umbral)
                    + " kg para " + renglon.nombre + ". ¿Desea guardar el registro de todos modos?";
        }
        return new Resultado(r, confirmacion);
    }

    /**
     * Linea 11: almacena (o corrige) el registro en estado Registrado y anota la traza.
     * Recibe el resultado de validar(). Devuelve el id del registro.
     */
    public static int guardar(Resultado res, boolean rendimientoConfirmado) throws ValidacionException, SQLException {
        RegistroProduccion r = res.registro;
        r.rendimientoConfirmado = rendimientoConfirmado && r.superaUmbral();
        try {
            if (r.id == 0) {
                r.codigo = codigoNuevo();
                r.id = RegistroDAO.insertar(r);
                TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Registro", "registro_produccion", r.codigo,
                        null, describir(RegistroDAO.porId(r.id)));
            } else {
                RegistroProduccion anterior = RegistroDAO.porId(r.id);
                if (!REGISTRADO.equals(anterior.estado) && !EN_CORRECCION.equals(anterior.estado)) {
                    throw new ValidacionException("El período " + Formato.periodo(anterior.mes, anterior.anio)
                            + " ya fue consolidado. Los cambios solo pueden hacerse mediante una solicitud de corrección.");
                }
                RegistroDAO.corregir(r);
                TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Corrección", "registro_produccion",
                        anterior.codigo, describir(anterior), describir(RegistroDAO.porId(r.id)));
            }
        } catch (SQLException e) {
            if (BD.esDuplicado(e)) {
                throw new ValidacionException("Ya existe un registro de " + r.renglon + " del productor para el período "
                        + Formato.periodo(r.mes, r.anio) + ".");
            }
            throw e;
        }
        return r.id;
    }

    public static RegistroProduccion obtener(int id) throws SQLException {
        return RegistroDAO.porId(id);
    }

    private static String describir(RegistroProduccion r) {
        return "productor=" + r.registroApicola + "; renglon=" + r.renglon + "; periodo="
                + Formato.periodo(r.mes, r.anio) + "; cantidad_kg=" + r.cantidadKg.toPlainString()
                + "; colmenas=" + r.colmenasProduccion + "; observaciones="
                + (r.observaciones == null ? "" : r.observaciones) + "; estado=" + r.estado;
    }
}
