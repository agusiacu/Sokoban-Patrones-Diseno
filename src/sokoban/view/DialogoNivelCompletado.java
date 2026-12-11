package sokoban.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import sokoban.dto.GameSnapshot;
import sokoban.model.puntaje.ResultadoPuntaje;

/** Dialogo modal que muestra el resultado de un nivel con el estilo del menu principal. */
final class DialogoNivelCompletado extends JDialog {

    private static final int PUNTAJE_MAXIMO = 1000;
    private static final int ANCHO_CONTENIDO = 280;
    private static final Dimension TAMANO_BOTON = new Dimension(220, 44);

    private DialogoNivelCompletado(Frame owner, GameSnapshot resumen, ResultadoPuntaje puntaje) {
        super(owner, "¡Nivel completado!", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(Palette.MENU_BACKGROUND);
        contenido.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Palette.MENU_GRID),
                BorderFactory.createEmptyBorder(26, 32, 26, 32)));

        contenido.add(centrado(new InsigniaExito()));
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(etiqueta("¡Nivel completado!", Font.BOLD, 24, Palette.MENU_TEXT));
        contenido.add(Box.createVerticalStrut(4));
        contenido.add(etiqueta("Nivel " + resumen.level() + " completado", Font.PLAIN, 13, Palette.MENU_MUTED));
        contenido.add(Box.createVerticalStrut(20));
        contenido.add(bloquePuntaje(puntaje));
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(bloqueEstadisticas(resumen));
        contenido.add(Box.createVerticalStrut(24));
        contenido.add(botonContinuar());

        setContentPane(contenido);
        registrarTeclaDeCierre("ENTER");
        registrarTeclaDeCierre("ESCAPE");
        pack();
        setLocationRelativeTo(owner);
    }

    /** Bloquea hasta que el usuario cierra el dialogo, igual que el JOptionPane anterior. */
    static void mostrar(Frame owner, GameSnapshot resumen, ResultadoPuntaje puntaje) {
        new DialogoNivelCompletado(owner, resumen, puntaje).setVisible(true);
    }

    private JPanel bloquePuntaje(ResultadoPuntaje puntaje) {
        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));
        JLabel puntos = new JLabel(String.valueOf(puntaje.puntos()));
        puntos.setFont(new Font(Palette.FONT_FAMILY, Font.BOLD, 38));
        puntos.setForeground(Palette.GOAL);
        JLabel maximo = new JLabel(" / " + PUNTAJE_MAXIMO);
        maximo.setFont(new Font(Palette.FONT_FAMILY, Font.PLAIN, 16));
        maximo.setForeground(Palette.MENU_MUTED);
        fila.add(puntos);
        fila.add(maximo);

        JPanel bloque = new JPanel();
        bloque.setOpaque(false);
        bloque.setLayout(new BoxLayout(bloque, BoxLayout.Y_AXIS));
        bloque.add(etiqueta("PUNTAJE", Font.BOLD, 11, Palette.MENU_MUTED));
        bloque.add(centrado(fila));
        bloque.add(etiqueta("Política: " + puntaje.politicaAplicada(), Font.PLAIN, 13, Palette.MENU_TEXT));
        bloque.setAlignmentX(Component.CENTER_ALIGNMENT);
        return bloque;
    }

    private JPanel bloqueEstadisticas(GameSnapshot resumen) {
        JPanel tabla = new JPanel();
        tabla.setLayout(new BoxLayout(tabla, BoxLayout.Y_AXIS));
        tabla.setBackground(Palette.MENU_GRID);
        tabla.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        tabla.add(fila("Movimientos", resumen.moves()));
        tabla.add(Box.createVerticalStrut(6));
        tabla.add(fila("Empujes", resumen.pushes()));
        tabla.add(Box.createVerticalStrut(6));
        tabla.add(fila("Usos de deshacer", resumen.undoUses()));
        Dimension tamano = new Dimension(ANCHO_CONTENIDO, tabla.getPreferredSize().height);
        tabla.setPreferredSize(tamano);
        tabla.setMaximumSize(tamano);
        tabla.setAlignmentX(Component.CENTER_ALIGNMENT);
        return tabla;
    }

    private JPanel fila(String nombre, int valor) {
        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(new Font(Palette.FONT_FAMILY, Font.PLAIN, 13));
        etiqueta.setForeground(Palette.MENU_MUTED);

        JLabel numero = new JLabel(String.valueOf(valor));
        numero.setFont(new Font(Palette.FONT_FAMILY, Font.BOLD, 14));
        numero.setForeground(Palette.MENU_TEXT);

        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.add(etiqueta, BorderLayout.WEST);
        fila.add(numero, BorderLayout.EAST);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        return fila;
    }

    private JButton botonContinuar() {
        JButton boton = Buttons.createPrimary("Continuar", this::dispose);
        boton.setPreferredSize(TAMANO_BOTON);
        boton.setMinimumSize(TAMANO_BOTON);
        boton.setMaximumSize(TAMANO_BOTON);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        return boton;
    }

    /** El boton no es focusable (estilo de Buttons), por eso las teclas se registran en el root pane. */
    private void registrarTeclaDeCierre(String tecla) {
        JComponent raiz = getRootPane();
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), "cerrar");
        raiz.getActionMap().put("cerrar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                dispose();
            }
        });
    }

    private static JLabel etiqueta(String texto, int estilo, int tamano, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font(Palette.FONT_FAMILY, estilo, tamano));
        etiqueta.setForeground(color);
        etiqueta.setHorizontalAlignment(JLabel.CENTER);
        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
        etiqueta.setMaximumSize(new Dimension(Short.MAX_VALUE, etiqueta.getPreferredSize().height));
        return etiqueta;
    }

    private static JComponent centrado(JComponent componente) {
        componente.setAlignmentX(Component.CENTER_ALIGNMENT);
        componente.setMaximumSize(componente.getPreferredSize());
        return componente;
    }

    /** Encabezado sobrio: tilde verde de "caja en destino" y una fila de colores del titulo. */
    private static final class InsigniaExito extends JComponent {

        private static final int DIAMETRO = 44;
        private static final int CUADRO = 8;
        private static final int SEPARACION = 6;
        private static final int CANTIDAD = 5;

        InsigniaExito() {
            int anchoFila = CANTIDAD * CUADRO + (CANTIDAD - 1) * SEPARACION;
            setPreferredSize(new Dimension(Math.max(DIAMETRO, anchoFila) + 2, DIAMETRO + 14 + CUADRO));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int x = (getWidth() - DIAMETRO) / 2;
                g2.setColor(Palette.BOX_IN_PLACE);
                g2.fillOval(x, 0, DIAMETRO, DIAMETRO);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[] {x + 13, x + 20, x + 32}, new int[] {23, 30, 16}, 3);

                int anchoFila = CANTIDAD * CUADRO + (CANTIDAD - 1) * SEPARACION;
                int inicio = (getWidth() - anchoFila) / 2;
                int y = DIAMETRO + 12;
                for (int i = 0; i < CANTIDAD; i++) {
                    g2.setColor(Palette.titleColor(i));
                    g2.fillRoundRect(inicio + i * (CUADRO + SEPARACION), y, CUADRO, CUADRO, 3, 3);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
