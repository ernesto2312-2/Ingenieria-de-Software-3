package apicuba.vista;

import apicuba.modelo.Item;
import apicuba.modelo.Productor;
import apicuba.negocio.ServicioConsolidacion;
import apicuba.negocio.ValidacionException;
import apicuba.negocio.Validaciones;
import apicuba.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Pantalla S11. Consolidar Informacion de Produccion - CUS-02. Tarjeta de 860 px.
 * El resumen, el detalle y Enviar a Validacion se ocultan hasta pulsar Consolidar.
 */
public class S11ConsolidarProduccion extends Pantalla {
    private static final long serialVersionUID = 1L;

    /** A. Mes */
    private final JComboBox<Object> mes = Componentes.combo("-- Seleccionar mes --", Arrays.asList(Formato.MESES));
    /** B. Anio */
    private final JComboBox<Object> anio;
    /** D. Resumen provincial */
    private final Tabla resumen = new Tabla("Renglón", "Productores que reportaron", "Total (kg)", "Total (t)");
    /** E. Detalle por productor */
    private final Tabla detalle = new Tabla("Registro", "Productor", "Municipio", "Miel (kg)", "Cera (kg)",
            "Propóleo (kg)");
    /** F. Productores sin registro */
    private final JLabel sinRegistro = new JLabel();
    private final Tabla listaSinRegistro = new Tabla("Registro", "Nombre y Apellidos", "Municipio");
    private final JScrollPane panelSinRegistro;
    /** H. Enviar a Validacion */
    private final Componentes.Boton enviar = Componentes.primario("Enviar a Validación");
    private final JPanel resultados = new JPanel();
    private ServicioConsolidacion.Calculo calculo;

    public S11ConsolidarProduccion() {
        super(860, true, false, false);
        List<Integer> anios = new ArrayList<Integer>();
        LocalDate hoy = LocalDate.now();
        for (int a = Validaciones.PRIMER_ANIO; a <= hoy.getYear(); a++) anios.add(a);
        anio = Componentes.combo("-- Seleccionar año --", anios);
        // valor inicial: el mes anterior al actual (el ultimo cerrado)
        LocalDate anterior = hoy.minusMonths(1);
        mes.setSelectedIndex(anterior.getMonthValue());
        anio.setSelectedItem(anterior.getYear());

        titulo("Consolidar Información de Producción");
        subtitulo("Agrupa los registros del período en estado Registrado y obtiene los totales provinciales.");
        separar(16);
        // C. Consolidar
        Componentes.Boton consolidar = Componentes.primario("Consolidar");
        agregar(filtros(new JComponent[] {Componentes.campo("Mes", true, mes), Componentes.campo("Año", true, anio)},
                new double[] {1, 1}, consolidar));
        separar(16);

        resultados.setOpaque(false);
        resultados.setLayout(new javax.swing.BoxLayout(resultados, javax.swing.BoxLayout.Y_AXIS));
        resultados.setAlignmentX(Component.LEFT_ALIGNMENT);
        resumen.mensajeVacio(null);
        resumen.setRowSelectionAllowed(false);
        detalle.mensajeVacio(null);
        detalle.anchos(90, 230, 150, 90, 90, 100);
        resultados.add(Tabla.conTitulo("Resumen provincial", resumen.enPanel(130)));
        resultados.add(Componentes.espacio(14));
        resultados.add(Tabla.conTitulo("Detalle por productor", detalle.enPanel(190)));
        resultados.add(Componentes.espacio(10));
        sinRegistro.setFont(Estilo.fuente(Font.BOLD, 12f));
        sinRegistro.setForeground(Estilo.MIEL);
        sinRegistro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sinRegistro.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultados.add(sinRegistro);
        panelSinRegistro = listaSinRegistro.enPanel(120);
        panelSinRegistro.setVisible(false);
        resultados.add(Componentes.espacio(6));
        resultados.add(panelSinRegistro);
        resultados.setVisible(false);
        agregar(resultados);
        separar(18);

        // G. Cancelar    H. Enviar a Validacion (oculto hasta Consolidar)
        Componentes.Boton cancelar = Componentes.secundario("Cancelar");
        enviar.setVisible(false);
        agregar(Componentes.botones(cancelar, enviar));

        consolidar.addActionListener(e -> consolidar());
        cancelar.addActionListener(e -> Ventana.ir(new S10MenuResponsable()));
        enviar.addActionListener(e -> enviar());
        sinRegistro.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // al hacer clic despliega la lista de productores sin registro
                panelSinRegistro.setVisible(!panelSinRegistro.isVisible());
                revalidate();
                repaint();
            }
        });
        // al cambiar el periodo se descarta el calculo anterior
        mes.addActionListener(e -> ocultar());
        anio.addActionListener(e -> ocultar());
    }

    @Override
    public Component primerFoco() {
        return mes;
    }

    private void ocultar() {
        calculo = null;
        resultados.setVisible(false);
        enviar.setVisible(false);
        revalidate();
    }

    /** Lineas 3 a 9 de CUS-02. */
    private void consolidar() {
        ocultar();
        try {
            Integer m = mes.getSelectedIndex() > 0 ? mes.getSelectedIndex() : null;
            calculo = ServicioConsolidacion.calcular(m, Componentes.<Integer>elegido(anio));
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
            return;
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
            return;
        }
        resumen.limpiar();
        for (Item r : calculo.renglones) {
            BigDecimal kg = calculo.totalKgPorRenglon.get(r.id);
            if (kg == null) continue;
            resumen.agregar(r.nombre, calculo.productoresPorRenglon.get(r.id), Formato.kg(kg),
                    Formato.t(Formato.aToneladas(kg)));
        }
        detalle.limpiar();
        for (ServicioConsolidacion.FilaDetalle f : calculo.detalle) {
            Object[] fila = new Object[6];
            fila[0] = f.registroApicola;
            fila[1] = f.productor;
            fila[2] = f.municipio;
            int i = 3;
            for (Item r : calculo.renglones) {
                BigDecimal v = f.kgPorRenglon.get(r.id);
                fila[i++] = v == null ? "—" : Formato.kg(v);
            }
            detalle.agregar(fila);
        }
        listaSinRegistro.limpiar();
        for (Productor p : calculo.sinRegistro) {
            listaSinRegistro.agregar(p.registroApicola, p.nombreApellidos, p.municipio);
        }
        int n = calculo.sinRegistro.size();
        sinRegistro.setText("<html><u>Productores sin registro: " + n + "</u>"
                + (n > 0 ? " (ver lista)" : "") + "</html>");
        panelSinRegistro.setVisible(false);
        resultados.setVisible(true);
        // 9. Enviar a Validacion se habilita solo si el control de integridad se supera (MV-10 paso 7)
        enviar.setVisible(true);
        enviar.setEnabled(calculo.integridadCorrecta);
        revalidate();
        repaint();
    }

    /** Lineas 10 a 13 de CUS-02 y curso alterno 6. */
    private void enviar() {
        if (calculo == null) return;
        String confirmacion = ServicioConsolidacion.confirmacionSinRegistro(calculo);
        if (confirmacion != null && !Alerta.confirmar(this, confirmacion)) return;
        try {
            String codigo = ServicioConsolidacion.enviarAValidacion(calculo);
            if (codigo == null) return;
            Alerta.exito(this, "Se envió a validación la consolidación " + codigo);
            Ventana.ir(new S10MenuResponsable());
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
