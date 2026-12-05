package graph;

import model.Asignatura;
import java.util.*;

public class GrafoPrerrequisitos {
    // Lista de adyacencia: Asignatura prerrequisito -> Lista de asignaturas que desbloquea
    private final Map<Asignatura, List<Asignatura>> adyacencias;

    public GrafoPrerrequisitos() {
        this.adyacencias = new LinkedHashMap<>();
    }

    // 1. Agregar un vértice (Asignatura)
    public boolean agregarVertice(Asignatura asignatura) {
        if (asignatura == null || adyacencias.containsKey(asignatura)) {
            return false;
        }
        adyacencias.put(asignatura, new ArrayList<>());
        return true;
    }

    // Buscar vértice por código
    public Asignatura buscarVertice(String codigo) {
        if (codigo == null) return null;
        for (Asignatura a : adyacencias.keySet()) {
            if (a.getId().equalsIgnoreCase(codigo.trim())) {
                return a;
            }
        }
        return null;
    }

    // 2. Eliminar un vértice y limpiar todas sus conexiones entrantes y salientes
    public boolean eliminarVertice(String codigo) {
        Asignatura objetivo = buscarVertice(codigo);
        if (objetivo == null) return false;

        // Eliminar aristas entrantes desde otros vértices
        for (List<Asignatura> vecinos : adyacencias.values()) {
            vecinos.remove(objetivo);
        }
        // Eliminar el vértice y sus aristas salientes
        adyacencias.remove(objetivo);
        return true;
    }

    // 3. Agregar conexión dirigida: origen (prerrequisito) -> destino (materia siguiente)
    public String agregarPrerrequisito(String codOrigen, String codDestino) {
        Asignatura origen = buscarVertice(codOrigen);
        Asignatura destino = buscarVertice(codDestino);

        if (origen == null || destino == null) {
            return "ERROR: Ambas asignaturas deben existir en la red de prerrequisitos.";
        }
        if (origen.equals(destino)) {
            return "ERROR: Una asignatura no puede ser prerrequisito de sí misma.";
        }
        List<Asignatura> vecinos = adyacencias.get(origen);
        if (vecinos.contains(destino)) {
            return "AVISO: Ese prerrequisito ya existe.";
        }
        vecinos.add(destino);
        return "OK: Prerrequisito agregado (" + origen.getId() + " -> " + destino.getId() + ").";
    }

    // 4. Eliminar conexión dirigida
    public boolean eliminarPrerrequisito(String codOrigen, String codDestino) {
        Asignatura origen = buscarVertice(codOrigen);
        Asignatura destino = buscarVertice(codDestino);
        if (origen == null || destino == null) return false;
        return adyacencias.get(origen).remove(destino);
    }

    // 5. Consultar conexiones salientes (materias que desbloquea)
    public List<Asignatura> obtenerMateriasDesbloqueadas(String codigo) {
        Asignatura origen = buscarVertice(codigo);
        if (origen == null) return Collections.emptyList();
        return new ArrayList<>(adyacencias.get(origen));
    }

    // 6. Verificar conexión directa entre dos vértices
    public boolean existeConexionDirecta(String codOrigen, String codDestino) {
        Asignatura origen = buscarVertice(codOrigen);
        Asignatura destino = buscarVertice(codDestino);
        if (origen == null || destino == null) return false;
        return adyacencias.get(origen).contains(destino);
    }

    // 7. Consultar grado de salida (cuántas materias abre) y grado de entrada (cuántos prerrequisitos exige)
    public int gradoSalida(String codigo) {
        Asignatura a = buscarVertice(codigo);
        return (a == null) ? -1 : adyacencias.get(a).size();
    }

    public int gradoEntrada(String codigo) {
        Asignatura objetivo = buscarVertice(codigo);
        if (objetivo == null) return -1;
        int contador = 0;
        for (List<Asignatura> vecinos : adyacencias.values()) {
            if (vecinos.contains(objetivo)) {
                contador++;
            }
        }
        return contador;
    }

    // 8. Recorrido BFS (Amplitud con Queue: muestra niveles de avance académico desde una materia)
    public List<String> recorridoBFS(String codInicio) {
        List<String> resultado = new ArrayList<>();
        Asignatura inicio = buscarVertice(codInicio);
        if (inicio == null) return resultado;

        Set<Asignatura> visitados = new HashSet<>();
        Queue<Asignatura> cola = new LinkedList<>();

        visitados.add(inicio);
        cola.offer(inicio);
        int nivel = 0;

        while (!cola.isEmpty()) {
            int tamNivel = cola.size();
            for (int i = 0; i < tamNivel; i++) {
                Asignatura actual = cola.poll();
                resultado.add("Nivel " + nivel + " -> " + actual.getId() + " (" + actual.getNombre() + ")");
                for (Asignatura vecino : adyacencias.get(actual)) {
                    if (!visitados.contains(vecino)) {
                        visitados.add(vecino);
                        cola.offer(vecino);
                    }
                }
            }
            nivel++;
        }
        return resultado;
    }

