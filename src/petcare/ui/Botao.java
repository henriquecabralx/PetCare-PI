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
import javax.swing.plaf.basic.BasicGraphicsUtils;

/**
 * Botão do guia de estilo, em três tipos: primário (cheio), secundário (contorno) e perigo.
 * O foco do teclado é mostrado por um anel azul de 3 px e a tecla Enter também aciona o botão.
 */
public class Botao extends JButton {

    public enum Tipo { PRIMARIO, SECUNDARIO, PERIGO }

    private final Tipo tipo;

    public Botao(String texto, Tipo tipo) {
        super(texto);
        this.tipo = tipo;
        setFont(Tema.fonte(Font.BOLD, 14));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false), "pressed");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, true), "released");
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public Botao(String texto) {
        this(texto, Tipo.SECUNDARIO);
    }

    public Botao comMnemonico(int tecla) {
        setMnemonic(tecla);
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int largura = fm.stringWidth(getText()) + 40;
        return new Dimension(Math.max(largura, 96), 44);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int x = 3, y = 3, w = getWidth() - 7, h = getHeight() - 7;
        boolean ativo = isEnabled();
        boolean sobre = ativo && (getModel().isRollover() || getModel().isArmed());
        Color fundo, contorno, texto;
        switch (tipo) {
            case PRIMARIO:
                fundo = !ativo ? new Color(0xE4E7EB) : sobre ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
                contorno = fundo;
                texto = ativo ? Color.WHITE : new Color(0x6B7280);
                break;
            case PERIGO:
                fundo = !ativo ? Color.WHITE : sobre ? Tema.ERRO_BG : Color.WHITE;
                contorno = ativo ? Tema.ERRO_FG : new Color(0x9AA5B1);
                texto = ativo ? Tema.ERRO_FG : new Color(0x6B7280);
                break;
            default:
                fundo = !ativo ? Color.WHITE : sobre ? Tema.HOVER : Color.WHITE;
                contorno = ativo ? Tema.PRIMARIA : new Color(0x9AA5B1);
                texto = ativo ? Tema.PRIMARIA : new Color(0x6B7280);
        }
        g2.setColor(fundo);
        g2.fillRoundRect(x, y, w, h, 8, 8);
        if (tipo != Tipo.PRIMARIO || !ativo) {
            g2.setColor(contorno);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 8, 8);
        }
        if (isFocusOwner()) {
            g2.setColor(Tema.FOCO);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
        }
        g2.setFont(getFont());
        g2.setColor(texto);
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (w - fm.stringWidth(getText())) / 2;
        int ty = y + (h + fm.getAscent() - fm.getDescent()) / 2;
        BasicGraphicsUtils.drawStringUnderlineCharAt(g2, getText(), getDisplayedMnemonicIndex(), tx, ty);
        g2.dispose();
    }
}
