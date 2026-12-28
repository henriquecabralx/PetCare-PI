package petcare.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.border.AbstractBorder;

/**
 * Borda dos campos de formulário: contorno cinza normal, anel azul de 3 px com foco
 * e contorno vermelho de 2 px quando há erro (acessibilidade: não depende só da cor,
 * pois a espessura muda e a tela mostra a mensagem escrita).
 */
public final class Bordas {

    private Bordas() { }

    private static final String ERRO = "petcare.erro";

    public static void marcarErro(JComponent c, boolean erro) {
        c.putClientProperty(ERRO, erro);
        c.repaint();
    }

    /** Aplica a borda de campo e repinta o componente quando ele ganha ou perde o foco. */
    public static void estilizarCampo(JComponent c) {
        c.setBorder(new BordaCampo());
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.repaint(); }
            @Override public void focusLost(FocusEvent e) { c.repaint(); }
        });
    }

    private static final class BordaCampo extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean erro = Boolean.TRUE.equals(((JComponent) c).getClientProperty(ERRO));
            boolean foco = c.isFocusOwner();
            Color cor = foco ? Tema.FOCO : erro ? Tema.ERRO_FG : Tema.BORDA;
            float espessura = foco ? 3f : erro ? 2f : 1f;
            g2.setColor(cor);
            g2.setStroke(new BasicStroke(espessura));
            float m = espessura / 2f;
            g2.draw(new java.awt.geom.RoundRectangle2D.Float(x + m, y + m, w - espessura, h - espessura, 6, 6));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 10, 4, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(4, 10, 4, 10);
            return insets;
        }
    }
}
