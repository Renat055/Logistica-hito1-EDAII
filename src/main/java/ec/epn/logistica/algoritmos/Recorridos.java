package ec.epn.logistica.algoritmos;

import ec.epn.logistica.modelo.*;
import java.util.*;

public final class Recorridos {
    public record Resultado(List<Integer> orden, List<Arista> arbol) { }

    /** O(V + E) */
    public static Resultado bfs(Grafo g, int inicio) {
        Resultado r = new Resultado(new ArrayList<>(), new ArrayList<>());
        boolean[] visto = new boolean[g.tamano()];
        Deque<Integer> cola = new ArrayDeque<>(List.of(inicio));
        visto[inicio] = true;
        while (!cola.isEmpty()) {
            int u = cola.poll();
            r.orden().add(u);
            for (Arista a : g.vecinos(u))
                if (!visto[a.destino()]) {
                    visto[a.destino()] = true;
                    r.arbol().add(a);
                    cola.add(a.destino());
                }
        }
        return r;
    }

    /** Ruta con menos paradas. Lista vacía si no hay camino. */
    public static List<Integer> ruta(Grafo g, int origen, int destino) {
        Map<Integer, Integer> padre = new HashMap<>();
        for (Arista a : bfs(g, origen).arbol()) padre.put(a.destino(), a.origen());
        LinkedList<Integer> camino = new LinkedList<>();
        if (origen != destino && !padre.containsKey(destino)) return camino;
        for (Integer v = destino; v != null; v = padre.get(v)) camino.addFirst(v);
        return camino;
    }

    /** O(V + E) */
    public static Resultado dfs(Grafo g, int inicio) {
        Resultado r = new Resultado(new ArrayList<>(), new ArrayList<>());
        visitar(g, inicio, new boolean[g.tamano()], r);
        return r;
    }

    private static void visitar(Grafo g, int u, boolean[] visto, Resultado r) {
        visto[u] = true;
        r.orden().add(u);
        for (Arista a : g.vecinos(u))
            if (!visto[a.destino()]) {
                r.arbol().add(a);
                visitar(g, a.destino(), visto, r);
            }
    }

    /** Componentes ignorando la dirección. Un grupo de tamaño 1 es un nodo aislado. */
    public static List<List<Integer>> componentes(Grafo g) {
        List<List<Integer>> vecinos = new ArrayList<>();
        for (int i = 0; i < g.tamano(); i++) vecinos.add(new ArrayList<>());
        for (Arista a : g.aristas()) {
            vecinos.get(a.origen()).add(a.destino());
            vecinos.get(a.destino()).add(a.origen());
        }
        List<List<Integer>> grupos = new ArrayList<>();
        boolean[] visto = new boolean[g.tamano()];
        for (int i = 0; i < g.tamano(); i++) {
            if (visto[i]) continue;
            List<Integer> grupo = new ArrayList<>(List.of(i));
            visto[i] = true;
            for (int k = 0; k < grupo.size(); k++)
                for (int v : vecinos.get(grupo.get(k)))
                    if (!visto[v]) { visto[v] = true; grupo.add(v); }
            grupos.add(grupo);
        }
        return grupos;
    }

    /** Ciclo dirigido con tres colores: 0 sin visitar, 1 en la pila, 2 terminado. */
    public static boolean tieneCiclo(Grafo g) {
        int[] color = new int[g.tamano()];
        for (int i = 0; i < g.tamano(); i++)
            if (color[i] == 0 && ciclo(g, i, color)) return true;
        return false;
    }

    private static boolean ciclo(Grafo g, int u, int[] color) {
        color[u] = 1;
        for (Arista a : g.vecinos(u)) {
            int v = a.destino();
            if (color[v] == 1 || (color[v] == 0 && ciclo(g, v, color))) return true;
        }
        color[u] = 2;
        return false;
    }
}
