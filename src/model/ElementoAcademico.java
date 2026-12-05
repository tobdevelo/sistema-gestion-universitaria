package model;

import java.util.Objects;

public class ElementoAcademico {
    private final String id;
    private String nombre;
    private final String tipo;

    public ElementoAcademico(String id, String nombre, String tipo) {
        this.id = id.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.tipo = tipo.trim().toUpperCase();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre.trim();
    }

    public String getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return "[" + tipo + "] " + id + " - " + nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ElementoAcademico)) return false;
        ElementoAcademico that = (ElementoAcademico) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}