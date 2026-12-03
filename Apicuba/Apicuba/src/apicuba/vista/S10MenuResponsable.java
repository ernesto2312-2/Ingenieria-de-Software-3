package apicuba.vista;

import apicuba.negocio.ServicioConsolidacion;

import java.sql.SQLException;
import java.util.List;

/**
 * Pantalla S10. Menu Principal del Responsable de la UEB (CUS-02).
 * Muestra el aviso de correccion (E) solo si hay consolidaciones en Correccion Solicitada.
 */
public class S10MenuResponsable extends Menu {
    private static final long serialVersionUID = 1L;

    public S10MenuResponsable() {
        super("Menú Principal", "Responsable de la UEB", 2);
        // E. Aviso de correccion solicitada
        try {
            List<String> avisos = ServicioConsolidacion.avisosDeCorreccion();
            for (String a : avisos) {
                agregar(Componentes.franjaAviso(a));
                separar(8);
            }
            if (!avisos.isEmpty()) separar(6);
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        // C. Opcion 1 -> S11
        opcion("1. Consolidar Información de Producción",
                "Obtener los totales provinciales del período y enviarlos a validación.",
                () -> Ventana.ir(new S11ConsolidarProduccion()));
        // D. Opcion 2 -> S07 en modo consulta
        opcion("2. Supervisar Registros de Producción",
                "Consultar las entregas de todos los productores.",
                () -> Ventana.ir(new S07RegistrosProduccion(S07RegistrosProduccion.Origen.RESPONSABLE)));
        terminar();
    }
}
