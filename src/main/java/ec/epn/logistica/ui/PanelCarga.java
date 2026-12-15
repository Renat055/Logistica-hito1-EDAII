package ec.epn.logistica.ui;

import static ec.epn.logistica.ui.Estilo.*;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.*;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.*;

class PanelCarga extends JPanel {
    private final File[] archivos = new File[2];
    private final JButton subir;

    PanelCarga(BiConsumer<Path, Path> alSubir) {
        super(new BorderLayout(0, 20));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(40, 40, 30, 40));
        subir = boton("SUBIR", VERDE, () -> alSubir.accept(archivos[0].toPath(), archivos[1].toPath()));
        subir.setEnabled(false);
        JPanel zonas = new JPanel(new GridLayout(1, 2, 25, 0));
        zonas.setOpaque(false);
        zonas.add(zona(0, "nodos"));
        zonas.add(zona(1, "aristas"));
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.add(subir);
        add(texto("Ingresar rutas: carga de archivos", Font.BOLD, 26, TINTA), BorderLayout.NORTH);
        add(zonas);
        add(pie, BorderLayout.SOUTH);
    }

    private JComponent zona(int i, String tipo) {
        JLabel l = texto("", Font.PLAIN, 15, GRIS);
        l.setText("<html><center><font size=6 color='#2563EB'>⬆</font><br><b>Arrastra el archivo de " + tipo
                + "</b><br>.CSV o .JSON<br><br>o haz clic para explorar</center></html>");
        l.setOpaque(true);
        l.setBackground(new Color(239, 246, 255));
        l.setBorder(BorderFactory.createDashedBorder(AZUL, 2, 6, 4, true));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                JFileChooser f = new JFileChooser("data");
                if (f.showOpenDialog(PanelCarga.this) == JFileChooser.APPROVE_OPTION)
                    elegir(i, f.getSelectedFile(), l);
            }
        });
        l.setTransferHandler(new TransferHandler() {
            @Override public boolean canImport(TransferSupport s) {
                return s.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }
            @Override public boolean importData(TransferSupport s) {
                try {
                    List<?> lista = (List<?>) s.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    elegir(i, (File) lista.get(0), l);
                    return true;
                } catch (Exception ex) {
                    return false;
                }
            }
        });
        return l;
    }

    private void elegir(int i, File f, JLabel l) {
        String n = f.getName().toLowerCase();
        if (!n.endsWith(".csv") && !n.endsWith(".json")) {
            JOptionPane.showMessageDialog(this, "Solo se aceptan archivos .csv o .json");
            return;
        }
        archivos[i] = f;
        l.setText(String.format("<html><center><font size=6 color='#059669'>✔</font><br><b>%s</b><br>"
                + "Peso: %.1f KB • Formato: %s</center></html>", f.getName(), f.length() / 1024.0,
                n.endsWith(".csv") ? "CSV" : "JSON"));
        subir.setEnabled(archivos[0] != null && archivos[1] != null);
    }
}
