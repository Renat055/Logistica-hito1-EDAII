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
    }

    @Test void detectaAisladoYSinCiclo() {
        assertEquals(2, Recorridos.componentes(ejemplo()).size());
        assertFalse(Recorridos.tieneCiclo(ejemplo()));
    }

    @Test void primYKruskalCoinciden() {
        for (List<Arista> t : List.of(Mst.prim(ejemplo()), Mst.kruskal(ejemplo())))
            assertEquals(3.0, t.stream().mapToDouble(Arista::costo).sum());
    }
}
