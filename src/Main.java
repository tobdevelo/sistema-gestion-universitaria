import model.Asignatura;
import model.ElementoAcademico;
import service.GestionUniversitariaService;
import tree.TreeNode;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final GestionUniversitariaService servicio = new GestionUniversitariaService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");
            procesarOpcion(opcion);
        } while (opcion != 0);
        System.out.println("Sistema Universitario finalizado.");
    }

    private static void mostrarMenu() {
        System.out.println("\n=======================================================");
        System.out.println("   SISTEMA DE GESTIÓN UNIVERSITARIA (ÁRBOL + GRAFO)");
        System.out.println("=======================================================");
        System.out.println("1.  Registrar elemento académico en la jerarquía");
        System.out.println("2.  Mostrar estructura jerárquica institucional (Árbol)");
        System.out.println("3.  Buscar elemento académico, padre e hijos directos");
        System.out.println("4.  Modificar nombre de un elemento académico");
        System.out.println("5.  Eliminar elemento académico (con validación)");
        System.out.println("6.  Ejecutar recorridos del árbol (Preorden y Por Niveles)");
        System.out.println("7.  Consultar nivel de un elemento y altura del árbol");
        System.out.println("8.  Registrar prerrequisito entre asignaturas (Arista)");
        System.out.println("9.  Eliminar prerrequisito entre asignaturas");
        System.out.println("10. Consultar prerrequisitos, materias abiertas y grados");
        System.out.println("11. Ejecutar recorrido BFS (Avance por niveles desde asignatura)");
        System.out.println("12. Ejecutar recorrido DFS (Cadena profunda de prerrequisitos)");
        System.out.println("13. Buscar ruta de prerrequisitos entre dos asignaturas");
        System.out.println("14. Validar integridad curricular (Detección de ciclos) y resumen");
        System.out.println("0.  Salir");
        System.out.println("=======================================================");
    }

    private static void procesarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> registrarElemento();
            case 2 -> {
                System.out.println("\n--- ESTRUCTURA JERÁRQUICA UNIVERSITARIA ---");
                servicio.getArbol().imprimirJerarquia();
            }
            case 3 -> buscarElemento();
            case 4 -> modificarElemento();
            case 5 -> eliminarElemento();
            case 6 -> mostrarRecorridosArbol();
            case 7 -> consultarNivelYAltura();
            case 8 -> registrarPrerrequisito();
            case 9 -> eliminarPrerrequisito();
            case 10 -> consultarConexionesGrafo();
            case 11 -> ejecutarBFS();
            case 12 -> ejecutarDFS();
            case 13 -> buscarRutaPrerrequisitos();
            case 14 -> {
                servicio.mostrarResumenSistema();
                System.out.println("\n--- RED DE PRERREQUISITOS (LISTA DE ADYACENCIA) ---");
                servicio.getGrafo().imprimirRed();
            }
            case 0 -> {}
            default -> System.out.println("Opción no válida.");
        }
    }

    private static void registrarElemento() {
        System.out.print("ID del nodo padre (ej. FAC-ING, PROG-SW, SW-S3): ");
        String idPadre = scanner.nextLine();
        System.out.print("Tipo (FACULTAD / PROGRAMA / SEMESTRE / ASIGNATURA): ");
        String tipo = scanner.nextLine().trim().toUpperCase();
        System.out.print("Código o ID único del nuevo elemento: ");
        String id = scanner.nextLine();
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        if ("ASIGNATURA".equals(tipo)) {
            int creditos = leerEntero("Número de créditos: ");
            System.out.println(servicio.registrarElementoJerarquico(idPadre, new Asignatura(id, nombre, creditos)));
        } else {
            System.out.println(servicio.registrarElementoJerarquico(idPadre, new ElementoAcademico(id, nombre, tipo)));
        }
    }

    private static void buscarElemento() {
        System.out.print("Ingrese ID a buscar (ej. IS301, PROG-SW): ");
        String id = scanner.nextLine();
        TreeNode<ElementoAcademico> nodo = servicio.getArbol().buscarNodo(id);
        if (nodo == null) {
            System.out.println("No se encontró ningún elemento con ID: " + id);
            return;
        }
        System.out.println("Encontrado: " + nodo.getData());
        ElementoAcademico padre = servicio.getArbol().obtenerPadre(id);
        System.out.println("Padre directo: " + (padre != null ? padre : "Ninguno (Es la raíz)"));
        List<ElementoAcademico> hijos = servicio.getArbol().obtenerHijos(id);
        System.out.println("Hijos directos (" + hijos.size() + "): " + (hijos.isEmpty() ? "Ninguno (Nodo hoja)" : hijos));
    }

    private static void modificarElemento() {
        System.out.print("Ingrese ID del elemento a modificar: ");
        String id = scanner.nextLine();
        System.out.print("Nuevo nombre: ");
        String nuevoNombre = scanner.nextLine();
        if (servicio.getArbol().modificarNombre(id, nuevoNombre)) {
            System.out.println("Nombre actualizado correctamente.");
        } else {
            System.out.println("No se encontró el ID indicado.");
        }
    }

    private static void eliminarElemento() {
        System.out.print("Ingrese ID del elemento a eliminar: ");
        String id = scanner.nextLine();
        System.out.println(servicio.eliminarElementoJerarquico(id));
    }

    private static void mostrarRecorridosArbol() {
        System.out.println("\n--- RECORRIDO PREORDEN (Profundidad: Raíz -> Subárboles) ---");
        for (ElementoAcademico e : servicio.getArbol().recorridoPreorden()) {
            System.out.println(" -> " + e);
        }
        System.out.println("\n--- RECORRIDO POR NIVELES (Amplitud con Queue) ---");
        for (String linea : servicio.getArbol().recorridoPorNiveles()) {
            System.out.println(" -> " + linea);
        }
    }

    private static void consultarNivelYAltura() {
        System.out.println("Altura total del árbol institucional: " + servicio.getArbol().calcularAltura());
        System.out.print("Ingrese ID de un elemento para consultar su nivel: ");
        String id = scanner.nextLine();
        int nivel = servicio.getArbol().calcularNivel(id);
        if (nivel == -1) {
            System.out.println("Elemento no encontrado.");
        } else {
            System.out.println("El elemento '" + id.toUpperCase() + "' se encuentra en el Nivel " + nivel + ".");
        }
    }

    private static void registrarPrerrequisito() {
        System.out.print("Código de asignatura PRERREQUISITO (origen): ");
        String origen = scanner.nextLine();
        System.out.print("Código de asignatura DESTINO (se desbloquea): ");
        String destino = scanner.nextLine();
        System.out.println(servicio.getGrafo().agregarPrerrequisito(origen, destino));
    }

    private static void eliminarPrerrequisito() {
        System.out.print("Código de asignatura origen: ");
        String origen = scanner.nextLine();
        System.out.print("Código de asignatura destino: ");
        String destino = scanner.nextLine();
        if (servicio.getGrafo().eliminarPrerrequisito(origen, destino)) {
            System.out.println("Prerrequisito eliminado.");
        } else {
            System.out.println("No existía esa conexión o los códigos son incorrectos.");
        }
    }

    private static void consultarConexionesGrafo() {
        System.out.print("Código de asignatura (ej. IS201): ");
        String cod = scanner.nextLine();
        Asignatura a = servicio.getGrafo().buscarVertice(cod);
        if (a == null) {
            System.out.println("Asignatura no encontrada en el grafo.");
            return;
        }
        System.out.println("Asignatura: " + a);
        System.out.println("Grado de entrada (prerrequisitos exigidos): " + servicio.getGrafo().gradoEntrada(cod));
        System.out.println("Grado de salida (materias que desbloquea): " + servicio.getGrafo().gradoSalida(cod));
        System.out.println("Materias que abre directamente: " + servicio.getGrafo().obtenerMateriasDesbloqueadas(cod));

        System.out.print("¿Desea verificar conexión directa con otra asignatura? (S/N): ");
        if (scanner.nextLine().equalsIgnoreCase("S")) {
            System.out.print("Código de asignatura destino: ");
            String dest = scanner.nextLine();
            boolean existe = servicio.getGrafo().existeConexionDirecta(cod, dest);
            System.out.println("¿Existe prerrequisito directo " + cod.toUpperCase() + " -> " + dest.toUpperCase() + "?: " + (existe ? "SÍ" : "NO"));
        }
    }

    private static void ejecutarBFS() {
        System.out.print("Código de asignatura inicial para BFS (ej. IS101): ");
        String cod = scanner.nextLine();
        List<String> recorrido = servicio.getGrafo().recorridoBFS(cod);
        if (recorrido.isEmpty()) {
            System.out.println("Asignatura no encontrada.");
            return;
        }
        System.out.println("\n--- RECORRIDO BFS (Por niveles de avance curricular) ---");
        recorrido.forEach(System.out::println);
    }

    private static void ejecutarDFS() {
        System.out.print("Código de asignatura inicial para DFS (ej. IS101): ");
        String cod = scanner.nextLine();
        List<Asignatura> recorrido = servicio.getGrafo().recorridoDFS(cod);
        if (recorrido.isEmpty()) {
            System.out.println("Asignatura no encontrada.");
            return;
        }
        System.out.println("\n--- RECORRIDO DFS (Exploración profunda de cadena académica) ---");
        recorrido.forEach(a -> System.out.println(" -> " + a));
    }

    private static void buscarRutaPrerrequisitos() {
        System.out.print("Código asignatura origen (ej. IS103): ");
        String origen = scanner.nextLine();
        System.out.print("Código asignatura destino (ej. IS402): ");
        String destino = scanner.nextLine();
        List<Asignatura> camino = servicio.getGrafo().buscarCamino(origen, destino);
        if (camino.isEmpty()) {
            System.out.println("No existe una cadena de prerrequisitos entre " + origen.toUpperCase() + " y " + destino.toUpperCase());
        } else {
            System.out.println("Ruta de prerrequisitos encontrada (" + (camino.size() - 1) + " saltos):");
            for (int i = 0; i < camino.size(); i++) {
                System.out.print(camino.get(i).getId() + (i < camino.size() - 1 ? " -> " : "\n"));
            }
        }
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número válido.");
            }
        }
    }
}