package apicuba.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Formato de datos de la guia de estilo (seccion 2.1): en tablas y reportes la
 * coma es el separador decimal y el espacio el de miles; las fechas y horas
 * se muestran como AAAA-MM-DD HH:MM; el periodo como MM/AAAA.
 */
public final class Formato {

    public static final String[] MESES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio",
        "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private static final DateTimeFormatter TABLA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FIRMA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private Formato() { }

    private static DecimalFormat formato(int decimales) {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setDecimalSeparator(',');
        s.setGroupingSeparator(' ');
        StringBuilder p = new StringBuilder("#,##0");
        if (decimales > 0) {
            p.append('.');
            for (int i = 0; i < decimales; i++) p.append('0');
        }
        DecimalFormat df = new DecimalFormat(p.toString(), s);
        df.setRoundingMode(RoundingMode.HALF_UP);
        return df;
    }

    /** Kilogramos con un decimal: 1 450,0 */
    public static String kg(BigDecimal v) {
        return formato(1).format(v.setScale(1, RoundingMode.HALF_UP));
    }

    /** Toneladas con dos decimales: 1,45 */
    public static String t(BigDecimal v) {
        return formato(2).format(v.setScale(2, RoundingMode.HALF_UP));
    }

    /** Porcentaje con un decimal: 79,7 % */
    public static String porcentaje(BigDecimal v) {
        return formato(1).format(v.setScale(1, RoundingMode.HALF_UP)) + " %";
    }

    /** Entero con separador de miles: 5 000 */
    public static String entero(long v) {
        return formato(0).format(v);
    }

    /** Valor sin ceros sobrantes y con coma decimal (umbrales: 30, 2, 0,5). */
    public static String sinCeros(BigDecimal v) {
        BigDecimal x = v.stripTrailingZeros();
        if (x.scale() < 0) x = x.setScale(0);
        return x.toPlainString().replace('.', ',');
    }

    /** kg a toneladas con dos decimales (1 t = 1 000 kg). */
    public static BigDecimal aToneladas(BigDecimal kg) {
        return kg.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
    }

    public static String periodo(int mes, int anio) {
        return (mes < 10 ? "0" : "") + mes + "/" + anio;
    }

    public static String periodoEnLetras(int mes, int anio) {
        return MESES[mes - 1] + " de " + anio;
    }

    public static String fechaHora(LocalDateTime f) {
        return f == null ? "" : f.format(TABLA);
    }

    public static String fechaHoraFirma(LocalDateTime f) {
        return f.format(FIRMA);
    }
}
