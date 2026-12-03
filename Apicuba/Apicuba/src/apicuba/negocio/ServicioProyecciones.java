package apicuba.negocio;

import apicuba.datos.BD;
import apicuba.datos.ProyeccionDAO;
import apicuba.datos.TrazaDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Proyeccion;
import apicuba.util.Texto;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** CUS-09 Gestionar Proyecciones 2030 (pantallas S17 y S18). */
public final class ServicioProyecciones {

    private ServicioProyecciones() { }

    /** Anios del filtro de S17: 2026 a 2030. */
    public static List<Integer> aniosProyeccion() {
        List<Integer> l = new ArrayList<Integer>();
        for (int a = 2026; a <= 2030; a++) l.add(a);
        return l;
    }

    /** Anios del formulario S18: desde el anio en curso hasta 2030. */
    public static List<Integer> aniosEditables() {
        List<Integer> l = new ArrayList<Integer>();
        for (int a = Math.max(2026, LocalDate.now().getYear()); a <= 2030; a++) l.add(a);
        return l;
    }

    /** Las proyecciones de anios anteriores al anio en curso no se modifican (S17-F y S17-G). */
    public static boolean editable(Proyeccion p) {
        return p.anio >= LocalDate.now().getYear();
    }

    /** Lineas 3 y 4. */
    public static List<Proyeccion> listar(Item renglon, Integer anio) throws SQLException {
        return ProyeccionDAO.listar(renglon == null ? 0 : renglon.id, anio == null ? 0 : anio);
    }

    /**
     * Lineas 8 a 12 (registro) y curso alterno 5 (edicion). Si id es 0 se crea
     * una proyeccion nueva. Devuelve el mensaje de exito.
     */
    public static String guardar(int id, Integer anio, Item renglon, String produccion, String documento,
                                 String observaciones) throws ValidacionException, SQLException {
        boolean edicion = id != 0;
        String prod = Texto.normalizar(produccion, false);
        String doc = Texto.normalizar(documento, false);
        String obs = Texto.normalizar(observaciones, true);

        // 8. Campos obligatorios A a D
        Validaciones.obligatorios(anio, renglon, prod, doc);

        // 9. No existe otra proyeccion del mismo renglon y anio (MV-6)
        if (ProyeccionDAO.contarDuplicados(anio, renglon.id, id) > 0) {
            throw new ValidacionException("Ya existe una proyección de " + renglon.nombre + " para el año " + anio + ".");
        }

        // 10. Produccion (MV-3), documento (TL-3) y observaciones (TL-1)
        BigDecimal t = Validaciones.produccionT(prod);
        if (t == null) {
            throw new ValidacionException("La producción proyectada debe ser un número mayor que 0 y menor que "
                    + "10 000, con dos decimales como máximo.");
        }
        Validaciones.documentoReferencia(doc);
        Validaciones.observaciones(obs, 300);

        Proyeccion p = new Proyeccion();
        p.id = id;
        p.anio = anio;
        p.idRenglon = renglon.id;
        p.renglon = renglon.nombre;
        p.produccionT = t;
        p.documentoReferencia = doc;
        p.observaciones = obs;
        String objeto = renglon.nombre + " " + anio;
        try {
            if (edicion) {
                Proyeccion anterior = ProyeccionDAO.porAnioRenglon(anio, renglon.id);
                ProyeccionDAO.actualizar(p);
                TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Edición", "proyeccion", objeto,
                        describir(anterior), describir(p));
                return "Se actualizó exitosamente";
            }
            ProyeccionDAO.insertar(p);
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Registro", "proyeccion", objeto, null, describir(p));
            // 12.
            return "Se registró exitosamente la proyección de " + renglon.nombre + " para " + anio;
        } catch (SQLException e) {
            if (BD.esDuplicado(e)) {
                throw new ValidacionException("Ya existe una proyección de " + renglon.nombre + " para el año " + anio + ".");
            }
            throw e;
        }
    }

    /** Curso alterno 6: eliminacion fisica; el valor eliminado queda en la traza. */
    public static void eliminar(Proyeccion p) throws SQLException {
        ProyeccionDAO.eliminar(p.id);
        TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Eliminación", "proyeccion", p.renglon + " " + p.anio,
                describir(p), null);
    }

    private static String describir(Proyeccion p) {
        if (p == null) return null;
        return "anio=" + p.anio + "; renglon=" + p.renglon + "; produccion_t=" + p.produccionT.toPlainString()
                + "; documento=" + p.documentoReferencia + "; observaciones="
                + (p.observaciones == null ? "" : p.observaciones);
    }
}
