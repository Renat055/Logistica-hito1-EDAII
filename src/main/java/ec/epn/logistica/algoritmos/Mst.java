package ec.epn.logistica.algoritmos;

import ec.epn.logistica.modelo.*;
import java.util.*;

/** Red troncal: solo bodegas y centros, tratada como no dirigida.
 *  Si es disconexa, devuelve un bosque. */
public final class Mst {
    private static boolean troncal(Grafo g, int i) {
        return !g.nodo(i).tipo().equalsIgnoreCase("punto_entrega");
    }

    /** Cantidad de vértices que pertenecen a la red troncal, incluidos los aislados. */
    public static int cantidadVerticesTroncales(Grafo g) {
        int cantidad = 0;
        for (int i = 0; i < g.tamano(); i++) if (troncal(g, i)) cantidad++;
        return cantidad;
    }

    /** Cantidad de componentes de la red troncal, incluidos los vértices aislados. */
    public static int cantidadComponentesTroncales(Grafo g) {
        int n = g.tamano();
        int[] padre = new int[n];
        for (int i = 0; i < n; i++) padre[i] = i;
        for (Arista a : candidatas(g)) {
            int x = raiz(padre, a.origen()), y = raiz(padre, a.destino());
            if (x != y) padre[x] = y;
        }
        Set<Integer> componentes = new HashSet<>();
        for (int i = 0; i < n; i++) if (troncal(g, i)) componentes.add(raiz(padre, i));
        return componentes.size();
    }

    public static List<Arista> candidatas(Grafo g) {
        return g.aristas().stream()
                .filter(a -> troncal(g, a.origen()) && troncal(g, a.destino())).toList();
    }

    /** O(E log E) con Union-Find. */
    public static List<Arista> kruskal(Grafo g) {
        int[] padre = new int[g.tamano()];
        for (int i = 0; i < padre.length; i++) padre[i] = i;
        List<Arista> orden = new ArrayList<>(candidatas(g)), arbol = new ArrayList<>();
        orden.sort(Comparator.comparingDouble(Arista::costo));
        for (Arista a : orden) {
            int x = raiz(padre, a.origen()), y = raiz(padre, a.destino());
            if (x != y) { padre[x] = y; arbol.add(a); }
        }
        return arbol;
    }

    private static int raiz(int[] p, int i) {
        return p[i] == i ? i : (p[i] = raiz(p, p[i]));
    }

    /** O(E log E) con cola de prioridad. */
    public static List<Arista> prim(Grafo g) {
        List<List<Arista>> incidentes = new ArrayList<>();
        for (int i = 0; i < g.tamano(); i++) incidentes.add(new ArrayList<>());
        for (Arista a : candidatas(g)) {
            incidentes.get(a.origen()).add(a);
            incidentes.get(a.destino()).add(a);
        }
        boolean[] dentro = new boolean[g.tamano()];
        List<Arista> arbol = new ArrayList<>();
        PriorityQueue<Arista> cola = new PriorityQueue<>(Comparator.comparingDouble(Arista::costo));
        for (int s = 0; s < g.tamano(); s++) {
            if (dentro[s] || !troncal(g, s)) continue;
            dentro[s] = true;
            cola.addAll(incidentes.get(s));
            while (!cola.isEmpty()) {
                Arista a = cola.poll();
                int v = dentro[a.origen()] ? a.destino() : a.origen();
                if (dentro[v]) continue;
                dentro[v] = true;
                arbol.add(a);
                cola.addAll(incidentes.get(v));
            }
        }
        return arbol;
    }
}
