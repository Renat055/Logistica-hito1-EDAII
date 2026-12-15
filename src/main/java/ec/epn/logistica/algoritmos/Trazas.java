package ec.epn.logistica.algoritmos;

import ec.epn.logistica.modelo.*;
import java.util.*;
import java.util.stream.Collectors;

/** Tablas paso a paso (formato de clase) de BFS, DFS y Prim. */
public final class Trazas {
    public record Tablas(List<String[]> pasos, List<String[]> resumen) { }

    private static String id(Grafo g, int i) { return g.nodo(i).id(); }

    public static String num(double d) { return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d); }

    private static String lista(Grafo g, Collection<Integer> c) {
        return c.isEmpty() ? "[ ]" : c.stream().map(i -> id(g, i)).collect(Collectors.joining(", ", "[", "]"));
    }

    private static String camino(Grafo g, int[] padre, int v) {
        LinkedList<String> r = new LinkedList<>();
        for (int x = v; x != -1; x = padre[x]) r.addFirst(id(g, x));
        return String.join(id(g, 0).length() == 1 ? "" : "-", r);
    }

    /** Pasos: Paso, FO (sale), Acción, FI (cola). Resumen: tabla de regresión. */
    public static Tablas bfs(Grafo g, int s) {
        int n = g.tamano();
        int[] dist = new int[n], padre = new int[n];
        Arrays.fill(dist, -1);
        Arrays.fill(padre, -1);
        List<String[]> pasos = new ArrayList<>(), reg = new ArrayList<>();
        Deque<Integer> cola = new ArrayDeque<>(List.of(s));
        dist[s] = 0;
        pasos.add(new String[]{"1", "-", "D: " + id(g, s) + "   d_" + id(g, s) + ": 0", lista(g, cola)});
        while (!cola.isEmpty()) {
            int u = cola.poll();
            List<String> nuevos = new ArrayList<>(), dists = new ArrayList<>();
            for (Arista a : g.vecinos(u)) {
                int v = a.destino();
                if (dist[v] >= 0) continue;
                dist[v] = dist[u] + 1;
                padre[v] = u;
                cola.add(v);
                nuevos.add(id(g, v));
                dists.add("d_" + camino(g, padre, v) + ": " + dist[v]);
            }
            if (nuevos.isEmpty()) {
                nuevos.add("NULL");
                dists.add("d_" + camino(g, padre, u) + ": " + dist[u]);
            }
            pasos.add(new String[]{String.valueOf(pasos.size() + 1), id(g, u),
                    "D: " + String.join("|", nuevos) + "   " + String.join("   ", dists), lista(g, cola)});
        }
        for (int v = 0; v < n; v++) {
            if (v == s || dist[v] < 0) continue;
            LinkedList<String> atras = new LinkedList<>(), ida = new LinkedList<>();
            for (int x = v; x != -1; x = padre[x]) {
                atras.add(id(g, x));
                ida.addFirst(id(g, x));
            }
            List<String> rot = new ArrayList<>(ida);
            rot.set(0, "S");
            rot.set(rot.size() - 1, "G");
            reg.add(new String[]{id(g, v), String.join("-", atras), String.join("-", ida),
                    String.join("-", rot), String.valueOf(dist[v])});
        }
        return new Tablas(pasos, reg);
    }

    /** Pasos: t, Descubrimiento, Finalización, Padre, Pila, Vecinos. Resumen: Vértice, Padre, d, f, d/f, f-d. */
    public static Tablas dfs(Grafo g, int s) {
        int n = g.tamano();
        int[] d = new int[n], f = new int[n], padre = new int[n];
        Arrays.fill(padre, -1);
        List<String[]> pasos = new ArrayList<>(), resumen = new ArrayList<>();
        visitar(g, s, d, f, padre, new int[1], new ArrayList<>(), pasos);
        for (int i = 0; i < n; i++) {
            boolean visto = d[i] > 0;
            resumen.add(new String[]{id(g, i), padre[i] < 0 ? "—" : id(g, padre[i]),
                    visto ? String.valueOf(d[i]) : "—", visto ? String.valueOf(f[i]) : "—",
                    visto ? d[i] + "/" + f[i] : "—", visto ? String.valueOf(f[i] - d[i]) : "—"});
        }
        return new Tablas(pasos, resumen);
    }

    private static void visitar(Grafo g, int u, int[] d, int[] f, int[] padre, int[] reloj,
                                List<Integer> pila, List<String[]> pasos) {
        String x = id(g, u);
        d[u] = ++reloj[0];
        pila.add(u);
        String vecinos = g.vecinos(u).stream().map(a -> id(g, a.destino())).collect(Collectors.joining(", "));
        pasos.add(new String[]{String.valueOf(d[u]), "d[" + x + "]=" + d[u], "—",
                "P[" + x + "]=" + (padre[u] < 0 ? "∅" : id(g, padre[u])), lista(g, pila),
                vecinos.isEmpty() ? "—" : vecinos});
        for (Arista a : g.vecinos(u))
            if (d[a.destino()] == 0) {
                padre[a.destino()] = u;
                visitar(g, a.destino(), d, f, padre, reloj, pila, pasos);
            }
        f[u] = ++reloj[0];
        pila.remove(pila.size() - 1);
        pasos.add(new String[]{String.valueOf(f[u]), "—", "f[" + x + "]=" + f[u], "—", lista(g, pila), "—"});
    }

    /** Filas: P, V (aristas candidatas que cruzan hacia nodos libres), A (arista elegida). */
    public static List<String[]> prim(Grafo g, List<Arista> arbol) {
        List<Arista> todas = Mst.candidatas(g);
        boolean[] dentro = new boolean[g.tamano()];
        int raiz = 0;
        while (raiz < g.tamano() && g.nodo(raiz).tipo().equalsIgnoreCase("punto_entrega")) raiz++;
        if (raiz < g.tamano()) dentro[raiz] = true;
        List<String[]> filas = new ArrayList<>();
        for (Arista e : arbol) {
            if (!dentro[e.origen()] && !dentro[e.destino()]) dentro[e.origen()] = true;
            Set<String> frontera = todas.stream().filter(a -> dentro[a.origen()] != dentro[a.destino()])
                    .sorted(Comparator.comparingDouble(Arista::costo))
                    .map(a -> etiqueta(g, a, dentro)).collect(Collectors.toCollection(LinkedHashSet::new));
            filas.add(new String[]{String.valueOf(filas.size() + 1), String.join(",  ", frontera),
                    etiqueta(g, e, dentro)});
            dentro[e.origen()] = dentro[e.destino()] = true;
        }
        return filas;
    }

    private static String etiqueta(Grafo g, Arista a, boolean[] dentro) {
        boolean directo = dentro[a.origen()];
        return id(g, directo ? a.origen() : a.destino()) + "-" + id(g, directo ? a.destino() : a.origen())
                + "=" + num(a.costo());
    }
}
