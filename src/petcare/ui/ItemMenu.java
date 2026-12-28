package petcare.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import javax.swing.JButton;
import javax.swing.KeyStroke;

/**
 * Item do menu lateral: nome da tela, atalho escrito à direita, destaque do item ativo
 * (fundo mais claro + marcador âmbar) e anel branco de foco do teclado.
 */
class ItemMenu extends JButton {

    private final String atalho;
    private boolean ativo;

    ItemMenu(String texto, String atalho) {
        super(texto);
        this.atalho = atalho;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(210, 46));
        setMaximumSize(new Dimension(210, 46));
        getAccessibleContext().setAccessibleName(texto);
        getAccessibleContext().setAccessibleDescription("Atalho " + atalho);
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false), "pressed");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, true), "released");
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    void setAtivo(boolean ativo) {
        this.ativo = ativo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (ativo) {
            g2.setColor(Tema.MENU_ATIVO);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            g2.setColor(Tema.DESTAQUE);
            g2.fillRoundRect(0, 4, 5, h - 8, 4, 4);
        } else if (getModel().isRollover()) {
            g2.setColor(new Color(0x0F4D61));
            g2.fillRoundRect(0, 0, w, h, 12, 12);
        }
        if (isFocusOwner()) {
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.fonte(ativo ? Font.BOLD : Font.PLAIN, 15));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), 24, (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.setFont(Tema.fonte(Font.PLAIN, 11));
        FontMetrics fm2 = g2.getFontMetrics();
        g2.drawString(atalho, w - 12 - fm2.stringWidth(atalho), (h + fm2.getAscent() - fm2.getDescent()) / 2);
        g2.dispose();
    }
}
