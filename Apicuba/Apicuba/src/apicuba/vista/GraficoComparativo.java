package apicuba.vista;

import apicuba.negocio.ServicioReportes;
import apicuba.util.Formato;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.math.BigDecimal;

/**
 * Grafico comparativo de S16 (elemento F): barras #A86400 con la produccion real
 * validada de cada mes y una linea discontinua #3B2A14 con la proyeccion
 * prorrateada (Proyeccion / 12) como referencia mensual.
 */
public class GraficoComparativo extends JComponent {
    private static final long serialVersionUID = 1L;

    private ServicioReportes.Reporte reporte;

    public GraficoComparativo() {
        setPreferredSize(new Dimension(780, 250));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
    }

    public void mostrar(ServicioReportes.Reporte r) {
        reporte = r;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        if (reporte == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        Componentes.suavizar(g);
        int izq = 58, der = 20, arriba = 18, abajo = 30;
        int w = getWidth() - izq - der, h = getHeight() - arriba - abajo;

        BigDecimal max = reporte.referenciaMensualT;
        for (ServicioReportes.FilaMes f : reporte.meses) {
            if (f.validada && f.realT.compareTo(max) > 0) max = f.realT;
        }
        double tope = Math.max(max.doubleValue() * 1.15, 0.01);

        // ejes y lineas de guia
        g.setFont(Estilo.fuente(Font.PLAIN, 10f));
        for (int i = 0; i <= 4; i++) {
            int y = arriba + h - (int) (h * i / 4.0);
            g.setColor(Estilo.LINEA_TABLA);
            g.drawLine(izq, y, izq + w, y);
            g.setColor(Estilo.APOYO);
            String et = Formato.t(BigDecimal.valueOf(tope * i / 4.0)) + " t";
            g.drawString(et, izq - 6 - g.getFontMetrics().stringWidth(et), y + 4);
        }
        double paso = w / 12.0;
        for (int m = 1; m <= 12; m++) {
            String et = Formato.MESES[m - 1].substring(0, 3);
            int x = izq + (int) ((m - 0.5) * paso) - g.getFontMetrics().stringWidth(et) / 2;
            g.setColor(Estilo.APOYO);
            g.drawString(et, x, arriba + h + 16);
        }
        // barras de la produccion real validada
        for (ServicioReportes.FilaMes f : reporte.meses) {
            if (!f.validada) continue;
            int bh = (int) Math.round(h * f.realT.doubleValue() / tope);
            int bx = izq + (int) ((f.mes - 1) * paso + paso * 0.2);
            int bw = (int) (paso * 0.6);
            g.setColor(Estilo.MIEL);
            g.fillRoundRect(bx, arriba + h - bh, bw, bh, 4, 4);
            g.setColor(Estilo.OSCURO);
            g.setFont(Estilo.fuente(Font.PLAIN, 9f));
            String v = Formato.t(f.realT);
            g.drawString(v, bx + (bw - g.getFontMetrics().stringWidth(v)) / 2, arriba + h - bh - 4);
        }
        // linea discontinua de la referencia mensual
        int ry = arriba + h - (int) Math.round(h * reporte.referenciaMensualT.doubleValue() / tope);
        g.setColor(Estilo.OSCURO);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {7f, 5f}, 0f));
        g.drawLine(izq, ry, izq + w, ry);
        g.setFont(Estilo.fuente(Font.BOLD, 10f));
        String ref = "Proyección ÷ 12 = " + Formato.t(reporte.referenciaMensualT) + " t";
        g.drawString(ref, izq + w - g.getFontMetrics().stringWidth(ref), ry - 6);
        g.dispose();
    }
}
