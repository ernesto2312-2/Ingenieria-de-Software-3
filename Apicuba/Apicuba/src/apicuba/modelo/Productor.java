package apicuba.modelo;

/** Productor apicola del catalogo (tabla productor, seccion 8.2). */
public class Productor {
    public int id;
    public String registroApicola;
    public String carne;
    public String nombreApellidos;
    public int idMunicipio;
    public String municipio;
    public int cantidadColmenas;
    public String telefono;
    public String estado;

    /** Texto de la lista Productor de S08: registro, nombre y colmenas registradas. */
    @Override
    public String toString() {
        return registroApicola + " · " + nombreApellidos + " · " + cantidadColmenas + " colmenas";
    }
}
