package apicuba.vista;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Lista desplegable con busqueda: al escribir se filtran los valores que
 * contienen el texto (sin distinguir mayusculas). Se usa en la lista
 * Productor de S08 (elemento C).
 */
public class ComboBusqueda<T> extends JComboBox<Object> {
    private static final long serialVersionUID = 1L;

    private final List<T> todos;
    private final JTextField editor;
    private boolean ajustando;
    private String ultimoFiltro = "";

    public ComboBusqueda(List<T> valores) {
        this.todos = new ArrayList<T>(valores);
        setEditable(true);
        setFont(Estilo.normal());
        setModel(new DefaultComboBoxModel<Object>(todos.toArray()));
        setSelectedIndex(-1);
        setMaximumRowCount(10);
        editor = (JTextField) getEditor().getEditorComponent();
        editor.setFont(Estilo.normal());
        editor.setBackground(Estilo.FONDO_CAMPO);
        editor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { programar(); }
            public void removeUpdate(DocumentEvent e) { programar(); }
            public void changedUpdate(DocumentEvent e) { }
        });
    }

    private void programar() {
        if (ajustando) return;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                filtrar();
            }
        });
    }

    private void filtrar() {
        if (ajustando) return;
        String t = editor.getText();
        Object sel = getSelectedItem();
        if (t.equals(ultimoFiltro) || (sel != null && !(sel instanceof String) && sel.toString().equals(t))) return;
        ultimoFiltro = t;
        ajustando = true;
        try {
            List<Object> coinciden = new ArrayList<Object>();
            String buscado = t.toLowerCase();
            for (T v : todos) if (v.toString().toLowerCase().contains(buscado)) coinciden.add(v);
            setModel(new DefaultComboBoxModel<Object>(coinciden.toArray()));
            setSelectedIndex(-1);
            editor.setText(t);
            editor.setCaretPosition(t.length());
        } finally {
            ajustando = false;
        }
        if (isShowing() && getItemCount() > 0) {
            hidePopup();
            showPopup();
        }
    }

    /** Valor elegido; null si el texto escrito no corresponde a ninguno. */
    @SuppressWarnings("unchecked")
    public T elegido() {
        Object sel = getSelectedItem();
        String texto = editor.getText().trim();
        if (sel != null && !(sel instanceof String) && sel.toString().equals(texto)) return (T) sel;
        for (T v : todos) if (v.toString().equals(texto)) return v;
        return null;
    }

    /** Selecciona un valor de la lista completa. */
    public void elegir(T valor) {
        ajustando = true;
        try {
            setModel(new DefaultComboBoxModel<Object>(todos.toArray()));
            setSelectedItem(valor);
            ultimoFiltro = valor == null ? "" : valor.toString();
        } finally {
            ajustando = false;
        }
    }

    public List<T> valores() {
        return todos;
    }
}
