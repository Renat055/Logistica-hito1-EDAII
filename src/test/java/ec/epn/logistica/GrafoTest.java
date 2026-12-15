package ec.epn.logistica;

import static org.junit.jupiter.api.Assertions.*;

import ec.epn.logistica.algoritmos.*;
import ec.epn.logistica.modelo.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class GrafoTest {
    private Grafo ejemplo() {
        Grafo g = new Grafo();
        for (String id : List.of("A", "B", "C", "X")) g.agregarNodo(new Nodo(id, id, "centro"));
        g.agregarArista("A", "B", 4, 10, true);
        g.agregarArista("A", "C", 2, 10, true);
        g.agregarArista("C", "B", 1, 10, true);
        return g;
    }

    @Test void bfsUsaMenosParadas() {
        assertEquals(List.of(0, 1), Recorridos.ruta(ejemplo(), 0, 1));
        assertTrue(Recorridos.ruta(ejemplo(), 0, 3).isEmpty());
        assertEquals(List.of(0), Recorridos.ruta(ejemplo(), 0, 0));
    }

    @Test void detectaAisladoYSinCiclo() {
        assertEquals(2, Recorridos.componentes(ejemplo()).size());
        assertFalse(Recorridos.tieneCiclo(ejemplo()));
    }

    @Test void primYKruskalCoinciden() {
        for (List<Arista> t : List.of(Mst.prim(ejemplo()), Mst.kruskal(ejemplo())))
            assertEquals(3.0, t.stream().mapToDouble(Arista::costo).sum());
    }

    @Test void matrizDistingueCostoCeroDeAusenciaDeArista() {
        Grafo g = new Grafo();
        g.agregarNodo(new Nodo("A", "A", "bodega"));
        g.agregarNodo(new Nodo("B", "B", "centro"));
        g.agregarNodo(new Nodo("C", "C", "centro"));
        g.agregarArista("A", "B", 0.0, 5, true);

        double[][] m = g.matriz();
        assertEquals(0.0, m[0][1]);
        assertTrue(Double.isInfinite(m[0][2]));
        assertEquals(0.0, m[0][0]);
    }

    @Test void matrizIgnoraAristasInactivasYConservaMenorParalela() {
        Grafo g = new Grafo();
        g.agregarNodo(new Nodo("A", "A", "bodega"));
        g.agregarNodo(new Nodo("B", "B", "centro"));
        g.agregarArista("A", "B", 8, 5, true);
        g.agregarArista("A", "B", 3, 5, true);
        g.agregarArista("B", "A", 1, 5, false);
        assertEquals(3.0, g.matriz()[0][1]);
        assertTrue(Double.isInfinite(g.matriz()[1][0]));
    }

    @Test void mstCuentaNodosAisladosYDevuelveBosque() {
        Grafo g = new Grafo();
        for (String id : List.of("A", "B", "C", "D"))
            g.agregarNodo(new Nodo(id, id, "centro"));
        g.agregarArista("A", "B", 2, 10, true);
        g.agregarArista("C", "D", 1, 10, true);

        assertEquals(4, Mst.cantidadVerticesTroncales(g));
        assertEquals(2, Mst.cantidadComponentesTroncales(g));
        assertEquals(2, Mst.kruskal(g).size());
        assertEquals(2, Mst.prim(g).size());
    }

    @Test void mstExcluyePuntosDeEntregaDelConteoTroncal() {
        Grafo g = new Grafo();
        g.agregarNodo(new Nodo("A", "A", "bodega"));
        g.agregarNodo(new Nodo("B", "B", "centro"));
        g.agregarNodo(new Nodo("P", "P", "punto_entrega"));
        g.agregarArista("A", "B", 2, 10, true);
        g.agregarArista("A", "P", 1, 10, true);
        assertEquals(2, Mst.cantidadVerticesTroncales(g));
        assertEquals(1, Mst.kruskal(g).size());
    }

    @Test void recorridosIgnoranAristasInactivas() {
        Grafo g = new Grafo();
        g.agregarNodo(new Nodo("A", "A", "bodega"));
        g.agregarNodo(new Nodo("B", "B", "centro"));
        g.agregarArista("A", "B", 1, 10, false);
        assertEquals(List.of(0), Recorridos.bfs(g, 0).orden());
        assertTrue(Recorridos.ruta(g, 0, 1).isEmpty());
    }

    @Test void rechazaCostoNegativo() {
        Grafo g = new Grafo();
        g.agregarNodo(new Nodo("A", "A", "bodega"));
        g.agregarNodo(new Nodo("B", "B", "centro"));
        assertThrows(IllegalArgumentException.class,
                () -> g.agregarArista("A", "B", -1, 10, true));
    }

    @Test void nodoInexistenteSeRechazaAlAgregarArista() {
        Grafo g = new Grafo();
        g.agregarNodo(new Nodo("A", "A", "bodega"));
        assertThrows(IllegalArgumentException.class,
                () -> g.agregarArista("A", "Z", 1, 10, true));
    }

    @Test void grafoVacioTieneMatrizVaciaYNoTieneCiclos() {
        Grafo g = new Grafo();
        assertEquals(0, g.matriz().length);
        assertFalse(Recorridos.tieneCiclo(g));
        assertEquals(0, Mst.cantidadVerticesTroncales(g));
        assertEquals(0, Mst.cantidadComponentesTroncales(g));
    }
}