package apicuba.modelo;

import java.time.LocalDateTime;

/** Consolidacion de un periodo (tabla consolidacion, seccion 8.2). */
public class Consolidacion {
    public int id;
    public String codigo;
    public int mes;
    public int anio;
    public int version;
    public String estado;
    public int idUsuarioConsolida;
    public String usuarioConsolida;
    public LocalDateTime fecha;
}
