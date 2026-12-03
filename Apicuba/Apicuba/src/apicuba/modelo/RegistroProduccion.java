package apicuba.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Registro de produccion (tabla registro_produccion, seccion 8.2). */
public class RegistroProduccion {
    public int id;
    public String codigo;
    public LocalDateTime fechaEntrega;
    public int idProductor;
    public String registroApicola;
    public String productor;
    public String municipio;
    public int idRenglon;
    public String renglon;
    public BigDecimal umbral;
    public int mes;
    public int anio;
    public BigDecimal cantidadKg;
    public int colmenasProduccion;
    public String observaciones;
    public boolean rendimientoConfirmado;
    public String estado;
    public int idUsuarioRegistro;
    public String usuarioRegistro;

    /** Rendimiento (MV-7): cantidad entregada / colmenas en produccion, sin redondear. */
    public BigDecimal rendimiento() {
        return cantidadKg.divide(new BigDecimal(colmenasProduccion), 10, RoundingMode.HALF_UP);
    }

    public boolean superaUmbral() {
        return rendimiento().compareTo(umbral) > 0;
    }
}
