import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

public class Ventana extends JFrame {

    private final Pista pista;
    private final JPanel lienzo;
    private final JLabel estado;

    private static final int IZQ = 65;
    private static final int ALTO = 55;
    private Point mouse;

    public Ventana(Pista pista) {
        super("Carrera de Hilos - v4.0.3");
        this.pista = pista;
        this.estado = new JLabel("EN CARRERA");

        this.lienzo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujar(g, pista.vista());
            }
        };

        lienzo.setBackground(Color.WHITE);
        lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, 300));
        add(new JScrollPane(lienzo), BorderLayout.CENTER);

        lienzo.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = e.getPoint();
                actualizarMouse(pista.vista());
            }
        });

        lienzo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                mouse = null;
                pista.acelerar(null);
            }
        });

        JPanel controles = new JPanel();

        for (String name : new String[] { "A", "B" }) {
            JButton btnClonar = new JButton("Clonar " + name);
            btnClonar.addActionListener(e -> pista.clonar(name));
            controles.add(btnClonar);
        }

        // v4.0.1: botón para cambiar forma
        JButton btnForma = new JButton("Cambiar Forma");
        btnForma.addActionListener(e -> pista.cambiarForma(null));
        controles.add(btnForma);

        // v4.0.2: botón para disminuir velocidad de A y B
        JButton btnLento = new JButton("Frenar A/B");
        btnLento.addActionListener(e -> {
            pista.disminuirVelocidad("A", 3L);
            pista.disminuirVelocidad("B", 3L);
        });
        controles.add(btnLento);

        JButton btnNormal = new JButton("Vel. Normal");
        btnNormal.addActionListener(e -> pista.normalizarTodos());
        controles.add(btnNormal);

        JButton btnReiniciar = new JButton("Reiniciar");

        controles.add(estado);
        controles.add(btnReiniciar);
        add(controles, BorderLayout.SOUTH);

        Timer refresco = new Timer(30, null);
        refresco.addActionListener(e -> {
            Pista.Vista vista = pista.vista();
            int altura = Math.max(300, 45 + vista.corredores().size() * ALTO);

            if (lienzo.getPreferredSize().height != altura) {
                lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, altura));
                lienzo.revalidate();
            }

            actualizarMouse(vista);
            lienzo.repaint();

            if (vista.ganador() != null) {
                estado.setText("Ganador : " + vista.ganador());
                refresco.stop();
            }
        });

        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
            estado.setText("EN CARRERA");
            refresco.restart();
            lienzo.repaint();
        });

        configurarAtajosTeclado();

        refresco.start();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // v4.0.3: disminuir velocidad con teclas
    private void configurarAtajosTeclado() {
        JComponent root = getRootPane();
        var inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        var actionMap = root.getActionMap();

        // Tecla '1' o 'Q': disminuye velocidad de A
        inputMap.put(KeyStroke.getKeyStroke("1"), "frenarA");
        inputMap.put(KeyStroke.getKeyStroke("Q"), "frenarA");
        actionMap.put("frenarA", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pista.disminuirVelocidad("A", 3L);
                estado.setText("EN CARRERA (A lento - tecla)");
            }
        });

        // Tecla '2' o 'W': disminuye velocidad de B
        inputMap.put(KeyStroke.getKeyStroke("2"), "frenarB");
        inputMap.put(KeyStroke.getKeyStroke("W"), "frenarB");
        actionMap.put("frenarB", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pista.disminuirVelocidad("B", 3L);
                estado.setText("EN CARRERA (B lento - tecla)");
            }
        });

        // Tecla 'N': vuelve a velocidad normal
        inputMap.put(KeyStroke.getKeyStroke("N"), "normalVel");
        actionMap.put("normalVel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pista.normalizarTodos();
                estado.setText("EN CARRERA (velocidad normal)");
            }
        });
    }

    private void dibujar(Graphics g, Pista.Vista vista) {
        int metaX = IZQ + pista.meta();

        g.setColor(Color.BLACK);
        g.drawString("META", metaX - 15, 18);
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());

        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y + 19);
            g.drawLine(IZQ, y + 35, metaX, y + 35);

            g.setColor(c.color());
            int x = IZQ + c.x();

            // v4.0.1: cambio de forma del corredor
            switch (c.forma()) {
                case CIRCULO -> g.fillOval(x, y, Pista.LADO, Pista.LADO);
                case REDONDEADO -> g.fillRoundRect(x, y, Pista.LADO, Pista.LADO, 12, 12);
                case CUADRADO -> g.fillRect(x, y, Pista.LADO, Pista.LADO);
            }

            y += ALTO;
        }
    }

    private void actualizarMouse(Pista.Vista vista) {
        String seleccionado = null;
        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            Rectangle area = new Rectangle(IZQ + c.x(), y, Pista.LADO, Pista.LADO);
            if (mouse != null && area.contains(mouse)) {
                seleccionado = c.nombre();
            }
            y += ALTO;
        }
        pista.acelerar(seleccionado);
    }
}