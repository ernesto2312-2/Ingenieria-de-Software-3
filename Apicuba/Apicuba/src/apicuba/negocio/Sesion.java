package apicuba.negocio;

import apicuba.modelo.Usuario;

/** Sesion iniciada (CUS-06). Guarda la cuenta autenticada y su rol. */
public final class Sesion {

    public static final String ROL_INFORMATICA = "Personal de Informática";
    public static final String ROL_RESPONSABLE = "Responsable de la UEB";
    public static final String ROL_CIAPI = "Especialista CIAPI/UPR";
    public static final String ROL_APICUBA = "Especialista Apicuba";

    private static Usuario actual;

    private Sesion() { }

    public static Usuario usuario() {
        return actual;
    }

    static void iniciar(Usuario u) {
        actual = u;
    }

    static void cerrar() {
        actual = null;
    }

    public static int id() {
        return actual.id;
    }

    public static String nombreUsuario() {
        return actual.nombreUsuario;
    }

    public static String rol() {
        return actual.rol;
    }
}
