package apicuba.modelo;

/** Cuenta de usuario (tabla usuario, seccion 8.2). */
public class Usuario {
    public int id;
    public String nombreApellidos;
    public String carne;
    public String nombreUsuario;
    public String contrasenaHash;
    public int idRol;
    public String rol;
    public String estado;
    public int intentosFallidos;
}
