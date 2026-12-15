package ec.epn.logistica.modelo;

import java.util.*;

/** Grafo dirigido y ponderado. La lista de adyacencia es la estructura principal. */
public class Grafo {
    private final List<Nodo> nodos = new ArrayList<>();
    private final List<List<Arista>> adyacencia = new ArrayList<>();
    private final Map<String, Integer> indices = new HashMap<>();

    public void agregarNodo(Nodo n) {
        if (indices.putIfAbsent(n.id(), nodos.size()) != null)
            throw new IllegalArgumentException("Nodo repetido: " + n.id());
        nodos.add(n);
        adyacencia.add(new ArrayList<>());
    }

    public void agregarArista(String o, String d, double costo, double capacidad, boolean activa) {
        if (costo < 0 || capacidad < 0) throw new IllegalArgumentException("Valor negativo: " + o + "-" + d);
        int i = indice(o), j = indice(d);
        adyacencia.get(i).add(new Arista(i, j, costo, capacidad, activa));
    }

    public int indice(String id) {
        Integer i = indices.get(id);
        if (i == null) throw new IllegalArgumentException("Nodo inexistente: " + id);
        return i;
    }

    public int tamano() { return nodos.size(); }
    public Nodo nodo(int i) { return nodos.get(i); }

    /** Solo aristas activas: así un cierre vial afecta a todos los algoritmos. */
    public List<Arista> vecinos(int i) {
        return adyacencia.get(i).stream().filter(Arista::activa).toList();
    }

    public List<Arista> aristas() {
        List<Arista> todas = new ArrayList<>();
        for (int i = 0; i < tamano(); i++) todas.addAll(vecinos(i));
        return todas;
    }

    /** Estructura de contraste, O(V^2). Un 0 significa que no hay arista. */
    public double[][] matriz() {
        double[][] m = new double[tamano()][tamano()];
        for (Arista a : aristas()) m[a.origen()][a.destino()] = a.costo();
        return m;
    }
}
