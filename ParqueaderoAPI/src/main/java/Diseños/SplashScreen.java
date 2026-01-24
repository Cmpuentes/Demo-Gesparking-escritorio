package Diseños;


import Presentacion.Jmenuprin;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.Timer;

public class SplashScreen extends JWindow {

    private static final long serialVersionUID = 1L;

    private JLabel lblcarga;
    private JLabel lblporcentaje;

    public SplashScreen() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0)); // Transparencia real
        setLocationRelativeTo(null);
        progressbar();
    }

    private void initComponents() {

        // ===== GIF =====
        JLabel gif = new JLabel(
                new ImageIcon(getClass().getResource("/imagenes/Gesnnova.gif"))
        );
        gif.setOpaque(false);

        // ===== LABEL MENSAJE =====
        lblcarga = new JLabel("Preparando entorno...");
        lblcarga.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblcarga.setForeground(Color.BLACK);
        lblcarga.setHorizontalAlignment(SwingConstants.CENTER);

        // ===== LABEL PORCENTAJE =====
        lblporcentaje = new JLabel("0%");
        lblporcentaje.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblporcentaje.setForeground(Color.BLACK);
        lblporcentaje.setHorizontalAlignment(SwingConstants.CENTER);

        // ===== PANEL PRINCIPAL =====
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.add(gif, BorderLayout.CENTER);

        // ===== PANEL TEXTO =====
        JPanel panelTexto = new JPanel(new GridLayout(2, 1));
        panelTexto.setOpaque(false);
        panelTexto.add(lblcarga);
        panelTexto.add(lblporcentaje);

        panel.add(panelTexto, BorderLayout.SOUTH);

        getContentPane().add(panel);
        pack();
    }

 private int progreso = 0;

private void progressbar() {

    Timer timer = new Timer(120, (var e) -> {

        progreso++;

        lblporcentaje.setText(progreso + "%");

        if (progreso == 10) {
            lblcarga.setText("Iniciando sistema...");
        }
        if (progreso == 30) {
            lblcarga.setText("Cargando módulos...");
        }
        if (progreso == 60) {
            lblcarga.setText("Iniciando servicios...");
        }
        if (progreso == 90) {
            lblcarga.setText("Finalizando carga...");
        }

        if (progreso >= 100) {
            ((Timer) e.getSource()).stop();

            // Abrir sistema real
            EventQueue.invokeLater(() -> {
                try {
                    new Jmenuprin().setVisible(true);
                } catch (Exception ex) {
                    Logger.getLogger(SplashScreen.class.getName()).log(Level.SEVERE, null, ex);
                }
            });

            dispose();
        }
    });

    timer.start();
}

}

