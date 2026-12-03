package apicuba.negocio;

import apicuba.datos.BD;
import apicuba.datos.ProductorDAO;
import apicuba.datos.TrazaDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Productor;
import apicuba.util.Texto;

import java.sql.SQLException;
import java.util.List;

/** CUS-08 Gestionar Productores (pantallas S05 y S06). */
public final class ServicioProductores {

    public static final String CON_PENDIENTES =
            "No puede dar de baja a un productor con registros pendientes de consolidar o corregir.";

    private ServicioProductores() { }

    /** Lineas 3 y 4: filtra el listado (S05). */
    public static List<Productor> listar(String criterio, Item municipio) throws SQLException {
        return ProductorDAO.listar(Texto.normalizar(criterio, false), municipio == null ? 0 : municipio.id);
    }

    /**
     * Lineas 8 a 13 (registro) y curso alterno 5 (edicion). Si id es 0 se crea
     * un productor nuevo. Devuelve el mensaje de exito.
     */
    public static String guardar(int id, String registroApicola, String carne, String nombreApellidos,
                                 Item municipio, String colmenas, String telefono, String estado)
            throws ValidacionException, SQLException {
        boolean edicion = id != 0;
        String reg = Texto.normalizar(registroApicola, false);
        String ci = Texto.normalizar(carne, false);
        String nombre = Texto.normalizar(nombreApellidos, false);
        String col = Texto.normalizar(colmenas, false);
        String tel = Texto.normalizar(telefono, false);

        // 8. Campos obligatorios (A a E)
        Validaciones.obligatorios(reg, ci, nombre, municipio, col);

        // 9. Registro apicola AP-PR-NNNN y unico (MV-8, MV-6)
        if (!edicion) {
            if (!Validaciones.registroApicolaValido(reg))
                throw new ValidacionException("El número de registro apícola debe tener el formato AP-PR-NNNN.");
            if (ProductorDAO.contarRegistro(reg, id) > 0)
                throw new ValidacionException("Ya existe un productor con ese número de registro apícola.");
        }

        // 10. Carne valido y no repetido; nombre de 3 a 80 letras (MV-2, MV-6, MV-8)
        if (!Validaciones.carneValido(ci)) throw new ValidacionException(Validaciones.CARNE_INVALIDO);
        if (ProductorDAO.contarCarne(ci, id) > 0)
            throw new ValidacionException("Ya existe un productor registrado con ese carné de identidad.");
        if (!Validaciones.nombreValido(nombre)) throw new ValidacionException(Validaciones.NOMBRE_INVALIDO);

        // 11. Colmenas entre 1 y 5 000 (MV-4) y telefono TL-5
        Integer cantidad = Validaciones.enteroEnRango(col, 1, 5000);
        if (cantidad == null)
            throw new ValidacionException("La cantidad de colmenas debe ser un número entero entre 1 y 5 000.");
        String digitos = null;
        if (tel != null) {
            digitos = Validaciones.telefono(tel);
            if (digitos == null)
                throw new ValidacionException("El teléfono debe tener 8 dígitos; solo se admiten dígitos y espacios entre grupos.");
        }

        Productor anterior = edicion ? ProductorDAO.porId(id) : null;
        String nuevoEstado = estado == null ? "Activo" : estado;
        if (edicion && "Baja".equals(nuevoEstado) && !"Baja".equals(anterior.estado)
                && ProductorDAO.contarPendientes(id) > 0) {
            throw new ValidacionException(CON_PENDIENTES);
        }

        // 12. Almacena el productor y anota la traza
        Productor p = new Productor();
        p.id = id;
        p.registroApicola = edicion ? anterior.registroApicola : reg;
        p.carne = ci;
        p.nombreApellidos = nombre;
        p.idMunicipio = municipio.id;
        p.cantidadColmenas = cantidad;
        p.telefono = digitos;
        p.estado = nuevoEstado;
        try {
            if (edicion) {
                ProductorDAO.actualizar(p);
                TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Edición", "productor", p.registroApicola,
                        describir(anterior), describir(ProductorDAO.porId(id)));
                return "Se actualizó exitosamente";
            }
            p.id = ProductorDAO.insertar(p);
            TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Registro", "productor", p.registroApicola,
                    null, describir(ProductorDAO.porId(p.id)));
            // 13.
            return "Se registró exitosamente al productor " + p.nombreApellidos;
        } catch (SQLException e) {
            if (BD.esDuplicado(e))
                throw new ValidacionException("Ya existe un productor con ese número de registro apícola.");
            throw e;
        }
    }

    /** Curso alterno 6: antes de pedir confirmacion se comprueba que no tenga registros pendientes. */
    public static void comprobarBaja(Productor p) throws ValidacionException, SQLException {
        if (ProductorDAO.contarPendientes(p.id) > 0) throw new ValidacionException(CON_PENDIENTES);
    }

    public static void darDeBaja(Productor p) throws ValidacionException, SQLException {
        comprobarBaja(p);
        ProductorDAO.cambiarEstado(p.id, "Baja");
        TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Baja", "productor", p.registroApicola, "Activo", "Baja");
    }

    public static void reactivar(Productor p) throws SQLException {
        ProductorDAO.cambiarEstado(p.id, "Activo");
        TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Reactivación", "productor", p.registroApicola,
                "Baja", "Activo");
    }

    private static String describir(Productor p) {
        if (p == null) return null;
        return "registro=" + p.registroApicola + "; carne=" + p.carne + "; nombre=" + p.nombreApellidos
                + "; municipio=" + p.municipio + "; colmenas=" + p.cantidadColmenas + "; telefono="
                + (p.telefono == null ? "" : p.telefono) + "; estado=" + p.estado;
    }
}
