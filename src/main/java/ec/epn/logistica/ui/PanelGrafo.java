package ec.epn.logistica.ui;

import static ec.epn.logistica.ui.Estilo.*;

import ec.epn.logistica.algoritmos.Trazas;
import ec.epn.logistica.modelo.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;
import java.util.Random;
import javax.swing.*;

class PanelGrafo extends JPanel {
    private final Grafo g;
    private final List<Arista> resaltadas;
    private final int origen;
    private final boolean dirigido;
    private final Point2D.Double[] pos;

    private double zoom = 1.0;
    private double panX = 0.0;
    private double panY = 0.0;
    private boolean vistaInicializada = false;

    private int nodoArrastrado = -1;
    private boolean arrastrandoFondo = false;
    private Point ultimoRaton;

    private final JComboBox<String> modoLayout;
    private final JCheckBox mostrarPesos;
    private final Lienzo lienzo;

    PanelGrafo(Grafo g, List<Arista> resaltadas, int origen, boolean dirigido) {
        this(g, resaltadas, origen, dirigido, true);
    }

    private PanelGrafo(Grafo g, List<Arista> resaltadas, int origen, boolean dirigido, boolean permitirAmpliar) {
        super(new BorderLayout(0, 6));
        this.g = g;
        this.resaltadas = resaltadas;
        this.origen = origen;
        this.dirigido = dirigido;
        this.pos = new Point2D.Double[g.tamano()];
        setOpaque(false);

        modoLayout = new JComboBox<>(new String[]{"Orgánico", "Circular"});
        modoLayout.setFont(fuente(Font.PLAIN, 12));
        if (g.tamano() <= 8) modoLayout.setSelectedItem("Circular");

        mostrarPesos = new JCheckBox("Pesos", g.aristas().size() <= 20);
        mostrarPesos.setOpaque(false);
        mostrarPesos.setFont(fuente(Font.PLAIN, 12));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barra.setOpaque(false);
        barra.add(modoLayout);
        barra.add(mostrarPesos);
        barra.add(miniBoton("+", "Acercar", () -> escalar(1.2)));
        barra.add(miniBoton("−", "Alejar", () -> escalar(1.0 / 1.2)));
        barra.add(miniBoton("Ajustar", "Centrar y ajustar todo el grafo", this::ajustarVista));
        if (permitirAmpliar) {
            barra.add(miniBoton("Ampliar", "Abrir grafo en ventana grande", this::abrirAmpliado));
        }

        lienzo = new Lienzo();
        add(barra, BorderLayout.NORTH);
        add(lienzo, BorderLayout.CENTER);

        modoLayout.addActionListener(e -> {
            recalcularLayout();
            ajustarVista();
        });
        mostrarPesos.addActionListener(e -> lienzo.repaint());

        recalcularLayout();
    }

