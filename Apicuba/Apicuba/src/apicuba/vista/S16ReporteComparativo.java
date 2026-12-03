package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.negocio.ServicioReportes;
import apicuba.negocio.ValidacionException;
import apicuba.util.Formato;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla S16. Generar Reporte Comparativo - CUS-04. Tarjeta de 860 px.
 * El resumen, el detalle, el grafico y Exportar a PDF se ocultan hasta pulsar Generar.
 */
public class S16ReporteComparativo extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** A. Renglon Productivo */
    private final JComboBox<Object> renglon;
    /** B. Anio */
    private final JComboBox<Object> anio = Componentes.combo("-- Seleccionar año --", ServicioReportes.aniosDisponibles());
    /** D. Resumen del anio */
    private final JLabel[] cifras = new JLabel[4];
    private final JLabel[] nombres = new JLabel[4];
    /** E. Detalle mensual */
    private final Tabla detalle = new Tabla("Mes", "Real del mes (t)", "Real acumulado (t)", "Estado del mes");
    /** F. Grafico comparativo */
    private final GraficoComparativo grafico = new GraficoComparativo();
    /** H. Exportar a PDF */
    private final Componentes.Boton exportar = Componentes.primario("Exportar a PDF");
    private final JPanel resultados = new JPanel();
    private ServicioReportes.Reporte reporte;

    public S16ReporteComparativo() {
        super(860, true, false, false);
        List<Item> renglones = new ArrayList<Item>();
        try {
            renglones = CatalogoDAO.renglones();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        renglon = Componentes.combo("-- Seleccionar renglón --", renglones);
        // valores iniciales: Miel y el anio en curso
        if (renglon.getItemCount() > 1) renglon.setSelectedIndex(1);
        anio.setSelectedIndex(anio.getItemCount() - 1);

        titulo("Generar Reporte Comparativo");
        subtitulo("Producción real validada frente a la producción proyectada (metas al 2030).");
        separar(16);
        // C. Generar
        Componentes.Boton generar = Componentes.primario("Generar");
        agregar(filtros(new JComponent[] {Componentes.campo("Renglón Productivo", true, renglon),
            Componentes.campo("Año", true, anio)}, new double[] {1, 1}, generar));
        separar(18);

        resultados.setOpaque(false);
        resultados.setLayout(new BoxLayout(resultados, BoxLayout.Y_AXIS));
        resultados.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel resumen = new JPanel(new GridLayout(1, 4, 12, 0));
        resumen.setOpaque(false);
        resumen.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int i = 0; i < 4; i++) {
            JPanel c = new JPanel() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Componentes.suavizar(g);
                    g.setColor(Estilo.SELECCION);
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g.dispose();
                }
            };
            c.setOpaque(false);
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
            c.setBorder(new EmptyBorder(10, 12, 10, 12));
            nombres[i] = new JLabel(" ");
            nombres[i].setFont(Estilo.fuente(Font.BOLD, 11f));
            nombres[i].setForeground(Estilo.ETIQUETA);
            cifras[i] = new JLabel(" ");
            cifras[i].setFont(Estilo.fuente(Font.BOLD, 17f));
            cifras[i].setForeground(Estilo.OSCURO);
            c.add(nombres[i]);
            c.add(cifras[i]);
            resumen.add(c);
        }
        resumen.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, resumen.getPreferredSize().height));
        resultados.add(Tabla.conTitulo("Resumen del año", resumen));
        resultados.add(Componentes.espacio(14));
        detalle.mensajeVacio(null);
        detalle.setRowSelectionAllowed(false);
        detalle.columnaEstado(3);
        resultados.add(Tabla.conTitulo("Detalle mensual", detalle.enPanel(220)));
        resultados.add(Componentes.espacio(14));
        grafico.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultados.add(Tabla.conTitulo("Gráfico comparativo", grafico));
        resultados.setVisible(false);
        agregar(resultados);
        separar(18);

        // G. Volver    H. Exportar a PDF (oculto hasta Generar)
        Componentes.Boton volver = Componentes.secundario("Volver");
        exportar.setVisible(false);
        agregar(Componentes.botones(volver, exportar));

        generar.addActionListener(e -> generar());
        volver.addActionListener(e -> Ventana.ir(new S15MenuEspecialistaApicuba()));
        exportar.addActionListener(e -> exportar());
    }

    @Override
    public Component primerFoco() {
        return renglon;
    }

    /** Lineas 3 a 10 de CUS-04. */
    private void generar() {
        reporte = null;
        resultados.setVisible(false);
        exportar.setVisible(false);
        try {
            reporte = ServicioReportes.generar(Componentes.<Item>elegido(renglon), Componentes.<Integer>elegido(anio));
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
            revalidate();
            return;
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
            return;
        }
        // D. Resumen (curso alterno 4: indica los meses validados)
        nombres[0].setText("Real validado (" + reporte.mesesValidados + " meses)");
        cifras[0].setText(Formato.t(reporte.realT) + " t");
        nombres[1].setText("Proyección");
        cifras[1].setText(Formato.t(reporte.proyeccionT) + " t");
        nombres[2].setText("Diferencia");
        cifras[2].setText(Formato.t(reporte.diferenciaT) + " t");
        cifras[2].setForeground(reporte.diferenciaT.signum() < 0 ? Estilo.ROJO : Estilo.VERDE);
        nombres[3].setText("Cumplimiento");
        cifras[3].setText(Formato.porcentaje(reporte.cumplimiento));
        // E. Detalle mensual
        detalle.limpiar();
        for (ServicioReportes.FilaMes f : reporte.meses) {
            detalle.agregar(Formato.MESES[f.mes - 1], f.validada ? Formato.t(f.realT) : "—",
                    f.validada ? Formato.t(f.acumuladoT) : "—", f.validada ? "Validada" : "Sin validar");
        }
        // F. Grafico; se habilita H
        grafico.mostrar(reporte);
        resultados.setVisible(true);
        exportar.setVisible(true);
        exportar.setEnabled(true);
        revalidate();
        repaint();
    }

    /** Lineas 11 a 15 de CUS-04 y cursos alternos 5 y 6. */
    private void exportar() {
        if (reporte == null) return;
        String nombre = ServicioReportes.nombreArchivo(reporte);
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar como");
        fc.setSelectedFile(new File(fc.getCurrentDirectory(), nombre));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return; // curso alterno 5
        File archivo = fc.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".pdf");
        }
        try {
            ServicioReportes.exportarPdf(reporte, archivo);
            Alerta.exito(this, "Se exportó exitosamente el reporte " + archivo.getName());
        } catch (IOException e) {
            Alerta.advertencia(this, "No se pudo guardar el archivo PDF. Verifique la ubicación seleccionada "
                    + "e intente nuevamente.");
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
