package apicuba.vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Guia de estilo de la interfaz (seccion 2.1): colores y tipografia. */
public final class Estilo {

    public static final Color MIEL = new Color(0xA8, 0x64, 0x00);
    public static final Color OSCURO = new Color(0x3B, 0x2A, 0x14);
    public static final Color ETIQUETA = new Color(0x7A, 0x4A, 0x00);
    public static final Color FONDO = new Color(0xFB, 0xF5, 0xEA);
    public static final Color APOYO = new Color(0x55, 0x55, 0x55);
    public static final Color PIE = new Color(0x77, 0x77, 0x77);
    public static final Color BORDE_CAMPO = new Color(0xE2, 0xC9, 0x9A);
    public static final Color FONDO_CAMPO = new Color(0xFF, 0xFD, 0xF8);
    public static final Color TEXTO = new Color(0x22, 0x22, 0x22);
    public static final Color PLACEHOLDER = new Color(0x99, 0x99, 0x99);
    public static final Color SOLO_LECTURA = new Color(0xEE, 0xEE, 0xEE);
    public static final Color BORDE_BARRA = new Color(0xD9, 0xB7, 0x7A);
    public static final Color SECUNDARIO = new Color(0xDD, 0xDD, 0xDD);
    public static final Color TEXTO_SECUNDARIO = new Color(0x33, 0x33, 0x33);
    public static final Color ROJO = new Color(0xC6, 0x28, 0x28);
    public static final Color ROJO_CLARO = new Color(0xFD, 0xEC, 0xEC);
    public static final Color ROJO_BORDE = new Color(0xF3, 0xB3, 0xB3);
    public static final Color DESHABILITADO = new Color(0xBB, 0xBB, 0xBB);
    public static final Color TEXTO_DESHABILITADO = new Color(0x88, 0x88, 0x88);
    public static final Color LINEA_TABLA = new Color(0xEF, 0xE3, 0xCC);
    public static final Color SELECCION = new Color(0xFF, 0xF1, 0xD6);
    public static final Color AZUL = new Color(0x15, 0x65, 0xC0);
    public static final Color AZUL_CLARO = new Color(0xE3, 0xF2, 0xFD);
    public static final Color VERDE = new Color(0x2E, 0x7D, 0x32);
    public static final Color VERDE_CLARO = new Color(0xE8, 0xF5, 0xE9);
    public static final Color GRIS_ESTADO = new Color(0x66, 0x66, 0x66);

    private static String familia;

    private Estilo() { }

    /** Segoe UI; si no esta disponible, Arial; si tampoco, la sans-serif del sistema. */
    private static String familia() {
        if (familia == null) {
            List<String> disponibles = Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            familia = disponibles.contains("Segoe UI") ? "Segoe UI"
                    : disponibles.contains("Arial") ? "Arial" : Font.SANS_SERIF;
        }
        return familia;
    }

    public static Font fuente(int estilo, float tam) {
        return new Font(familia(), estilo, 12).deriveFont(estilo, tam);
    }

    public static Font titulo() {
        return fuente(Font.BOLD, 19f);
    }

    public static Font etiqueta() {
        return fuente(Font.BOLD, 12.5f);
    }

    public static Font normal() {
        return fuente(Font.PLAIN, 12.5f);
    }

    public static Font tabla() {
        return fuente(Font.PLAIN, 11.5f);
    }

    public static Font apoyo() {
        return fuente(Font.PLAIN, 11f);
    }

    /** Colores de las etiquetas de estado: {fondo, texto}. */
    private static final Map<String, Color[]> ESTADOS = new HashMap<String, Color[]>();
    static {
        Color[] registrado = {SELECCION, ETIQUETA};
        Color[] azul = {AZUL_CLARO, AZUL};
        Color[] verde = {VERDE_CLARO, VERDE};
        Color[] rojo = {ROJO_CLARO, ROJO};
        Color[] gris = {SOLO_LECTURA, GRIS_ESTADO};
        ESTADOS.put("Registrado", registrado);
        ESTADOS.put("Consolidado", azul);
        ESTADOS.put("Pendiente de Validación", azul);
        ESTADOS.put("Validado", verde);
        ESTADOS.put("Validada", verde);
        ESTADOS.put("Activo", verde);
        ESTADOS.put("En Corrección", rojo);
        ESTADOS.put("Corrección Solicitada", rojo);
        ESTADOS.put("Inactivo", gris);
        ESTADOS.put("Baja", gris);
        ESTADOS.put("Sustituida", gris);
        ESTADOS.put("Sin validar", gris);
    }

    public static Color[] coloresEstado(String estado) {
        Color[] c = ESTADOS.get(estado);
        return c == null ? new Color[] {SOLO_LECTURA, GRIS_ESTADO} : c;
    }
}
