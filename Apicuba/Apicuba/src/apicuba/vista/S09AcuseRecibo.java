package apicuba.vista;

import apicuba.modelo.RegistroProduccion;
import apicuba.negocio.ServicioRegistro;
import apicuba.util.Formato;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.sql.SQLException;

/** Pantalla S09. Acuse de Recibo - CUS-01. Tarjeta de 560 px; todos los datos son de solo lectura. */
public class S09AcuseRecibo extends Pantalla {
    private static final long serialVersionUID = 1L;

    private static final String FALLO_IMPRESION =
            "No se pudo imprimir el acuse. Puede reimprimirlo desde el listado de registros.";

    private final S07RegistrosProduccion.Origen origen;
    private RegistroProduccion r;
    private String[][] datos = new String[0][];

    public S09AcuseRecibo(int idRegistro, S07RegistrosProduccion.Origen origen) {
        super(560, true, false, false);
        this.origen = origen;
        try {
            r = ServicioRegistro.obtener(idRegistro);
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        titulo("Acuse de Recibo");
        subtitulo("Constancia de la entrega de producción a la UEB Apícola Pinar del Río.");
        separar(16);

        if (r != null) {
            datos = new String[][] {
                // A. No. de acuse
                {"No. de acuse", r.codigo},
                // B. Productor: registro apicola, nombre y municipio
                {"Productor", r.registroApicola + " · " + r.productor + " · " + r.municipio},
                // C. Renglon / Periodo en letras
                {"Renglón / Período", r.renglon + " · " + Formato.periodoEnLetras(r.mes, r.anio)},
                // D. Cantidad recibida en kg con un decimal y colmenas en produccion
                {"Cantidad recibida", Formato.kg(r.cantidadKg) + " kg · " + r.colmenasProduccion
                        + " colmenas en producción"},
                // E. Recibido por: usuario y fecha y hora de entrega
                {"Recibido por", r.usuarioRegistro + " · " + Formato.fechaHora(r.fechaEntrega)}
            };
        }
        JPanel recuadro = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Componentes.suavizar(g);
                g.setColor(Estilo.FONDO_CAMPO);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g.setColor(Estilo.BORDE_BARRA);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                        new float[] {6f, 4f}, 0f));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
                g.dispose();
            }
        };
        recuadro.setOpaque(false);
        recuadro.setLayout(new BoxLayout(recuadro, BoxLayout.Y_AXIS));
        recuadro.setBorder(new EmptyBorder(16, 18, 16, 18));
        for (String[] d : datos) {
            JLabel et = Componentes.etiqueta(d[0], false);
            JLabel v = new JLabel("<html>" + d[1] + "</html>");
            v.setFont(d[0].startsWith("No.") ? Estilo.fuente(Font.BOLD, 15f) : Estilo.normal());
            v.setForeground(Estilo.TEXTO);
            v.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            recuadro.add(et);
            recuadro.add(v);
        }
        recuadro.setMaximumSize(new Dimension(Integer.MAX_VALUE, recuadro.getPreferredSize().height));
        agregar(recuadro);
        separar(20);
        // F. Imprimir Acuse    G. Aceptar
        Componentes.Boton imprimir = Componentes.secundario("Imprimir Acuse");
        Componentes.Boton aceptar = Componentes.primario("Aceptar");
        agregar(Componentes.botones(imprimir, aceptar));
        imprimir.addActionListener(e -> imprimir());
        aceptar.addActionListener(e -> Ventana.ir(new S07RegistrosProduccion(origen)));
    }

    @Override
    public Component primerFoco() {
        return null;
    }

    /** F. Envia el acuse al cuadro de impresion del sistema operativo, en formato media carta. */
    private void imprimir() {
        PrintService[] impresoras = PrintServiceLookup.lookupPrintServices(null, null);
        if (r == null || impresoras.length == 0) {
            Alerta.advertencia(this, FALLO_IMPRESION);
            return;
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Acuse " + r.codigo);
        PageFormat pf = job.defaultPage();
        Paper media = new Paper();
        media.setSize(5.5 * 72, 8.5 * 72);
        media.setImageableArea(28, 28, 5.5 * 72 - 56, 8.5 * 72 - 56);
        pf.setPaper(media);
        pf.setOrientation(PageFormat.PORTRAIT);
        job.setPrintable(new Printable() {
            public int print(Graphics g0, PageFormat f, int pagina) {
                if (pagina > 0) return NO_SUCH_PAGE;
                Graphics2D g = (Graphics2D) g0;
                g.translate(f.getImageableX(), f.getImageableY());
                g.setColor(Estilo.OSCURO);
                g.setFont(Estilo.fuente(Font.BOLD, 12f));
                g.drawString("APICUBA · UEB Apícola Pinar del Río", 0, 14);
                g.setFont(Estilo.fuente(Font.BOLD, 15f));
                g.drawString("Acuse de Recibo", 0, 40);
                int y = 70;
                for (String[] d : datos) {
                    g.setColor(Estilo.ETIQUETA);
                    g.setFont(Estilo.fuente(Font.BOLD, 9f));
                    g.drawString(d[0], 0, y);
                    g.setColor(Color.BLACK);
                    g.setFont(Estilo.fuente(Font.PLAIN, 10f));
                    g.drawString(d[1], 0, y + 14);
                    y += 38;
                }
                g.drawLine(0, y + 30, 150, y + 30);
                g.drawString("Firma del productor", 0, y + 44);
                return PAGE_EXISTS;
            }
        }, pf);
        try {
            if (!job.printDialog()) {
                // el usuario cerro el cuadro de impresion sin imprimir (curso alterno 9)
                Alerta.advertencia(this, FALLO_IMPRESION);
                return;
            }
            job.print();
        } catch (PrinterException e) {
            Alerta.advertencia(this, FALLO_IMPRESION);
        }
    }
}
