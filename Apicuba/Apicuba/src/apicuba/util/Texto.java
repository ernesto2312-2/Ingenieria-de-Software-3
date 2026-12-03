package apicuba.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reglas de los campos de texto libre (seccion 2.6 de la especificacion):
 * normalizacion previa, conjunto de caracteres permitidos CP-1 y conteo
 * de letras y palabras usado por los perfiles TL-1 a TL-5.
 */
public final class Texto {

    /** Letras del conjunto CP-1. */
    public static final String LETRAS = "A-Za-záéíóúüñÁÉÍÓÚÜÑ";

    /** Signos del conjunto CP-1 (dentro de una clase de caracteres). */
    private static final String SIGNOS = ".,;:¿?¡!()\\-/%#+'\"&";

    private static final Pattern CP1_LINEA = Pattern.compile("^[" + LETRAS + "0-9 " + SIGNOS + "]*$");
    private static final Pattern CP1_MULTI = Pattern.compile("^[" + LETRAS + "0-9 \n" + SIGNOS + "]*$");
    private static final Pattern LETRA = Pattern.compile("[" + LETRAS + "]");
    private static final Pattern LETRA_O_DIGITO = Pattern.compile("[" + LETRAS + "0-9]");
    private static final Pattern PALABRA = Pattern.compile("[" + LETRAS + "0-9]+");

    /** Caracteres que acepta un criterio de busqueda (perfil TL-4). */
    public static final Pattern CARACTER_TL4 = Pattern.compile("[" + LETRAS + "0-9 .\\-_']");

    private Texto() { }

    /**
     * Normalizacion previa de la seccion 2.6. Devuelve null si el campo queda vacio.
     */
    public static String normalizar(String valor, boolean multilinea) {
        if (valor == null) return null;
        String v = valor.replace("\r\n", "\n").replace('\r', '\n');
        if (multilinea) {
            v = v.replaceAll("\n{3,}", "\n\n");
        } else {
            v = v.replace('\n', ' ');
        }
        v = v.replaceAll("[ \t]{2,}", " ");
        v = v.replaceAll("^[ \n]+", "").replaceAll("[ \n]+$", "");
        // los espacios que quedan junto a un salto de linea tambien se depuran
        if (multilinea) v = v.replaceAll(" *\n *", "\n");
        return v.isEmpty() ? null : v;
    }

    public static boolean soloCaracteresPermitidos(String v, boolean multilinea) {
        return (multilinea ? CP1_MULTI : CP1_LINEA).matcher(v).matches();
    }

    /** Longitud en caracteres (no en bytes). */
    public static int longitud(String v) {
        return v == null ? 0 : v.codePointCount(0, v.length());
    }

    public static int contarLetras(String v) {
        int n = 0;
        Matcher m = LETRA.matcher(v);
        while (m.find()) n++;
        return n;
    }

    public static boolean tieneLetraODigito(String v) {
        return LETRA_O_DIGITO.matcher(v).find();
    }

    public static int contarPalabras(String v) {
        int n = 0;
        Matcher m = PALABRA.matcher(v);
        while (m.find()) n++;
        return n;
    }

    public static boolean vacio(String v) {
        return v == null || v.trim().isEmpty();
    }
}
