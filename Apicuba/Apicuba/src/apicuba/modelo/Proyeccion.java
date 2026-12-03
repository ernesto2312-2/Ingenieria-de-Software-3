package apicuba.modelo;

import java.math.BigDecimal;

/** Proyeccion de produccion al 2030 (tabla proyeccion, seccion 8.2). */
public class Proyeccion {
    public int id;
    public int anio;
    public int idRenglon;
    public String renglon;
    public BigDecimal produccionT;
    public String documentoReferencia;
    public String observaciones;
}
