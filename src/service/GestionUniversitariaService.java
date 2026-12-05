package service;

import graph.GrafoPrerrequisitos;
import model.Asignatura;
import model.ElementoAcademico;
import tree.ArbolUniversitario;
import tree.TreeNode;

import java.util.List;

public class GestionUniversitariaService {
    private final ArbolUniversitario arbol;
    private final GrafoPrerrequisitos grafo;

    public GestionUniversitariaService() {
        ElementoAcademico raiz = new ElementoAcademico("UDC", "Universidad de Cartagena", "UNIVERSIDAD");
        this.arbol = new ArbolUniversitario(raiz);
        this.grafo = new GrafoPrerrequisitos();
        cargarDatosIniciales();
    }

    public ArbolUniversitario getArbol() {
        return arbol;
    }

    public GrafoPrerrequisitos getGrafo() {
        return grafo;
    }

    // Precarga 23 nodos en el árbol (5 niveles) y 12 vértices con 19 aristas en el grafo
    private void cargarDatosIniciales() {
        // Nivel 1: Facultades
        arbol.insertar("UDC", new ElementoAcademico("FAC-ING", "Facultad de Ingeniería", "FACULTAD"));
        arbol.insertar("UDC", new ElementoAcademico("FAC-ECO", "Facultad de Ciencias Económicas", "FACULTAD"));

        // Nivel 2: Programas
        arbol.insertar("FAC-ING", new ElementoAcademico("PROG-SW", "Ingeniería de Software", "PROGRAMA"));
        arbol.insertar("FAC-ING", new ElementoAcademico("PROG-SIS", "Ingeniería de Sistemas", "PROGRAMA"));
        arbol.insertar("FAC-ECO", new ElementoAcademico("PROG-ADM", "Administración de Empresas", "PROGRAMA"));

        // Nivel 3: Semestres
        arbol.insertar("PROG-SW", new ElementoAcademico("SW-S1", "Semestre I", "SEMESTRE"));
        arbol.insertar("PROG-SW", new ElementoAcademico("SW-S2", "Semestre II", "SEMESTRE"));
        arbol.insertar("PROG-SW", new ElementoAcademico("SW-S3", "Semestre III", "SEMESTRE"));
        arbol.insertar("PROG-SW", new ElementoAcademico("SW-S4", "Semestre IV", "SEMESTRE"));
        arbol.insertar("PROG-SIS", new ElementoAcademico("SIS-S1", "Semestre I (Sistemas)", "SEMESTRE"));
        arbol.insertar("PROG-ADM", new ElementoAcademico("ADM-S1", "Semestre I (Administración)", "SEMESTRE"));

        // Nivel 4: Asignaturas (Hojas del árbol y Vértices del grafo)
        registrarAsignatura("SW-S1", new Asignatura("IS101", "Introducción a la Programación", 4));
        registrarAsignatura("SW-S1", new Asignatura("IS102", "Cálculo Diferencial", 4));
        registrarAsignatura("SW-S1", new Asignatura("IS103", "Lógica Matemática", 3));

        registrarAsignatura("SW-S2", new Asignatura("IS201", "Programación Orientada a Objetos", 4));
        registrarAsignatura("SW-S2", new Asignatura("IS202", "Cálculo Integral", 4));
        registrarAsignatura("SW-S2", new Asignatura("IS203", "Matemáticas Discretas", 3));

        registrarAsignatura("SW-S3", new Asignatura("IS301", "Estructuras de Datos", 4));
        registrarAsignatura("SW-S3", new Asignatura("IS302", "Bases de Datos I", 3));
        registrarAsignatura("SW-S3", new Asignatura("IS303", "Estadística y Probabilidad", 3));

        registrarAsignatura("SW-S4", new Asignatura("IS401", "Ingeniería de Software I", 4));
        registrarAsignatura("SW-S4", new Asignatura("IS402", "Bases de Datos II", 3));
        registrarAsignatura("SW-S4", new Asignatura("IS403", "Análisis de Algoritmos", 3));

        // 19 Aristas dirigidas (Prerrequisitos)
        grafo.agregarPrerrequisito("IS101", "IS201");
        grafo.agregarPrerrequisito("IS101", "IS302");
        grafo.agregarPrerrequisito("IS102", "IS202");
        grafo.agregarPrerrequisito("IS102", "IS303");
        grafo.agregarPrerrequisito("IS103", "IS203");
        grafo.agregarPrerrequisito("IS103", "IS201");
        grafo.agregarPrerrequisito("IS201", "IS301");
        grafo.agregarPrerrequisito("IS201", "IS302");
        grafo.agregarPrerrequisito("IS201", "IS401");
        grafo.agregarPrerrequisito("IS202", "IS303");
        grafo.agregarPrerrequisito("IS203", "IS301");
        grafo.agregarPrerrequisito("IS203", "IS403");
        grafo.agregarPrerrequisito("IS301", "IS401");
        grafo.agregarPrerrequisito("IS301", "IS403");
        grafo.agregarPrerrequisito("IS302", "IS401");
        grafo.agregarPrerrequisito("IS302", "IS402");
        grafo.agregarPrerrequisito("IS303", "IS403");
        grafo.agregarPrerrequisito("IS401", "IS402");
        grafo.agregarPrerrequisito("IS403", "IS401");
    }

