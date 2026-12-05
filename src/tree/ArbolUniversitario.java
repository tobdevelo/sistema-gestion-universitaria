package tree;

import model.ElementoAcademico;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ArbolUniversitario {
    private TreeNode<ElementoAcademico> root;

    public ArbolUniversitario(ElementoAcademico raiz) {
        this.root = new TreeNode<>(raiz);
    }

    public TreeNode<ElementoAcademico> getRoot() {
        return root;
    }

    // 1. Buscar un nodo por ID (búsqueda recursiva en profundidad)
    public TreeNode<ElementoAcademico> buscarNodo(String id) {
        if (root == null || id == null) return null;
        return buscarRecursivo(root, id.trim().toUpperCase());
    }

    private TreeNode<ElementoAcademico> buscarRecursivo(TreeNode<ElementoAcademico> actual, String id) {
        if (actual.getData().getId().equalsIgnoreCase(id)) {
            return actual;
        }
        for (TreeNode<ElementoAcademico> hijo : actual.getChildren()) {
            TreeNode<ElementoAcademico> encontrado = buscarRecursivo(hijo, id);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;
    }

    // 2. Insertar un elemento bajo un nodo padre específico
    public boolean insertar(String idPadre, ElementoAcademico nuevoElemento) {
        if (buscarNodo(nuevoElemento.getId()) != null) {
            return false; // Evita IDs duplicados en la jerarquía
        }
        TreeNode<ElementoAcademico> nodoPadre = buscarNodo(idPadre);
        if (nodoPadre == null) {
            return false;
        }
        nodoPadre.addChild(new TreeNode<>(nuevoElemento));
        return true;
    }

    // 3. Modificar información de un nodo sin alterar sus relaciones
    public boolean modificarNombre(String id, String nuevoNombre) {
        TreeNode<ElementoAcademico> nodo = buscarNodo(id);
        if (nodo == null) return false;
        nodo.getData().setNombre(nuevoNombre);
        return true;
    }

    // 4. Eliminar un nodo (Política: impide eliminar si tiene descendientes o si es la raíz)
    public String eliminar(String id) {
        TreeNode<ElementoAcademico> nodo = buscarNodo(id);
        if (nodo == null) {
            return "ERROR: No existe ningún elemento con ID " + id;
        }
        if (nodo == root) {
            return "ERROR: No se puede eliminar la raíz institucional.";
        }
        if (!nodo.isLeaf()) {
            return "BLOQUEADO: No se puede eliminar '" + nodo.getData().getNombre()
                    + "' porque tiene " + nodo.getChildren().size() + " elemento(s) dependiente(s).";
        }
        TreeNode<ElementoAcademico> padre = nodo.getParent();
        padre.removeChild(nodo);
        return "OK: Elemento '" + nodo.getData().getNombre() + "' eliminado correctamente.";
    }

    // 5. Consultar hijos directos
    public List<ElementoAcademico> obtenerHijos(String id) {
        TreeNode<ElementoAcademico> nodo = buscarNodo(id);
        List<ElementoAcademico> hijos = new ArrayList<>();
        if (nodo != null) {
            for (TreeNode<ElementoAcademico> hijo : nodo.getChildren()) {
                hijos.add(hijo.getData());
            }
        }
        return hijos;
    }

    // 6. Consultar padre directo
    public ElementoAcademico obtenerPadre(String id) {
        TreeNode<ElementoAcademico> nodo = buscarNodo(id);
        if (nodo != null && nodo.getParent() != null) {
            return nodo.getParent().getData();
        }
        return null;
    }

    // 7. Consultar nivel de un nodo (Raíz = nivel 0)
    public int calcularNivel(String id) {
        TreeNode<ElementoAcademico> nodo = buscarNodo(id);
        if (nodo == null) return -1;
        int nivel = 0;
        TreeNode<ElementoAcademico> actual = nodo;
        while (actual.getParent() != null) {
            nivel++;
            actual = actual.getParent();
        }
        return nivel;
    }

    // 8. Calcular altura del árbol completo (en aristas; árbol de 1 nodo = 0)
    public int calcularAltura() {
        return calcularAlturaSubarbol(root);
    }

    public int calcularAlturaSubarbol(TreeNode<ElementoAcademico> nodo) {
        if (nodo == null) return -1;
        if (nodo.isLeaf()) return 0;
        int maxAltura = 0;
        for (TreeNode<ElementoAcademico> hijo : nodo.getChildren()) {
            maxAltura = Math.max(maxAltura, calcularAlturaSubarbol(hijo));
        }
        return 1 + maxAltura;
    }

    // 9. Recorrido 1: Preorden (Profundidad: Raíz -> Hijos de izquierda a derecha)
    public List<ElementoAcademico> recorridoPreorden() {
        List<ElementoAcademico> resultado = new ArrayList<>();
        preordenRecursivo(root, resultado);
        return resultado;
    }

    private void preordenRecursivo(TreeNode<ElementoAcademico> actual, List<ElementoAcademico> resultado) {
        if (actual == null) return;
        resultado.add(actual.getData());
        for (TreeNode<ElementoAcademico> hijo : actual.getChildren()) {
            preordenRecursivo(hijo, resultado);
        }
    }

    // 10. Recorrido 2: Por Niveles (Amplitud usando Queue)
    public List<String> recorridoPorNiveles() {
        List<String> resultado = new ArrayList<>();
        if (root == null) return resultado;

        Queue<TreeNode<ElementoAcademico>> cola = new LinkedList<>();
        cola.offer(root);
        int nivelActual = 0;

        while (!cola.isEmpty()) {
            int nodosEnNivel = cola.size();
            for (int i = 0; i < nodosEnNivel; i++) {
                TreeNode<ElementoAcademico> actual = cola.poll();
                resultado.add("Nivel " + nivelActual + " -> " + actual.getData());
                for (TreeNode<ElementoAcademico> hijo : actual.getChildren()) {
                    cola.offer(hijo);
                }
            }
            nivelActual++;
        }
        return resultado;
    }

    // 11. Representación visual jerárquica en consola
    public void imprimirJerarquia() {
        imprimirRecursivo(root, "", true);
    }

    private void imprimirRecursivo(TreeNode<ElementoAcademico> nodo, String prefijo, boolean esUltimo) {
        if (nodo == null) return;
        System.out.println(prefijo + (esUltimo ? "└── " : "├── ") + nodo.getData());
        List<TreeNode<ElementoAcademico>> hijos = nodo.getChildren();
        for (int i = 0; i < hijos.size(); i++) {
            boolean ultimoHijo = (i == hijos.size() - 1);
            imprimirRecursivo(hijos.get(i), prefijo + (esUltimo ? "    " : "│   "), ultimoHijo);
        }
    }
}