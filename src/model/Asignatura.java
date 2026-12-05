package model;

public class Asignatura extends ElementoAcademico {
    private int creditos;

    public Asignatura(String codigo, String nombre, int creditos) {
        super(codigo, nombre, "ASIGNATURA");
        this.creditos = creditos;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    @Override
    public String toString() {
        return "[ASIGNATURA] " + getId() + " - " + getNombre() + " (" + creditos + " créditos)";
    }
}