    // Operación integrada: registra en el árbol y, si es asignatura, la añade como vértice al grafo
    public String registrarElementoJerarquico(String idPadre, ElementoAcademico elemento) {
        TreeNode<ElementoAcademico> padre = arbol.buscarNodo(idPadre);
        if (padre == null) {
            return "ERROR: No existe el elemento padre con ID " + idPadre;
        }
        if (arbol.insertar(idPadre, elemento)) {
            if (elemento instanceof Asignatura) {
                grafo.agregarVertice((Asignatura) elemento);
            }
            return "OK: " + elemento + " registrado bajo '" + padre.getData().getNombre() + "'.";
        }
        return "ERROR: Ya existe un elemento con el ID " + elemento.getId();
    }

    public boolean registrarAsignatura(String idSemestre, Asignatura asignatura) {
        if (arbol.insertar(idSemestre, asignatura)) {
            grafo.agregarVertice(asignatura);
            return true;
        }
        return false;
    }

    // Operación integrada: elimina del árbol y limpia sus vértices/aristas en el grafo si es asignatura
    public String eliminarElementoJerarquico(String id) {
        TreeNode<ElementoAcademico> nodo = arbol.buscarNodo(id);
        if (nodo == null) {
            return "ERROR: No se encontró el elemento " + id;
        }
        boolean esAsignatura = nodo.getData() instanceof Asignatura;
        String resultado = arbol.eliminar(id);
        if (resultado.startsWith("OK") && esAsignatura) {
            grafo.eliminarVertice(id);
            resultado += " También se eliminó su vértice y prerrequisitos en la malla curricular.";
        }
        return resultado;
    }

    public void mostrarResumenSistema() {
        System.out.println("\n=== RESUMEN INTEGRADO DEL SISTEMA UNIVERSITARIO ===");
        System.out.println("Altura del árbol institucional: " + arbol.calcularAltura() + " niveles de profundidad.");
        System.out.println("Total de asignaturas en malla (vértices): " + grafo.totalVertices());
        System.out.println("Total de prerrequisitos activos (aristas): " + grafo.totalAristas());
        List<Asignatura> ciclo = grafo.detectarCicloCurricular();
        if (ciclo.isEmpty()) {
            System.out.println("Estado curricular: VÁLIDO (Sin ciclos de prerrequisitos).");
        } else {
            System.out.println("ALERTA CURRICULAR: Se detectó un ciclo -> " + ciclo);
        }
    }
}