    // 9. Recorrido DFS (Profundidad: sigue una cadena completa de prerrequisitos hasta el final)
    public List<Asignatura> recorridoDFS(String codInicio) {
        List<Asignatura> resultado = new ArrayList<>();
        Asignatura inicio = buscarVertice(codInicio);
        if (inicio == null) return resultado;

        Set<Asignatura> visitados = new HashSet<>();
        dfsRecursivo(inicio, visitados, resultado);
        return resultado;
    }

    private void dfsRecursivo(Asignatura actual, Set<Asignatura> visitados, List<Asignatura> resultado) {
        visitados.add(actual);
        resultado.add(actual);
        for (Asignatura vecino : adyacencias.get(actual)) {
            if (!visitados.contains(vecino)) {
                dfsRecursivo(vecino, visitados, resultado);
            }
        }
    }

    // 10. Buscar camino de prerrequisitos entre dos asignaturas (usando BFS para ruta más corta)
    public List<Asignatura> buscarCamino(String codOrigen, String codDestino) {
        Asignatura origen = buscarVertice(codOrigen);
        Asignatura destino = buscarVertice(codDestino);
        if (origen == null || destino == null) return Collections.emptyList();

        Map<Asignatura, Asignatura> predecesores = new HashMap<>();
        Queue<Asignatura> cola = new LinkedList<>();
        Set<Asignatura> visitados = new HashSet<>();

        visitados.add(origen);
        cola.offer(origen);

        while (!cola.isEmpty()) {
            Asignatura actual = cola.poll();
            if (actual.equals(destino)) {
                return reconstruirCamino(predecesores, origen, destino);
            }
            for (Asignatura vecino : adyacencias.get(actual)) {
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    predecesores.put(vecino, actual);
                    cola.offer(vecino);
                }
            }
        }
        return Collections.emptyList();
    }

    private List<Asignatura> reconstruirCamino(Map<Asignatura, Asignatura> predecesores, Asignatura origen, Asignatura destino) {
        LinkedList<Asignatura> camino = new LinkedList<>();
        Asignatura paso = destino;
        while (paso != null) {
            camino.addFirst(paso);
            if (paso.equals(origen)) break;
            paso = predecesores.get(paso);
        }
        return camino;
    }

    // 11. Algoritmo aplicado: Detección de ciclos curriculares (DFS con 3 estados: 0=No visitado, 1=Visitando, 2=Visitado)
    public List<Asignatura> detectarCicloCurricular() {
        Map<Asignatura, Integer> estado = new HashMap<>();
        Map<Asignatura, Asignatura> padre = new HashMap<>();

        for (Asignatura v : adyacencias.keySet()) {
            estado.put(v, 0);
        }

        for (Asignatura v : adyacencias.keySet()) {
            if (estado.get(v) == 0) {
                List<Asignatura> ciclo = dfsCiclo(v, estado, padre);
                if (!ciclo.isEmpty()) {
                    return ciclo;
                }
            }
        }
        return Collections.emptyList();
    }

    private List<Asignatura> dfsCiclo(Asignatura actual, Map<Asignatura, Integer> estado, Map<Asignatura, Asignatura> padre) {
        estado.put(actual, 1); // En proceso (en la pila de recursión)

        for (Asignatura vecino : adyacencias.get(actual)) {
            if (estado.get(vecino) == 1) {
                // Ciclo detectado: reconstruir secuencia circular
                LinkedList<Asignatura> ciclo = new LinkedList<>();
                ciclo.addFirst(vecino);
                Asignatura temp = actual;
                while (temp != null && !temp.equals(vecino)) {
                    ciclo.addFirst(temp);
                    temp = padre.get(temp);
                }
                ciclo.addFirst(vecino);
                return ciclo;
            }
            if (estado.get(vecino) == 0) {
                padre.put(vecino, actual);
                List<Asignatura> ciclo = dfsCiclo(vecino, estado, padre);
                if (!ciclo.isEmpty()) return ciclo;
            }
        }

        estado.put(actual, 2); // Completado
        return Collections.emptyList();
    }

    // 12. Imprimir red completa de adyacencias
    public void imprimirRed() {
        for (Map.Entry<Asignatura, List<Asignatura>> entry : adyacencias.entrySet()) {
            System.out.print("• " + entry.getKey().getId() + " (" + entry.getKey().getNombre() + ") -> ");
            if (entry.getValue().isEmpty()) {
                System.out.println("[Sin materias dependientes]");
            } else {
                List<String> destinos = new ArrayList<>();
                for (Asignatura d : entry.getValue()) {
                    destinos.add(d.getId());
                }
                System.out.println(String.join(", ", destinos));
            }
        }
    }

    public int totalVertices() {
        return adyacencias.size();
    }

    public int totalAristas() {
        int total = 0;
        for (List<Asignatura> lista : adyacencias.values()) {
            total += lista.size();
        }
        return total;
    }
}