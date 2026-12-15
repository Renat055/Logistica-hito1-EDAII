package ec.epn.logistica.ui;

import static ec.epn.logistica.ui.Estilo.*;

import ec.epn.logistica.algoritmos.*;
import ec.epn.logistica.io.Cargador;
import ec.epn.logistica.modelo.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

public class Ventana extends JFrame {
    private Grafo grafo;
    private String archivo = "";
    private final JPanel centro = new JPanel(new BorderLayout());
    private final JPanel submenu = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JComboBox<String> origen = new JComboBox<>(), destino = new JComboBox<>();
    private final Map<String, JButton> botones = new LinkedHashMap<>();

    public Ventana() {
        super("GraphRoute - Gestor de rutas");
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10));
        menu.setOpaque(false);
        menu.add(texto("GraphRoute", Font.BOLD, 20, Color.WHITE));
        menu.add(opcion("1.1 Ingresar rutas", () -> {
            marcar("1.1 Ingresar rutas");
            ver(new PanelCarga(this::cargar));
        }));
        menu.add(opcion("1.2 Recorridos rutas", () -> {
            marcar("1.2 Recorridos rutas");
            submenu.setVisible(true);
            ver(aviso("Área de trabajo vacía", "Selecciona un método en el menú lateral"));
        }));
        submenu.setOpaque(false);
        submenu.setVisible(false);
        submenu.setBorder(BorderFactory.createEmptyBorder(8, 20, 0, 0));
        for (String m : List.of("BFS", "DFS", "Prim", "Kruskal")) {
            JButton b = boton("• " + m, TINTA, () -> ejecutar(m));
            botones.put(m, b);
            submenu.add(b);
        }
        for (String m : List.of("Dijkstra", "Flujo máximo", "Mochila")) submenu.add(boton("• " + m, TINTA, null));

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(menu, BorderLayout.NORTH);
        arriba.add(submenu);
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(OSCURO);
        lateral.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        lateral.setPreferredSize(new Dimension(250, 0));
        lateral.add(arriba, BorderLayout.NORTH);
        add(lateral, BorderLayout.WEST);
        add(centro);
        ver(aviso("Bienvenido al Gestor de Rutas", "Seleccione una opción en el menú lateral para comenzar."));
        setSize(1300, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JButton opcion(String nombre, Runnable accion) {
        JButton b = boton(nombre, GRIS, accion);
        botones.put(nombre, b);
        return b;
    }

    private void marcar(String activo) {
        botones.forEach((n, b) -> b.setBackground(n.equals(activo) ? AZUL : n.startsWith("1.") ? GRIS : TINTA));
    }

    private void ver(JComponent c) {
        centro.removeAll();
        centro.add(c);
        centro.revalidate();
        centro.repaint();
    }

    private JComponent aviso(String titulo, String detalle) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        JPanel q = new JPanel(new GridLayout(0, 1, 0, 8));
        q.setOpaque(false);
        q.add(texto(titulo, Font.BOLD, 26, TINTA));
        q.add(texto(detalle, Font.PLAIN, 16, GRIS));
        p.add(q);
        return p;
    }

    private void cargar(Path nodos, Path aristas) {
        try {
            Grafo nuevo = Cargador.cargar(nodos, aristas);
            grafo = nuevo;
            archivo = aristas.getFileName().toString();
            origen.removeAllItems();
            destino.removeAllItems();
            for (int i = 0; i < grafo.tamano(); i++) {
                origen.addItem(grafo.nodo(i).id());
                destino.addItem(grafo.nodo(i).id());
            }
            JOptionPane.showMessageDialog(this, "Grafo cargado: " + grafo.tamano() + " nodos");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar: " + ex.getMessage());
        }
    }

    private String ids(List<Integer> lista) {
        return lista.stream().map(i -> grafo.nodo(i).id()).collect(Collectors.joining(" → "));
    }

    private JPanel dos(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(b);
        return p;
    }

    private JScrollPane tablaDe(String[] columnas, List<String[]> filas) {
        JTable t = new JTable(filas.toArray(new String[0][]), columnas);
        t.setRowHeight(28);
        t.setEnabled(false);
        t.setFont(fuente(Font.PLAIN, 13));
        t.getTableHeader().setBackground(OSCURO);
        t.getTableHeader().setForeground(Color.WHITE);
        return new JScrollPane(t);
    }

    private List<String[]> filasMst(String metodo, List<Arista> arbol) {
        List<String[]> filas = new ArrayList<>();
        double suma = arbol.stream().mapToDouble(Arista::costo).sum();
        if (metodo.equals("Prim")) {
            filas = Trazas.prim(grafo, arbol);
            filas.add(new String[]{"Σ", "", "Σ = " + Trazas.num(suma)});
        } else {
            for (Arista a : arbol)
                filas.add(new String[]{String.valueOf(filas.size() + 1), Trazas.num(a.costo()),
                        grafo.nodo(a.origen()).id() + "-" + grafo.nodo(a.destino()).id()});
            filas.add(new String[]{"", "Σ = " + Trazas.num(suma), ""});
        }
        return filas;
    }

    private JComponent sentencias(String metodo, List<Arista> arbol) {
        boolean prim = metodo.equals("Prim");
        Set<String> vertices = new LinkedHashSet<>();
        for (Arista a : arbol) {
            vertices.add(grafo.nodo(a.origen()).id());
            vertices.add(grafo.nodo(a.destino()).id());
        }
        int n = vertices.size(), m = arbol.size();
        String s = prim ? "P" : "K";
        String pasos = prim
                ? "1. Elegir un nodo inicial cualquiera como raíz.<br>2. Evaluar las aristas que cruzan hacia nodos libres.<br>"
                  + "3. Extraer la más barata con un min-heap.<br>4. Repetir hasta incluir los |V| vértices."
                : "1. Ordenar todas las aristas por peso ascendente.<br>2. Tomar la más barata que no genere ciclo.<br>"
                  + "3. Aceptarla solo si une componentes distintos (Union-Find).<br>4. Detenerse cuando |E| = |V| − 1.";
        String html = "<html><b>Procedimiento de " + metodo + "</b><br>" + pasos + "<br><br>"
                + "G<sub>" + s + "</sub> = { |V| ; |E| } = { " + n + " ; " + m + " }"
                + "<br><i>(vértices ; aristas pintadas)</i><br><br>"
                + "G<sub>" + s + "</sub> = |V| − 1 aristas → " + n + " − 1 = " + (n - 1) + " → "
                + (m == n - 1 ? "<font color='#059669'>se cumple</font>"
                              : "<font color='#dc2626'>no se cumple (red troncal desconexa: bosque)</font>")
                + "</html>";
        JLabel l = new JLabel(html);
        l.setFont(fuente(Font.PLAIN, 14));
        l.setVerticalAlignment(SwingConstants.TOP);
        return new JScrollPane(l);
    }

    private void ejecutar(String metodo) {
        if (grafo == null || grafo.tamano() == 0) {
            JOptionPane.showMessageDialog(this, "Primero carga los archivos en 1.1");
            return;
        }
        marcar(metodo);
        int s = origen.getSelectedIndex();
        List<Arista> marcadas;
        String res;
        JComponent inferior;
        if (metodo.equals("BFS")) {
            var r = Recorridos.bfs(grafo, s);
            var t = Trazas.bfs(grafo, s);
            List<Integer> ruta = Recorridos.ruta(grafo, s, destino.getSelectedIndex());
            marcadas = r.arbol();
            res = "Recorrido: " + ids(r.orden()) + "\nRuta con menos paradas: "
                    + (ruta.isEmpty() ? "no existe" : ids(ruta));
            inferior = dos(
                    tarjeta("BFS", tablaDe(new String[]{"Paso", "FO (sale)", "Acción", "FI (cola)"}, t.pasos())),
                    tarjeta("Tabla de regresión: reconstrucción de ruta mínima", tablaDe(new String[]{"Destino",
                            "(1) Regreso por padres", "(2) Ruta invertida", "(3) Origen–Destino", "Distancia"},
                            t.resumen())));
        } else if (metodo.equals("DFS")) {
            var r = Recorridos.dfs(grafo, s);
            var t = Trazas.dfs(grafo, s);
            marcadas = r.arbol();
            res = "Recorrido: " + ids(r.orden())
                    + "\nAlcanza todo desde el origen: " + (r.orden().size() == grafo.tamano() ? "sí" : "no")
                    + "\nComponentes: " + Recorridos.componentes(grafo).stream()
                            .map(c -> "[" + ids(c).replace(" →", ",") + "]").collect(Collectors.joining(" "))
                    + "\nTiene ciclos: " + (Recorridos.tieneCiclo(grafo) ? "sí" : "no");
            inferior = dos(
                    tarjeta("DFS completo", tablaDe(
                            new String[]{"t", "Descubrimiento", "Finalización", "Padre", "Pila", "Vecinos"}, t.pasos())),
                    tarjeta("DFS d/f", tablaDe(
                            new String[]{"Vértice", "Padre", "d", "f", "d/f", "f − d"}, t.resumen())));
        } else {
            boolean prim = metodo.equals("Prim");
            marcadas = prim ? Mst.prim(grafo) : Mst.kruskal(grafo);
            res = "Costo total de la red troncal: " + marcadas.stream().mapToDouble(Arista::costo).sum()
                    + "\nTramos: " + marcadas.size();
            inferior = dos(
                    tarjeta(metodo, tablaDe(prim ? new String[]{"P", "V (aristas candidatas)", "A (elegida)"}
                            : new String[]{"Paso", "Arista (peso)", "Vértices"}, filasMst(metodo, marcadas))),
                    tarjeta("Procedimiento y sentencias", sentencias(metodo, marcadas)));
        }
        mostrar(metodo, marcadas, res, inferior);
    }

    private void mostrar(String metodo, List<Arista> marcadas, String res, JComponent inferior) {
        boolean recorrido = metodo.endsWith("FS");
        int n = grafo.tamano(), x = recorrido ? 1 : 0;
        double[][] m = grafo.matriz();
        String[] titulos = new String[n + 1 + x];
        Object[][] datos = new Object[n + x][n + 1 + x];
        int[] columnas = new int[n];
        int total = 0;
        titulos[0] = "";
        JPanel lista = new JPanel(new GridLayout(0, 1, 0, 8));
        lista.setOpaque(false);
        for (int i = 0; i < n; i++) {
            String id = grafo.nodo(i).id();
            titulos[i + 1] = id;
            datos[i][0] = id;
            int fila = 0;
            for (int j = 0; j < n; j++) {
                int uno = m[i][j] != 0 ? 1 : 0;
                datos[i][j + 1] = recorrido ? String.valueOf(uno) : Trazas.num(m[i][j]);
                fila += uno;
                columnas[j] += uno;
            }
            if (recorrido) datos[i][n + 1] = fila;
            total += fila;
            StringBuilder sb = new StringBuilder(id);
            for (Arista a : grafo.vecinos(i))
                sb.append(" → ").append(grafo.nodo(a.destino()).id()).append(recorrido ? "" : "(" + Trazas.num(a.costo()) + ")");
            JLabel l = new JLabel(sb.append(" → Null").toString());
            l.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE, 1, true),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            lista.add(l);
        }
        if (recorrido) {
            titulos[n + 1] = "Σ";
            datos[n][0] = "Σ";
            for (int j = 0; j < n; j++) datos[n][j + 1] = columnas[j];
            datos[n][n + 1] = total;
        }
        JTable tabla = new JTable(datos, titulos);
        tabla.setRowHeight(34);
        tabla.setEnabled(false);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int col = 0; col < tabla.getColumnCount(); col++) {
            tabla.getColumnModel().getColumn(col).setPreferredWidth(col == 0 ? 56 : 46);
        }
        tabla.getTableHeader().setBackground(OSCURO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean foco, int f, int c) {
                super.getTableCellRendererComponent(t, v, false, false, f, c);
                boolean marcada = marcadas.stream().anyMatch(a -> a.origen() == f && a.destino() == c - 1);
                setHorizontalAlignment(CENTER);
                setForeground(marcada ? AZUL : TINTA);
                setFont(fuente(marcada || c == 0 ? Font.BOLD : Font.PLAIN, 13));
                return this;
            }
        });
        JPanel arribaLista = new JPanel(new BorderLayout());
        arribaLista.setOpaque(false);
        arribaLista.add(lista, BorderLayout.NORTH);

        JPanel derecha = new JPanel(new GridLayout(1, 2, 10, 0));
        derecha.setOpaque(false);
        derecha.add(tarjeta("Matriz de adyacencia", new JScrollPane(tabla)));
        derecha.add(tarjeta("Lista de adyacencia", new JScrollPane(arribaLista)));

        JSplitPane tarjetas = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                tarjeta("Grafo dibujado",
                        new PanelGrafo(grafo, marcadas, recorrido ? origen.getSelectedIndex() : -1, recorrido)),
                derecha);
        tarjetas.setResizeWeight(0.58);
        tarjetas.setDividerSize(6);
        tarjetas.setBorder(null);
        tarjetas.setOpaque(false);

        JPanel filtros = new JPanel();
        filtros.setOpaque(false);
        filtros.add(new JLabel("Origen"));
        filtros.add(origen);
        filtros.add(new JLabel("Destino (BFS)"));
        filtros.add(destino);
        filtros.add(boton("Ejecutar", VERDE, () -> ejecutar(metodo)));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(texto("Método activo: " + metodo + " • Archivo: " + archivo, Font.BOLD, 16, AZUL),
                BorderLayout.WEST);
        cabecera.add(filtros, BorderLayout.EAST);

        JTextArea salida = new JTextArea(res, 3, 20);
        salida.setEditable(false);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);
        salida.setFont(fuente(Font.PLAIN, 14));
        JSplitPane div = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tarjetas, inferior);
        div.setResizeWeight(0.45);
        div.setBorder(null);
        div.setOpaque(false);
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        p.add(cabecera, BorderLayout.NORTH);
        p.add(div);
        p.add(new JScrollPane(salida), BorderLayout.SOUTH);
        ver(p);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Ventana().setVisible(true));
    }
}
