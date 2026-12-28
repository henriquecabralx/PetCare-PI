package petcare.ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JTextField;

/**
 * Campo de texto no estilo do projeto: borda com foco visível, texto de exemplo (placeholder)
 * e marcação de erro.
 */
public class CampoTexto extends JTextField {

    private final String dica;

    public CampoTexto() {
        this(null);
    }

    public CampoTexto(String dica) {
        this.dica = dica;
        setFont(Tema.fonte(Font.PLAIN, 14));
        setForeground(Tema.TEXTO);
        setBackground(Tema.SUPERFICIE);
        setCaretColor(Tema.TEXTO);
        setDisabledTextColor(Tema.TEXTO_SEC);
        setSelectionColor(Tema.HOVER);
        setSelectedTextColor(Tema.TEXTO);
        Bordas.estilizarCampo(this);
    }

    @Override
    public void setEditable(boolean b) {
        super.setEditable(b);
        setBackground(b ? Tema.SUPERFICIE : Tema.FUNDO);
    }

    public void setErro(boolean erro) {
        Bordas.marcarErro(this, erro);
    }

    /** Define o nome lido pelos leitores de tela. */
    public CampoTexto comNomeAcessivel(String nome) {
        getAccessibleContext().setAccessibleName(nome);
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (dica != null && getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.TEXTO_SEC);
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(dica, getInsets().left, y);
            g2.dispose();
        }
    }
}
