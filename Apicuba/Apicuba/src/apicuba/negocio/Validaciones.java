package apicuba.negocio;

import apicuba.util.Texto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.regex.Pattern;

/**
 * Metodos de validacion MV-1 a MV-9 (seccion 2.7) y perfiles de texto libre
 * TL-1 a TL-5 (seccion 2.6). Cada metodo devuelve el valor ya convertido o
 * lanza ValidacionException con el mensaje literal de la alerta.
 */
public final class Validaciones {

    public static final String OBLIGATORIOS = "Debe completar todos los campos obligatorios del formulario";
    public static final String SIGNOS = "Use solo letras, números, espacios y los signos . , ; : ¿ ? ¡ ! ( ) - / % # + ' \" &.";
    public static final String NOMBRE_INVALIDO = "El nombre solo puede contener letras y espacios (entre 3 y 80 caracteres).";
    public static final String CARNE_INVALIDO = "El carné de identidad debe tener 11 dígitos y una fecha de nacimiento válida.";
    public static final String PERIODO_FUTURO = "El período no puede ser posterior al mes en curso.";

    private static final Pattern CARNE = Pattern.compile("^[0-9]{11}$");
    private static final Pattern NOMBRE = Pattern.compile("^[" + Texto.LETRAS + " ']{3,80}$");
    private static final Pattern REGISTRO_APICOLA = Pattern.compile("^AP-PR-[0-9]{4}$");
    private static final Pattern NOMBRE_USUARIO = Pattern.compile("^[a-z0-9._]{4,20}$");
    private static final Pattern CONTRASENA = Pattern.compile("^(?=.*[A-Za-z])(?=.*[0-9]).{8,}$");
    private static final Pattern KG = Pattern.compile("^[0-9]{1,5}(\\.[0-9])?$");
    private static final Pattern TONELADAS = Pattern.compile("^[0-9]{1,4}(\\.[0-9]{1,2})?$");
    private static final Pattern ENTERO = Pattern.compile("^[0-9]{1,4}$");
    private static final Pattern TELEFONO = Pattern.compile("^[0-9 ]{1,11}$");

    /** Primer anio del catalogo "Anios de registro". */
    public static final int PRIMER_ANIO = 2024;

    private Validaciones() { }

    // ------------------------------------------------------------- MV-1

    /** MV-1: lanza la alerta de obligatorios si alguno de los valores esta vacio. */
    public static void obligatorios(Object... valores) throws ValidacionException {
        for (Object v : valores) {
            if (v == null || (v instanceof String && Texto.vacio((String) v))) {
                throw new ValidacionException(OBLIGATORIOS);
            }
        }
    }

    // ------------------------------------------------------------- MV-2

    /** MV-2 pasos 1 a 4: estructura y fecha de nacimiento del carne. */
    public static boolean carneValido(String carne) {
        if (carne == null || !CARNE.matcher(carne).matches()) return false;
        int aa = Integer.parseInt(carne.substring(0, 2));
        int mm = Integer.parseInt(carne.substring(2, 4));
        int dd = Integer.parseInt(carne.substring(4, 6));
        int siglo = carne.charAt(6) - '0';
        int anio = siglo <= 5 ? 1900 + aa : (siglo <= 8 ? 2000 + aa : 1800 + aa);
        if (mm < 1 || mm > 12) return false;
        int dias = YearMonth.of(anio, mm).lengthOfMonth();
        if (dd < 1 || dd > dias) return false;
        return LocalDate.of(anio, mm, dd).isBefore(LocalDate.now());
    }

    // ------------------------------------------------------------- MV-3

    /** MV-3 paso 2: cantidad entregada en kg. Devuelve null si no es valida. */
    public static BigDecimal cantidadKg(String v) {
        if (v == null || !KG.matcher(v).matches()) return null;
        BigDecimal b = new BigDecimal(v);
        if (b.signum() <= 0 || b.compareTo(new BigDecimal("100000")) >= 0) return null;
        return b;
    }

    /** MV-3 paso 3: produccion proyectada en t. Devuelve null si no es valida. */
    public static BigDecimal produccionT(String v) {
        if (v == null || !TONELADAS.matcher(v).matches()) return null;
        BigDecimal b = new BigDecimal(v);
        if (b.signum() <= 0 || b.compareTo(new BigDecimal("10000")) >= 0) return null;
        return b;
    }

