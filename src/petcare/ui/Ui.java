package petcare.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Pequenos componentes e atalhos de montagem usados por todas as telas.
 */
public final class Ui {

    private Ui() { }

    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fonte(Font.BOLD, 12));
        l.setForeground(Tema.TEXTO);
        return l;
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fonte(Font.BOLD, 16));
        l.setForeground(Tema.PRIMARIA);
        return l;
    }

    public static JLabel auxiliar(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fonte(Font.PLAIN, 12));
        l.setForeground(Tema.TEXTO_SEC);
        return l;
    }

    /** Rótulo acima do campo, ligado a ele para os leitores de tela. */
    public static JPanel bloco(String rotulo, JComponent campo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = rotulo(rotulo);
        l.setLabelFor(campo);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(campo);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /** Lista suspensa no estilo do projeto, com texto "Selecione…" enquanto nada foi escolhido. */
    public static <T> JComboBox<T> combo(List<T> itens, Function<T, String> texto, String nomeAcessivel) {
        JComboBox<T> c = new JComboBox<>(new DefaultComboBoxModel<>(new java.util.Vector<>(itens)));
        c.setFont(Tema.fonte(Font.PLAIN, 14));
        c.setBackground(Tema.SUPERFICIE);
        c.setForeground(Tema.TEXTO);
        c.setPreferredSize(new Dimension(200, 38));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> list, Object valor, int i, boolean sel, boolean foco) {
                super.getListCellRendererComponent(list, valor, i, sel, foco);
                setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                if (valor == null) {
                    setText("Selecione…");
                    setFont(getFont().deriveFont(Font.ITALIC));
                    if (!sel) {
                        setForeground(Tema.TEXTO_SEC);
                    }
                } else {
                    setText(texto.apply((T) valor));
                }
                if (sel) {
                    setBackground(Tema.HOVER);
                    setForeground(Tema.TEXTO);
                }
                return this;
            }
        });
        c.setSelectedIndex(-1);
        c.getAccessibleContext().setAccessibleName(nomeAcessivel);
        Bordas.estilizarCampo(c);
        return c;
    }

    /** Painel branco com cantos arredondados e contorno cinza claro. */
    public static class Cartao extends JPanel {
        public Cartao() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.SUPERFICIE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(Tema.GRADE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Faixa de mensagem dentro do formulário. Erros usam vermelho com o sinal "×" e sucessos
     * usam verde com "OK", sempre acompanhados do texto (a cor nunca é a única pista).
     */
    public static class Aviso extends JPanel {
        private final JLabel texto = new JLabel();
        private boolean erro;

        public Aviso() {
            setOpaque(false);
            setLayout(new java.awt.BorderLayout());
            texto.setFont(Tema.fonte(Font.BOLD, 13));
            texto.setVerticalAlignment(SwingConstants.CENTER);
            add(texto);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
            setVisible(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            getAccessibleContext().setAccessibleName("Mensagem do sistema");
        }

        public void erro(String mensagem) {
            mostrar(mensagem, true);
        }

        public void sucesso(String mensagem) {
            mostrar(mensagem, false);
        }

        private void mostrar(String mensagem, boolean erro) {
            this.erro = erro;
            texto.setForeground(erro ? Tema.ERRO_FG : Tema.OK_FG);
            texto.setText("<html>" + (erro ? "× " : "OK – ") + escapar(mensagem) + "</html>");
            getAccessibleContext().setAccessibleDescription(mensagem);
            setVisible(true);
            revalidate();
            repaint();
        }

        public void ocultar() {
            setVisible(false);
            revalidate();
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(erro ? Tema.ERRO_BG : Tema.OK_BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setColor(erro ? Tema.ERRO_FG : Tema.OK_FG);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }

        private static String escapar(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }
}
