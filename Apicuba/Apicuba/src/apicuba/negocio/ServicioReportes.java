package apicuba.negocio;

import apicuba.datos.ConsolidacionDAO;
import apicuba.datos.ProyeccionDAO;
import apicuba.datos.RegistroDAO;
import apicuba.datos.TrazaDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Proyeccion;
import apicuba.modelo.RegistroProduccion;
import apicuba.util.Formato;
import apicuba.util.PdfSimple;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** CUS-04 Generar Reportes Comparativos (pantallas S15 y S16). Metodo MV-13. */
public final class ServicioReportes {

    /** Fila del detalle mensual (S16-E). */
    public static final class FilaMes {
        public int mes;
        public boolean validada;
        public BigDecimal realT;
        public BigDecimal acumuladoT;
    }

    /** Reporte calculado (S16-D, E y F). */
    public static final class Reporte {
        public Item renglon;
        public int anio;
        public BigDecimal realT;
        public int mesesValidados;
        public BigDecimal proyeccionT;
        public BigDecimal diferenciaT;
        public BigDecimal cumplimiento;
        public BigDecimal referenciaMensualT;
        public final List<FilaMes> meses = new ArrayList<FilaMes>();
    }

    private ServicioReportes() { }

    /** Anios de proyeccion (2026 a 2030) que no sean posteriores al anio en curso (S16-B). */
    public static List<Integer> aniosDisponibles() {
        List<Integer> l = new ArrayList<Integer>();
        int actual = LocalDate.now().getYear();
        for (int a = 2026; a <= 2030 && a <= actual; a++) l.add(a);
        return l;
    }

    /** Lineas 4 a 10 del curso normal. */
    public static Reporte generar(Item renglon, Integer anio) throws ValidacionException, SQLException {
        // 4. Renglon y anio seleccionados
        Validaciones.obligatorios(renglon, anio);

        // 5. Proyeccion registrada (curso alterno 2)
        Proyeccion p = ProyeccionDAO.porAnioRenglon(anio, renglon.id);
        if (p == null) {
            throw new ValidacionException("No existe una proyección registrada de " + renglon.nombre
                    + " para el año " + anio + ".");
        }

        // 6. Registros Validados del renglon en el anio (curso alterno 3)
        List<RegistroProduccion> validados = RegistroDAO.validados(renglon.id, anio);
        if (validados.isEmpty()) {
            throw new ValidacionException("No existe producción validada de " + renglon.nombre
                    + " en el año " + anio + ".");
        }

        Reporte r = new Reporte();
        r.renglon = renglon;
        r.anio = anio;
        r.proyeccionT = p.produccionT;
        r.referenciaMensualT = p.produccionT.divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);

        // 8. Detalle mensual hasta el mes en curso (curso alterno 4: anio parcial)
        LocalDate hoy = LocalDate.now();
        int ultimoMes = anio == hoy.getYear() ? hoy.getMonthValue() : 12;
        BigDecimal acumuladoKg = BigDecimal.ZERO;
        BigDecimal totalKg = BigDecimal.ZERO;
        for (int mes = 1; mes <= ultimoMes; mes++) {
            FilaMes f = new FilaMes();
            f.mes = mes;
            f.validada = ConsolidacionDAO.periodoValidado(mes, anio);
            if (f.validada) {
                BigDecimal kgMes = BigDecimal.ZERO;
                for (RegistroProduccion reg : validados) if (reg.mes == mes) kgMes = kgMes.add(reg.cantidadKg);
                acumuladoKg = acumuladoKg.add(kgMes);
                f.realT = Formato.aToneladas(kgMes);
                f.acumuladoT = Formato.aToneladas(acumuladoKg);
                r.mesesValidados++;
            }
            r.meses.add(f);
        }
        for (RegistroProduccion reg : validados) totalKg = totalKg.add(reg.cantidadKg);

        // 7. Real validado, diferencia y cumplimiento (MV-13 pasos 1 a 3)
        r.realT = Formato.aToneladas(totalKg);
        r.diferenciaT = r.realT.subtract(r.proyeccionT);
        r.cumplimiento = r.realT.multiply(new BigDecimal("100")).divide(r.proyeccionT, 1, RoundingMode.HALF_UP);

