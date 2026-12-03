package apicuba.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generador minimo de documentos PDF de una pagina (sin bibliotecas externas).
 * Se usa para exportar el reporte comparativo (CUS-04, elemento H de S16)
 * en hoja A4 horizontal. Las coordenadas se expresan desde la esquina superior
 * izquierda, en puntos (1/72 de pulgada).
 */
public final class PdfSimple {

    public static final float ANCHO_A4_H = 842f;
    public static final float ALTO_A4_H = 595f;

    private static final Charset WIN1252 = Charset.forName("windows-1252");

    private final float ancho;
    private final float alto;
    private final ByteArrayOutputStream contenido = new ByteArrayOutputStream();

    public PdfSimple(float ancho, float alto) {
        this.ancho = ancho;
        this.alto = alto;
    }

    private void op(String s) {
        byte[] b = s.getBytes(WIN1252);
        contenido.write(b, 0, b.length);
        contenido.write('\n');
    }

    private static String n(float v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String color(Color c) {
        return n(c.getRed() / 255f) + " " + n(c.getGreen() / 255f) + " " + n(c.getBlue() / 255f);
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    /** Texto en Helvetica (normal o negrita). */
    public void texto(float x, float y, String s, float tam, boolean negrita, Color c) {
        op("BT /" + (negrita ? "F2" : "F1") + " " + n(tam) + " Tf " + color(c) + " rg "
                + n(x) + " " + n(alto - y) + " Td (" + escapar(s) + ") Tj ET");
    }

    /** Ancho aproximado del texto (promedio de Helvetica), para alinear a la derecha. */
    public static float anchoAprox(String s, float tam) {
        return s.length() * tam * 0.52f;
    }

    public void rectanguloRelleno(float x, float y, float w, float h, Color c) {
        op(color(c) + " rg " + n(x) + " " + n(alto - y - h) + " " + n(w) + " " + n(h) + " re f");
    }

    public void linea(float x1, float y1, float x2, float y2, float grosor, Color c, boolean discontinua) {
        op("q " + color(c) + " RG " + n(grosor) + " w " + (discontinua ? "[5 4] 0 d " : "")
                + n(x1) + " " + n(alto - y1) + " m " + n(x2) + " " + n(alto - y2) + " l S Q");
    }

    public void guardar(File archivo) throws IOException {
        byte[] stream = contenido.toByteArray();
        List<Integer> offsets = new ArrayList<Integer>();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        escribir(out, "%PDF-1.4\n%âãÏÓ\n");
        String[] objetos = {
            "<< /Type /Catalog /Pages 2 0 R >>",
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + n(ancho) + " " + n(alto) + "] "
                + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"
        };
        for (int i = 0; i < objetos.length; i++) {
            offsets.add(out.size());
            escribir(out, (i + 1) + " 0 obj\n" + objetos[i] + "\nendobj\n");
        }
        offsets.add(out.size());
        escribir(out, "6 0 obj\n<< /Length " + stream.length + " >>\nstream\n");
        out.write(stream, 0, stream.length);
        escribir(out, "\nendstream\nendobj\n");
        int xref = out.size();
        StringBuilder sb = new StringBuilder();
        sb.append("xref\n0 ").append(offsets.size() + 1).append("\n0000000000 65535 f \n");
        for (Integer o : offsets) sb.append(String.format("%010d 00000 n \n", o));
        sb.append("trailer\n<< /Size ").append(offsets.size() + 1).append(" /Root 1 0 R >>\n");
        sb.append("startxref\n").append(xref).append("\n%%EOF\n");
        escribir(out, sb.toString());
        OutputStream fos = new FileOutputStream(archivo);
        try {
            out.writeTo(fos);
        } finally {
            fos.close();
        }
    }

    private static void escribir(ByteArrayOutputStream out, String s) {
        byte[] b = s.getBytes(Charset.forName("ISO-8859-1"));
        out.write(b, 0, b.length);
    }
}
