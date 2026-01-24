package Diseños;


import LogicaP.Fzonap;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.util.List;
import java.util.ArrayList;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

public class ParkingPanel extends JPanel {

//    private static final long serialVersionUID = 1L;
//
//    private static final int TAM = 42;
//    private static final int GAP = 8;
//    private static final int COLS = 20;
//
//    private final List<Plaza> plazas = new ArrayList<>();
//    private final Fzonap fcn;
//
//    // =========================
//    // DEFINICIÓN DE CALLES
//    // =========================
//    private static class Calle {
//
//        int inicio, fin;
//        String nombre;
//        int yTitulo;   // ← donde se dibuja el nombre
//
//        Calle(int inicio, int fin, String nombre) {
//            this.inicio = inicio;
//            this.fin = fin;
//            this.nombre = nombre;
//        }
//    }
//
//    private final List<Calle> calles = List.of(
//            new Calle(1, 42, "CALLE 1"),
//            new Calle(43, 90, "CALLE 2"),
//            new Calle(91, 160, "CALLE 3"),
//            new Calle(161, 320, "CALLE 4")
    
//    );
//
//    public ParkingPanel(Fzonap fcn) {
//        this.fcn = fcn;
//        setBackground(Color.WHITE);
//        cargarPlazas();
//        ajustarTamano();
//        iniciarActualizacion();
//        inicializarClicks();
//    }
//
//    // =========================
//    // CARGA INICIAL
//    // =========================
//    private void cargarPlazas() {
//
//        int yBase = 50;
//        plazas.clear();
//
//        for (Calle calle : calles) {
//
//            calle.yTitulo = yBase - 15; // ← posición del nombre
//
//            int col = 0;
//            int fila = 0;
//
//            for (int i = calle.inicio; i <= calle.fin; i++) {
//
//                Plaza p = new Plaza();
//                p.idzona = i;
//                p.estado = fcn.obtenerEstadozona(i);
//
//                p.x = 20 + col * (TAM + GAP);
//                p.y = yBase + fila * (TAM + GAP);
//
//                plazas.add(p);
//
//                col++;
//                if (col == COLS) {
//                    col = 0;
//                    fila++;
//                }
//            }
//
//            // espacio entre calles
//            yBase += (fila + 1) * (TAM + GAP) + 40;
//        }
//    }
//
//    // =========================
//    // ACTUALIZACIÓN BD
//    // =========================
//    private void iniciarActualizacion() {
//
//        Thread hilo = new Thread(() -> {
//            while (true) {
//                try {
//                    for (Plaza p : plazas) {
//                        p.estado = fcn.obtenerEstadozona(p.idzona);
//                    }
//                    SwingUtilities.invokeLater(this::repaint);
//                    Thread.sleep(3000);
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                    break;
//                }
//            }
//        });
//
//        hilo.setDaemon(true);
//        hilo.start();
//    }
//
//    // =========================
//    // AJUSTE DE TAMAÑO
//    // =========================
//    private void ajustarTamano() {
//
//        int maxY = plazas.stream()
//                .mapToInt(p -> p.y)
//                .max()
//                .orElse(0);
//
//        int ancho = COLS * (TAM + GAP) + 40;
//        int alto = maxY + TAM + 60;
//
//        setPreferredSize(new Dimension(ancho, alto));
//        revalidate();
//    }
//
//    // =========================
//    // DIBUJO
//    // =========================
//    @Override
//    protected void paintComponent(Graphics g) {
//        super.paintComponent(g);
//
//        Graphics2D g2 = (Graphics2D) g;
//        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
//                RenderingHints.VALUE_ANTIALIAS_ON);
//
//        // =========================
//        // DIBUJAR NOMBRES DE CALLES
//        // =========================
//        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
//        g2.setColor(Color.DARK_GRAY);
//
//        for (Calle calle : calles) {
//            g2.drawString(calle.nombre, 20, calle.yTitulo);
//        }
//
//        // =========================
//        // DIBUJAR PLAZAS
//        // =========================
//        for (Plaza p : plazas) {
//
//            g2.setColor(colorEstado(p.estado));
//            g2.fillRoundRect(p.x, p.y, TAM, TAM, 10, 10);
//
//            g2.setColor(Color.DARK_GRAY);
//            g2.drawRoundRect(p.x, p.y, TAM, TAM, 10, 10);
//
//            g2.setColor(Color.BLACK);
//            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
//            g2.drawString(String.valueOf(p.idzona), p.x + 8, p.y + 25);
//        }
//    }
//
//    private Color colorEstado(String estado) {
//        return switch (estado) {
//            case "Disponible" ->
//                new Color(144, 238, 144);
//            case "Ocupado" ->
//                new Color(255, 99, 71);
//            case "Reserva" ->
//                new Color(255, 255, 102);
//            case "Mantenimiento" ->
//                new Color(255, 165, 79);
//            case "Limpieza" ->
//                new Color(0, 204, 255);
//            default ->
//                Color.LIGHT_GRAY;
//        };
//    }
//
//    // INFORMACION DE LAS PLAZAS 
//    private void inicializarClicks() {
//
//        addMouseListener(new MouseAdapter() {
//
//            @Override
//            public void mouseClicked(MouseEvent e) {
//
//                int mx = e.getX();
//                int my = e.getY();
//
//                for (Plaza p : plazas) {
//
//                    Rectangle area = new Rectangle(p.x, p.y, TAM, TAM);
//
//                    if (area.contains(mx, my)) {
//                        mostrarDatosPlaza(p.idzona);
//                        break;
//                    }
//                }
//            }
//        });
//    }
//
//    public Icon icono(String path, int width, int heigth) {
//        Icon img = new ImageIcon(new ImageIcon(getClass().getResource(path)).getImage().getScaledInstance(width, heigth, java.awt.Image.SCALE_SMOOTH));
//        return img;
//    }
//
//    private void mostrarDatosPlaza(int numero) {
//
//        Lingresop placa = new Lingresop();
//        String[] dato = placa.obtenerDatosIngreso(numero);
//
//        if (dato == null || dato[0] == null) {
//            JOptionPane.showMessageDialog(
//                    this,
//                    "No se encontraron datos para esta plaza",
//                    "SIN DATOS",
//                    JOptionPane.WARNING_MESSAGE
//            );
//            return;
//        }
//
//        String tipoVehiculo = dato[1];
//        String mensaje = """
//<html>
//<div style='text-align:center; font-family:Segoe UI; font-size:12px'>
//<b>PLACA:</b> %s<br>
//<b>VEHÍCULO:</b> %s<br>
//<b>SERVICIO:</b> %s
//</div>
//</html>
//""".formatted(dato[0], dato[1], dato[2]);
//
//        switch (tipoVehiculo) {
//            case "AUTO" ->
//                JOptionPane.showMessageDialog(
//                        this, mensaje, "DATOS VEHÍCULO",
//                        JOptionPane.PLAIN_MESSAGE,
//                        icono("/Imagenes/Transporte.png", 64, 64)
//                );
//
//            case "MOTO" ->
//                JOptionPane.showMessageDialog(
//                        this, mensaje, "DATOS VEHÍCULO",
//                        JOptionPane.PLAIN_MESSAGE,
//                        icono("/Imagenes/Moto.png", 64, 64)
//                );
//
//            default ->
//                JOptionPane.showMessageDialog(
//                        this,
//                        "Tipo de vehículo desconocido",
//                        "ADVERTENCIA",
//                        JOptionPane.WARNING_MESSAGE
//                );
//        }
//    }

}