        // 10. Traza de la generacion
        TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Generación de reporte", "proyeccion",
                renglon.nombre + " " + anio, null, null);
        return r;
    }

    public static String nombreArchivo(Reporte r) {
        return "Reporte_" + r.renglon.nombre + "_" + r.anio + ".pdf";
    }

    /** Lineas 12 a 15: genera el PDF (A4 horizontal) con el resumen, la tabla y el grafico. */
    public static void exportarPdf(Reporte r, File archivo) throws IOException, SQLException {
        Color miel = new Color(0xA8, 0x64, 0x00);
        Color oscuro = new Color(0x3B, 0x2A, 0x14);
        Color gris = new Color(0x55, 0x55, 0x55);
        Color linea = new Color(0xEF, 0xE3, 0xCC);
        PdfSimple pdf = new PdfSimple(PdfSimple.ANCHO_A4_H, PdfSimple.ALTO_A4_H);

        pdf.rectanguloRelleno(0, 0, PdfSimple.ANCHO_A4_H, 46, oscuro);
        pdf.rectanguloRelleno(30, 12, 74, 22, miel);
        pdf.texto(38, 28, "APICUBA", 12, true, Color.WHITE);
        pdf.texto(116, 28, "Sistema de Gestión de Información de Producción Apícola", 12, true, Color.WHITE);

        pdf.texto(30, 76, "Reporte comparativo de " + r.renglon.nombre + " · " + r.anio, 18, true, oscuro);
        pdf.texto(30, 94, "Generado el " + Formato.fechaHora(LocalDateTime.now()) + " por " + Sesion.nombreUsuario()
                + " · UEB Apícola Pinar del Río · Empresa Apicuba", 9, false, gris);

        // Resumen del anio (D)
        String[][] resumen = {
            {"Real validado (" + r.mesesValidados + " meses)", Formato.t(r.realT) + " t"},
            {"Proyección", Formato.t(r.proyeccionT) + " t"},
            {"Diferencia", Formato.t(r.diferenciaT) + " t"},
            {"Cumplimiento", Formato.porcentaje(r.cumplimiento)}
        };
        float x = 30;
        for (String[] c : resumen) {
            pdf.rectanguloRelleno(x, 108, 186, 46, new Color(0xFF, 0xF1, 0xD6));
            pdf.texto(x + 10, 124, c[0], 9, true, new Color(0x7A, 0x4A, 0x00));
            pdf.texto(x + 10, 144, c[1], 14, true, oscuro);
            x += 196;
        }

        // Detalle mensual (E)
        float ty = 176;
        float[] col = {30, 110, 200, 300};
        String[] enc = {"Mes", "Real del mes (t)", "Real acumulado (t)", "Estado del mes"};
        pdf.rectanguloRelleno(30, ty, 360, 18, oscuro);
        for (int i = 0; i < enc.length; i++) pdf.texto(col[i] + 5, ty + 12.5f, enc[i], 8.5f, true, Color.WHITE);
        ty += 18;
        for (FilaMes f : r.meses) {
            pdf.texto(col[0] + 5, ty + 12, Formato.MESES[f.mes - 1], 8.5f, false, Color.BLACK);
            pdf.texto(col[1] + 5, ty + 12, f.validada ? Formato.t(f.realT) : "—", 8.5f, false, Color.BLACK);
            pdf.texto(col[2] + 5, ty + 12, f.validada ? Formato.t(f.acumuladoT) : "—", 8.5f, false, Color.BLACK);
            pdf.texto(col[3] + 5, ty + 12, f.validada ? "Validada" : "Sin validar", 8.5f, false,
                    f.validada ? new Color(0x2E, 0x7D, 0x32) : new Color(0x66, 0x66, 0x66));
            pdf.linea(30, ty + 17, 390, ty + 17, 0.6f, linea, false);
            ty += 17;
        }

        // Grafico comparativo (F)
        float gx = 430, gy = 190, gw = 380, gh = 300;
        pdf.texto(gx, gy - 12, "Producción real validada por mes (t) frente a la proyección mensual", 9, true, oscuro);
        BigDecimal max = r.referenciaMensualT;
        for (FilaMes f : r.meses) if (f.validada && f.realT.compareTo(max) > 0) max = f.realT;
        if (max.signum() == 0) max = BigDecimal.ONE;
        float escala = gh / (max.floatValue() * 1.15f);
        pdf.linea(gx, gy + gh, gx + gw, gy + gh, 1f, gris, false);
        pdf.linea(gx, gy, gx, gy + gh, 1f, gris, false);
        float paso = gw / 12f;
        for (int m = 1; m <= 12; m++) {
            float bx = gx + (m - 1) * paso;
            pdf.texto(bx + paso / 2 - 7, gy + gh + 12, Formato.MESES[m - 1].substring(0, 3), 7, false, gris);
        }
        for (FilaMes f : r.meses) {
            if (!f.validada) continue;
            float h = f.realT.floatValue() * escala;
            float bx = gx + (f.mes - 1) * paso + paso * 0.18f;
            pdf.rectanguloRelleno(bx, gy + gh - h, paso * 0.64f, h, miel);
            pdf.texto(bx, gy + gh - h - 3, Formato.t(f.realT), 6.5f, false, oscuro);
        }
        float ry = gy + gh - r.referenciaMensualT.floatValue() * escala;
        pdf.linea(gx, ry, gx + gw, ry, 1.4f, oscuro, true);
        pdf.texto(gx + gw - 150, ry - 4, "Referencia mensual " + Formato.t(r.referenciaMensualT) + " t", 7.5f, true, oscuro);

        pdf.texto(30, 575, "UEB Apícola Pinar del Río · Empresa Apicuba © 2026", 8, false, new Color(0x77, 0x77, 0x77));
        pdf.guardar(archivo);

        TrazaDAO.anotar(Sesion.id(), Sesion.nombreUsuario(), "Exportación", "proyeccion",
                r.renglon.nombre + " " + r.anio, null, archivo.getName());
    }
}
