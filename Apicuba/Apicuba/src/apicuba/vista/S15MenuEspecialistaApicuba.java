package apicuba.vista;

/** Pantalla S15. Menu Principal del Especialista Apicuba (CUS-04; usada tambien por CUS-09). */
public class S15MenuEspecialistaApicuba extends Menu {
    private static final long serialVersionUID = 1L;

    public S15MenuEspecialistaApicuba() {
        super("Menú Principal", "Especialista Apicuba", 2);
        // C. Opcion 1 -> S16
        opcion("1. Generar Reportes Comparativos",
                "Comparar la producción real validada con la proyectada.",
                () -> Ventana.ir(new S16ReporteComparativo()));
        // D. Opcion 2 -> S17
        opcion("2. Gestión de Proyecciones 2030",
                "Mantener las metas de producción hasta el año 2030.",
                () -> Ventana.ir(new S17GestionProyecciones()));
        terminar();
    }
}