    // ------------------------------------------------------------- MV-4

    /** MV-4 paso 1: entero de hasta cuatro digitos dentro del rango. Devuelve null si no lo es. */
    public static Integer enteroEnRango(String v, int min, int max) {
        if (v == null || !ENTERO.matcher(v).matches()) return null;
        int n = Integer.parseInt(v);
        return (n < min || n > max) ? null : n;
    }

    // ------------------------------------------------------------- MV-5

    /** MV-5 pasos 1 y 2: anio del catalogo y periodo no futuro. */
    public static void periodoNoFuturo(int mes, int anio) throws ValidacionException {
        LocalDate hoy = LocalDate.now();
        if (mes < 1 || mes > 12 || anio < PRIMER_ANIO || anio > hoy.getYear()) {
            throw new ValidacionException(PERIODO_FUTURO);
        }
        if (anio * 12 + mes > hoy.getYear() * 12 + hoy.getMonthValue()) {
            throw new ValidacionException(PERIODO_FUTURO);
        }
    }

    // ------------------------------------------------------------- MV-8

    public static boolean nombreValido(String nombre) {
        return nombre != null && NOMBRE.matcher(nombre).matches() && Texto.contarLetras(nombre) > 0;
    }

    public static boolean registroApicolaValido(String r) {
        return r != null && REGISTRO_APICOLA.matcher(r).matches();
    }

    public static boolean nombreUsuarioValido(String u) {
        return u != null && NOMBRE_USUARIO.matcher(u).matches();
    }

    /** Perfil TL-5: 8 digitos con espacios opcionales (hasta 11 caracteres). Devuelve los digitos o null. */
    public static String telefono(String t) {
        if (t == null || !TELEFONO.matcher(t).matches()) return null;
        String digitos = t.replace(" ", "");
        return digitos.length() == 8 ? digitos : null;
    }

    // ------------------------------------------------------------- MV-9

    public static boolean contrasenaValida(String c) {
        return c != null && CONTRASENA.matcher(c).matches();
    }

    // ------------------------------------------------------- perfiles TL

    /**
     * Perfil TL-1 (Observaciones): opcional, varias lineas, hasta max caracteres,
     * con al menos una letra o un numero. Recibe el valor ya normalizado.
     */
    public static void observaciones(String v, int max) throws ValidacionException {
        if (v == null) return;
        if (!Texto.soloCaracteresPermitidos(v, true)) {
            throw new ValidacionException("Las observaciones contienen caracteres no permitidos. " + SIGNOS);
        }
        if (Texto.longitud(v) > max) {
            throw new ValidacionException("Las observaciones no pueden exceder " + max + " caracteres.");
        }
        if (!Texto.tieneLetraODigito(v)) {
            throw new ValidacionException("Las observaciones deben contener al menos una letra o un número.");
        }
    }

    /** Perfil TL-2 (Descripcion del error): de 20 a 500 caracteres, 4 palabras y 10 letras. */
    public static void descripcionError(String v) throws ValidacionException {
        if (v != null && !Texto.soloCaracteresPermitidos(v, true)) {
            throw new ValidacionException("La descripción del error contiene caracteres no permitidos. " + SIGNOS);
        }
        int n = Texto.longitud(v);
        if (n < 20 || n > 500) {
            throw new ValidacionException("La descripción del error debe tener entre 20 y 500 caracteres.");
        }
        if (Texto.contarPalabras(v) < 4 || Texto.contarLetras(v) < 10) {
            throw new ValidacionException("La descripción del error debe tener al menos 4 palabras y 10 letras.");
        }
    }

    /** Perfil TL-3 (Documento de referencia): una linea, de 5 a 120 caracteres, al menos 3 letras. */
    public static void documentoReferencia(String v) throws ValidacionException {
        if (!Texto.soloCaracteresPermitidos(v, false)) {
            throw new ValidacionException("El documento de referencia contiene caracteres no permitidos. " + SIGNOS);
        }
        int n = Texto.longitud(v);
        if (n < 5 || n > 120) {
            throw new ValidacionException("El documento de referencia debe tener entre 5 y 120 caracteres.");
        }
        if (Texto.contarLetras(v) < 3) {
            throw new ValidacionException("El documento de referencia debe contener al menos 3 letras.");
        }
    }
}
