package apicuba.modelo;

import java.math.BigDecimal;

/** Valor de un catalogo (rol, municipio, renglon, motivo de correccion). Seccion 2.2. */
public class Item {
    public final int id;
    public final String nombre;
    /** Solo para renglon: umbral de rendimiento en kg por colmena y mes. */
    public final BigDecimal umbral;

    public Item(int id, String nombre) {
        this(id, nombre, null);
    }

    public Item(int id, String nombre, BigDecimal umbral) {
        this.id = id;
        this.nombre = nombre;
        this.umbral = umbral;
    }

    @Override
    public String toString() {
        return nombre;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Item && ((Item) o).id == id && ((Item) o).nombre.equals(nombre);
    }

    @Override
    public int hashCode() {
        return id * 31 + nombre.hashCode();
    }
}
