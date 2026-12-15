package ec.epn.logistica.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

final class Estilo {
    static final Color OSCURO = new Color(30, 41, 59), TINTA = new Color(15, 23, 42),
            GRIS = new Color(51, 65, 85), SUAVE = new Color(248, 250, 252),
            BORDE = new Color(203, 213, 225), AZUL = new Color(37, 99, 235),
            VERDE = new Color(5, 150, 105);

    static Font fuente(int estilo, int tam) { return new Font("Segoe UI", estilo, tam); }

    static JButton boton(String texto, Color fondo, Runnable accion) {
        JButton b = new JButton(texto);
        b.setUI(new BasicButtonUI());
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        b.setFont(fuente(Font.BOLD, 14));
        b.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (accion != null) b.addActionListener(e -> accion.run());
        else b.setEnabled(false);
        return b;
    }

    static JLabel texto(String t, int estilo, int tam, Color color) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(fuente(estilo, tam));
        l.setForeground(color);
        return l;
    }

    static JPanel tarjeta(String titulo, JComponent contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(SUAVE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        JLabel l = texto(titulo, Font.BOLD, 17, TINTA);
        l.setHorizontalAlignment(SwingConstants.LEFT);
        p.add(l, BorderLayout.NORTH);
        p.add(contenido);
        return p;
    }
}
