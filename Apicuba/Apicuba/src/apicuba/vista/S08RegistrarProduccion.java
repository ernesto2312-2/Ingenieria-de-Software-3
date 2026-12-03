package apicuba.vista;

import apicuba.datos.CatalogoDAO;
import apicuba.modelo.Item;
import apicuba.modelo.Productor;
import apicuba.modelo.RegistroProduccion;
import apicuba.negocio.ServicioRegistro;
import apicuba.negocio.ValidacionException;
import apicuba.negocio.Validaciones;
import apicuba.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Pantalla S08. Registrar Datos de Produccion - CUS-01. Tarjeta de 620 px.
 * Con un registro abre en modo correccion (curso alterno 8).
 */
public class S08RegistrarProduccion extends Pantalla {
    private static final long serialVersionUID = 1L;

    private final RegistroProduccion registro;
    private final LocalDateTime fechaEntrega;
    /** A. Codigo de Registro (autogenerado) */
    private final Componentes.CampoTexto codigo = new Componentes.CampoTexto(null, 0);
    /** B. Fecha de Entrega (autogenerado) */
    private final Componentes.CampoTexto fecha = new Componentes.CampoTexto(null, 0);
    /** C. Productor (lista con busqueda: solo productores Activos) */
    private final ComboBusqueda<Productor> productor;
    /** D. Renglon Productivo */
    private final JComboBox<Object> renglon;
    /** E. Mes */
    private final JComboBox<Object> mes = Componentes.combo("-- Seleccionar mes --", Arrays.asList(Formato.MESES));
    /** F. Anio */
    private final JComboBox<Object> anio;
    /** G. Cantidad Entregada (kg) */
    private final Componentes.CampoTexto cantidad = new Componentes.CampoTexto("0.0", 10);
    /** H. Colmenas en Produccion */
    private final Componentes.CampoTexto colmenas = new Componentes.CampoTexto("Entero", 6);
    /** I. Observaciones (perfil TL-1, hasta 300) */
    private final Componentes.AreaTexto observaciones = new Componentes.AreaTexto(300, 3);

    /** registro == null: + Nuevo Registro; si no, Corregir. */
    public S08RegistrarProduccion(RegistroProduccion registro) {
        super(620, true, false, false);
        this.registro = registro;
        boolean correccion = registro != null;
        List<Productor> activos = new ArrayList<Productor>();
        List<Item> renglones = new ArrayList<Item>();
        String[] solicitud = null;
        String codigoTexto = "";
        try {
            activos = ServicioRegistro.productoresActivos();
            renglones = CatalogoDAO.renglones();
            if (correccion) solicitud = ServicioRegistro.motivoCorreccion(registro);
            else codigoTexto = ServicioRegistro.codigoNuevo();
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
        productor = new ComboBusqueda<Productor>(activos);
        renglon = Componentes.combo("-- Seleccionar renglón --", renglones);
        List<Integer> anios = new ArrayList<Integer>();
        LocalDate hoy = LocalDate.now();
        for (int a = Validaciones.PRIMER_ANIO; a <= hoy.getYear(); a++) anios.add(a);
        anio = Componentes.combo("-- Seleccionar año --", anios);
        fechaEntrega = correccion ? registro.fechaEntrega : LocalDateTime.now().withSecond(0).withNano(0);

        titulo(correccion ? "Corregir Datos de Producción" : "Registrar Datos de Producción");
        if (solicitud != null) {
            // subtitulo en #C62828 con el motivo y la descripcion de la solicitud de correccion (CUS-05)
            JLabel aviso = new JLabel("<html>Corrección solicitada · Motivo: " + solicitud[0] + ". "
                    + solicitud[1].replace("<", "&lt;") + "</html>");
            aviso.setFont(Estilo.fuente(Font.BOLD, 11.5f));
            aviso.setForeground(Estilo.ROJO);
            separar(3);
            agregar(aviso);
        } else {
            subtitulo("Entrega del productor en papel o en soporte digital. La unidad de captura es el kilogramo.");
        }
        separar(16);

        codigo.setText(correccion ? registro.codigo : codigoTexto);
        codigo.soloLectura(true);
        fecha.setText(fechaEntrega.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        fecha.soloLectura(true);
        agregar(Componentes.fila(Componentes.campo("Código de Registro", false, codigo),
                Componentes.campo("Fecha de Entrega", false, fecha)));
        separar(12);
        agregar(Componentes.campo("Productor", true, productor));
        separar(12);
        agregar(Componentes.campo("Renglón Productivo", true, renglon));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Mes", true, mes), Componentes.campo("Año", true, anio)));
        separar(12);
        agregar(Componentes.fila(Componentes.campo("Cantidad Entregada (kg)", true, cantidad),
                Componentes.campo("Colmenas en Producción", true, colmenas)));
        separar(12);
        agregar(Componentes.campo("Observaciones", false, observaciones));
        separar(20);
        // J. Cancelar    K. Guardar y Emitir Acuse
        Componentes.Boton cancelar = Componentes.secundario("Cancelar");
        Componentes.Boton guardar = Componentes.primario("Guardar y Emitir Acuse");
        agregar(Componentes.botones(cancelar, guardar));

        if (correccion) {
            for (Productor p : productor.valores()) if (p.id == registro.idProductor) productor.elegir(p);
            for (int i = 0; i < renglon.getItemCount(); i++) {
                Object o = renglon.getItemAt(i);
                if (o instanceof Item && ((Item) o).id == registro.idRenglon) renglon.setSelectedIndex(i);
            }
            mes.setSelectedIndex(registro.mes);
            anio.setSelectedItem(registro.anio);
            cantidad.setText(registro.cantidadKg.toPlainString());
            colmenas.setText(String.valueOf(registro.colmenasProduccion));
            observaciones.setText(registro.observaciones);
        } else {
            // Mes y Anio en el mes en curso
            mes.setSelectedIndex(hoy.getMonthValue());
            anio.setSelectedItem(hoy.getYear());
        }
        cancelar.addActionListener(e -> Ventana.ir(new S07RegistrosProduccion(S07RegistrosProduccion.Origen.INFORMATICA)));
        guardar.addActionListener(e -> guardar());
    }

    @Override
    public Component primerFoco() {
        return productor;
    }

    /** Lineas 6 a 12 de CUS-01 (y curso alterno 8 al corregir). */
    private void guardar() {
        try {
            Integer m = mes.getSelectedIndex() > 0 ? mes.getSelectedIndex() : null;
            ServicioRegistro.Resultado res = ServicioRegistro.validar(registro == null ? 0 : registro.id, fechaEntrega,
                    productor.elegido(), Componentes.<Item>elegido(renglon), m, Componentes.<Integer>elegido(anio),
                    cantidad.getText(), colmenas.getText(), observaciones.getText());
            // 10. Rendimiento atipico: alerta de confirmacion (curso alterno 7)
            boolean confirmado = false;
            if (res.confirmacion != null) {
                if (!Alerta.confirmar(this, res.confirmacion)) return;
                confirmado = true;
            }
            // 11. Almacena el registro
            int id = ServicioRegistro.guardar(res, confirmado);
            if (registro != null) Alerta.exito(this, "Se corrigió exitosamente el registro " + registro.codigo);
            // 12. Acuse de Recibo
            Ventana.ir(new S09AcuseRecibo(id, S07RegistrosProduccion.Origen.INFORMATICA));
        } catch (ValidacionException e) {
            Alerta.advertencia(this, e.getMessage());
        } catch (SQLException e) {
            Alerta.errorTecnico(this, e);
        }
    }
}
