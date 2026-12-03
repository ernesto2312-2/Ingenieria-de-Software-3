package apicuba.vista;

/**
 * Pantalla S02. Menu Principal del Personal de Informatica (CUS-07; usada tambien
 * por CUS-01 y CUS-08). Elementos A y B en la barra superior.
 */
public class S02MenuInformatica extends Menu {
    private static final long serialVersionUID = 1L;

    public S02MenuInformatica() {
        super("Menú Principal", "Personal de Informática", 3);
        // C. Opcion 1 -> S07
        opcion("1. Registros de Producción", "Registrar y corregir los datos de producción que entregan los productores.",
                () -> Ventana.ir(new S07RegistrosProduccion(S07RegistrosProduccion.Origen.INFORMATICA)));
        // D. Opcion 2 -> S05
        opcion("2. Gestión de Productores", "Administrar el catálogo de productores apícolas.",
                () -> Ventana.ir(new S05GestionProductores()));
        // E. Opcion 3 -> S03
        opcion("3. Gestión de Cuentas de Usuario", "Administrar las cuentas de acceso y sus roles.",
                () -> Ventana.ir(new S03GestionCuentas()));
        terminar();
    }
}
