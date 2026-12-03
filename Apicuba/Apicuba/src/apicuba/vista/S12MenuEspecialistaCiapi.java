package apicuba.vista;

import apicuba.negocio.ServicioValidacion;

import java.sql.SQLException;

/**
 * Pantalla S12. Menu Principal del Especialista CIAPI/UPR (CUS-03).
 * La opcion 1 indica entre parentesis las consolidaciones pendientes de validacion.
 */
public class S12MenuEspecialistaCiapi extends Menu {
    private static final long serialVersionUID = 1L;

    public S12MenuEspecialistaCiapi() {
        super("Menú Principal", "Especialista CIAPI/UPR", 2);
        int pendientes = 0;
        try {
            pendientes = ServicioValidacion.contarPendientes();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        // C. Opcion 1 -> S13
        opcion("1. Validar Información de Producción (" + pendientes + ")",
                "Revisar, aprobar y firmar las consolidaciones o solicitar su corrección.",
                () -> Ventana.ir(new S13ValidarProduccion()));
        // D. Opcion 2 -> S07 en modo consulta
        opcion("2. Consultar Registros de Producción",
                "Revisar los registros individuales que forman cada consolidación.",
                () -> Ventana.ir(new S07RegistrosProduccion(S07RegistrosProduccion.Origen.CIAPI)));
        terminar();
    }
}