    private JButton miniBoton(String texto, String tip, Runnable accion) {
        JButton b = new JButton(texto);
        b.setFont(fuente(Font.BOLD, 11));
        b.setToolTipText(tip);
        b.setFocusPainted(false);
        b.setMargin(new Insets(2, 7, 2, 7));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> accion.run());
        return b;
    }

    private void abrirAmpliado() {
        Window padre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(padre, "Vista ampliada del grafo (" + g.tamano() + " nodos)",
                Dialog.ModalityType.MODELESS);
        PanelGrafo copia = new PanelGrafo(g, resaltadas, origen, dirigido, false);
        copia.modoLayout.setSelectedIndex(modoLayout.getSelectedIndex());
        copia.mostrarPesos.setSelected(mostrarPesos.isSelected());
        copia.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialogo.setContentPane(copia);
        dialogo.setSize(1100, 750);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
    }

    private void recalcularLayout() {
        int n = g.tamano();
        if (n == 0) return;
        if ("Circular".equals(modoLayout.getSelectedItem()) || n == 1) {
            double radio = n == 1 ? 0.0 : Math.max(150.0, (n * 78.0) / (2.0 * Math.PI));
            for (int i = 0; i < n; i++) {
                double ang = 2.0 * Math.PI * i / n - Math.PI / 2.0;
                pos[i] = new Point2D.Double(radio * Math.cos(ang), radio * Math.sin(ang));
            }
        } else {
            calcularOrganico();
        }
    }

    /** Distribución por fuerzas (Fruchterman-Reingold) agrupada suavemente por tipo de nodo. */
    private void calcularOrganico() {
        int n = g.tamano();
        Random rnd = new Random(42L);
        double baseR = Math.max(160.0, Math.sqrt(n) * 95.0);
        for (int i = 0; i < n; i++) {
            String tipo = g.nodo(i).tipo().toLowerCase();
            double factor = tipo.contains("bodega") ? 0.35 : tipo.contains("centro") ? 0.68 : 1.05;
            double ang = 2.0 * Math.PI * i / n + (rnd.nextDouble() - 0.5) * 0.35;
            double r = baseR * factor * (0.85 + 0.3 * rnd.nextDouble());
            pos[i] = new Point2D.Double(r * Math.cos(ang), r * Math.sin(ang));
        }

        double k = 125.0;
        int iteraciones = 180;
        List<Arista> aristas = g.aristas();
        for (int it = 0; it < iteraciones; it++) {
            double[] dx = new double[n];
            double[] dy = new double[n];

            // Repulsión entre pares de nodos
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double vx = pos[i].x - pos[j].x;
                    double vy = pos[i].y - pos[j].y;
                    double dist = Math.max(1.0, Math.hypot(vx, vy));
                    double f = (k * k) / dist;
                    double fx = (vx / dist) * f;
                    double fy = (vy / dist) * f;
                    dx[i] += fx;
                    dy[i] += fy;
                    dx[j] -= fx;
                    dy[j] -= fy;
                }
            }

            // Atracción a lo largo de las aristas
            for (Arista a : aristas) {
                int u = a.origen(), v = a.destino();
                if (u == v) continue;
                double vx = pos[v].x - pos[u].x;
                double vy = pos[v].y - pos[u].y;
                double dist = Math.max(1.0, Math.hypot(vx, vy));
                double f = (dist * dist) / k;
                double fx = (vx / dist) * f * 0.6;
                double fy = (vy / dist) * f * 0.6;
                dx[u] += fx;
                dy[u] += fy;
                dx[v] -= fx;
                dy[v] -= fy;
            }

            // Gravedad suave al centro para mantener cerca nodos aislados (ej. P03)
            double temp = 45.0 * (1.0 - (double) it / iteraciones);
            for (int i = 0; i < n; i++) {
                dx[i] -= pos[i].x * 0.05;
                dy[i] -= pos[i].y * 0.05;
                double d = Math.hypot(dx[i], dy[i]);
                if (d > 0) {
                    double paso = Math.min(d, temp);
                    pos[i].x += (dx[i] / d) * paso;
                    pos[i].y += (dy[i] / d) * paso;
                }
            }
        }
    }

    private void ajustarVista() {
        int n = g.tamano();
        if (n == 0) return;
        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (Point2D.Double p : pos) {
            minX = Math.min(minX, p.x);
            maxX = Math.max(maxX, p.x);
            minY = Math.min(minY, p.y);
            maxY = Math.max(maxY, p.y);
        }
        double margen = 50.0;
        double wMundo = Math.max(100.0, (maxX - minX) + 2 * margen);
        double hMundo = Math.max(100.0, (maxY - minY) + 2 * margen);
        int wPanel = Math.max(1, lienzo.getWidth());
        int hPanel = Math.max(1, lienzo.getHeight());

        zoom = Math.max(0.18, Math.min(2.2, Math.min(wPanel / wMundo, hPanel / hMundo)));
        double cx = (minX + maxX) / 2.0;
        double cy = (minY + maxY) / 2.0;
        panX = wPanel / 2.0 - cx * zoom;
        panY = hPanel / 2.0 - cy * zoom;
        lienzo.repaint();
    }

    private void escalar(double factor) {
        double cx = lienzo.getWidth() / 2.0;
        double cy = lienzo.getHeight() / 2.0;
        zoomEn(cx, cy, factor);
    }

    private void zoomEn(double sx, double sy, double factor) {
        double nuevoZoom = Math.max(0.15, Math.min(4.5, zoom * factor));
        double wx = (sx - panX) / zoom;
        double wy = (sy - panY) / zoom;
        zoom = nuevoZoom;
        panX = sx - wx * zoom;
        panY = sy - wy * zoom;
        lienzo.repaint();
    }

    private Point2D.Double aPantalla(int i) {
        return new Point2D.Double(pos[i].x * zoom + panX, pos[i].y * zoom + panY);
    }

    private double radioNodo() {
        return Math.max(12.0, 18.0 * Math.min(1.2, Math.max(0.68, zoom)));
    }

    private int nodoEn(int mx, int my) {
        double r = Math.max(14.0, radioNodo());
        for (int i = g.tamano() - 1; i >= 0; i--) {
            Point2D.Double p = aPantalla(i);
            if (Math.hypot(mx - p.x, my - p.y) <= r) return i;
        }
        return -1;
    }

    private boolean tieneOpuesta(Arista a) {
        for (Arista b : g.aristas()) {
            if (b.origen() == a.destino() && b.destino() == a.origen()) return true;
        }
        return false;
    }

    private class Lienzo extends JPanel {
        Lienzo() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(BORDE, 1));
            ToolTipManager.sharedInstance().registerComponent(this);

            addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent e) {
                    if (!vistaInicializada && getWidth() > 0 && getHeight() > 0) {
                        ajustarVista();
                        vistaInicializada = true;
                    }
                }
            });

            MouseAdapter raton = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        ajustarVista();
                        return;
                    }
                    int idx = nodoEn(e.getX(), e.getY());
                    if (idx >= 0) {
                        nodoArrastrado = idx;
                    } else {
                        arrastrandoFondo = true;
                        ultimoRaton = e.getPoint();
                    }
                }

                @Override public void mouseDragged(MouseEvent e) {
                    if (nodoArrastrado >= 0) {
                        pos[nodoArrastrado].x = (e.getX() - panX) / zoom;
                        pos[nodoArrastrado].y = (e.getY() - panY) / zoom;
                        repaint();
                    } else if (arrastrandoFondo && ultimoRaton != null) {
                        panX += e.getX() - ultimoRaton.x;
                        panY += e.getY() - ultimoRaton.y;
                        ultimoRaton = e.getPoint();
                        repaint();
                    }
                }

                @Override public void mouseReleased(MouseEvent e) {
                    nodoArrastrado = -1;
                    arrastrandoFondo = false;
                }
            };
            addMouseListener(raton);
            addMouseMotionListener(raton);
            addMouseWheelListener(e -> zoomEn(e.getX(), e.getY(), e.getWheelRotation() < 0 ? 1.15 : 1.0 / 1.15));
        }

        @Override public String getToolTipText(MouseEvent e) {
            int idx = nodoEn(e.getX(), e.getY());
            if (idx < 0) return null;
            Nodo nd = g.nodo(idx);
            return nd.id() + " - " + nd.nombre() + " (" + nd.tipo() + ")";
        }

        @Override protected void paintComponent(Graphics base) {
            super.paintComponent(base);
            if (!vistaInicializada && getWidth() > 0 && getHeight() > 0) {
                ajustarVista();
                vistaInicializada = true;
            }
            Graphics2D p = (Graphics2D) base;
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Stroke punteada = new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10, new float[]{5, 4}, 0);
            for (Arista a : g.aristas()) {
                dibujarArista(p, a, new Color(148, 163, 184), punteada, false);
            }
            for (Arista a : resaltadas) {
                dibujarArista(p, a, AZUL, new BasicStroke(3.2f), true);
            }

            double r = radioNodo();
            int diam = (int) Math.round(r * 2);
            p.setFont(fuente(Font.BOLD, r < 14 ? 10 : 11));
            FontMetrics fm = p.getFontMetrics();

            for (int i = 0; i < g.tamano(); i++) {
                int n = i;
                boolean tocado = resaltadas.stream().anyMatch(a -> a.origen() == n || a.destino() == n);
                Point2D.Double c = aPantalla(i);
                int x = (int) Math.round(c.x - r);
                int y = (int) Math.round(c.y - r);

                p.setColor(i == origen ? AZUL : tocado ? VERDE : TINTA);
                p.fillOval(x, y, diam, diam);
                p.setColor(Color.WHITE);
                p.setStroke(new BasicStroke(1.5f));
                p.drawOval(x, y, diam, diam);

                String id = g.nodo(i).id();
                p.drawString(id, (int) Math.round(c.x - fm.stringWidth(id) / 2.0),
                        (int) Math.round(c.y + fm.getAscent() / 2.0 - 2));
            }
        }

        private void dibujarArista(Graphics2D p, Arista a, Color color, Stroke trazo, boolean destacada) {
            Point2D.Double o = aPantalla(a.origen());
            Point2D.Double d = aPantalla(a.destino());
            double dx = d.x - o.x, dy = d.y - o.y;
            double dist = Math.hypot(dx, dy);
            if (dist < 1.0) return;

            p.setColor(color);
            p.setStroke(trazo);

            double anguloLlegada;
            double lx, ly;
            if (tieneOpuesta(a)) {
                double ux = dx / dist, uy = dy / dist;
                double curva = Math.min(28.0, dist * 0.16);
                double cx = (o.x + d.x) / 2.0 - uy * curva;
                double cy = (o.y + d.y) / 2.0 + ux * curva;
                p.draw(new QuadCurve2D.Double(o.x, o.y, cx, cy, d.x, d.y));
                anguloLlegada = Math.atan2(d.y - cy, d.x - cx);
                lx = 0.2025 * o.x + 0.495 * cx + 0.3025 * d.x;
                ly = 0.2025 * o.y + 0.495 * cy + 0.3025 * d.y;
            } else {
                p.draw(new Line2D.Double(o.x, o.y, d.x, d.y));
                anguloLlegada = Math.atan2(dy, dx);
                lx = (o.x + 2 * d.x) / 3.0;
                ly = (o.y + 2 * d.y) / 3.0;
            }

            if (dirigido) {
                double r = radioNodo();
                double px = d.x - (r + 2) * Math.cos(anguloLlegada);
                double py = d.y - (r + 2) * Math.sin(anguloLlegada);
                p.setStroke(new BasicStroke(destacada ? 2.2f : 1.6f));
                for (double giro : new double[]{-0.42, 0.42}) {
                    p.draw(new Line2D.Double(px, py,
                            px - 9 * Math.cos(anguloLlegada + giro),
                            py - 9 * Math.sin(anguloLlegada + giro)));
                }
            }

            if (destacada || mostrarPesos.isSelected()) {
                String txt = Trazas.num(a.costo());
                p.setFont(fuente(destacada ? Font.BOLD : Font.PLAIN, 11));
                FontMetrics fm = p.getFontMetrics();
                int tw = fm.stringWidth(txt), th = fm.getHeight();
                int bx = (int) Math.round(lx - tw / 2.0 - 2);
                int by = (int) Math.round(ly - th / 2.0);
                p.setColor(new Color(255, 255, 255, 220));
                p.fillRoundRect(bx, by, tw + 4, th, 4, 4);
                p.setColor(destacada ? AZUL : GRIS);
                p.drawString(txt, bx + 2, by + fm.getAscent());
            }
        }
    }
}