package petcare.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import petcare.model.StatusAgendamento;

/**
 * Tabela no estilo do projeto: cabeçalho colorido, linhas de 42 px, linha selecionada
 * com marcador âmbar à esquerda, somente leitura.
 */
public class Tabela extends JTable {

    private final JScrollPane rolagem;

    public Tabela(String[] colunas, int[] larguras, String nomeAcessivel) {
        super(new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        setRowHeight(42);
        setFont(Tema.fonte(Font.PLAIN, 14));
        setForeground(Tema.TEXTO);
        setBackground(Tema.SUPERFICIE);
        setGridColor(Tema.GRADE);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionBackground(Tema.HOVER);
        setSelectionForeground(Tema.TEXTO);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setAutoResizeMode(AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        getAccessibleContext().setAccessibleName(nomeAcessivel);
        setDefaultRenderer(Object.class, new Celula());

        JTableHeader cab = getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setPreferredSize(new Dimension(10, 42));
        cab.setDefaultRenderer(new Cabecalho());
        for (int i = 0; i < larguras.length; i++) {
            TableColumn c = getColumnModel().getColumn(i);
            c.setPreferredWidth(larguras[i]);
        }

        rolagem = new JScrollPane(this);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.GRADE));
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { rolagem.setBorder(BorderFactory.createLineBorder(Tema.FOCO, 3)); }
            @Override public void focusLost(FocusEvent e) { rolagem.setBorder(BorderFactory.createLineBorder(Tema.GRADE)); }
        });
    }

    /** Painel de rolagem que envolve a tabela (use este no layout). */
    public JScrollPane comRolagem() {
        return rolagem;
    }

    public DefaultTableModel modelo() {
        return (DefaultTableModel) getModel();
    }

    public void limpar() {
        modelo().setRowCount(0);
    }

    public void adicionarLinha(Object... valores) {
        modelo().addRow(valores);
    }

    public void selecionarLinha(int linha) {
        if (linha >= 0 && linha < getRowCount()) {
            setRowSelectionInterval(linha, linha);
            scrollRectToVisible(getCellRect(linha, 0, true));
        } else {
            clearSelection();
        }
    }

    private static final class Cabecalho implements TableCellRenderer {
        private final JLabel l = new JLabel();

        Cabecalho() {
            l.setOpaque(true);
            l.setBackground(Tema.PRIMARIA);
            l.setForeground(Color.WHITE);
            l.setFont(Tema.fonte(Font.BOLD, 13));
            l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            l.setText(v == null ? "" : v.toString());
            return l;
        }
    }

    /** Célula padrão: texto com margem e marcador âmbar na primeira coluna da linha selecionada. */
    public static class Celula extends DefaultTableCellRenderer {
        private static final Border NORMAL = BorderFactory.createEmptyBorder(0, 12, 0, 8);
        private static final Border MARCADA = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, Tema.DESTAQUE), BorderFactory.createEmptyBorder(0, 7, 0, 8));

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, r, c);
            setBorder(sel && c == 0 ? MARCADA : NORMAL);
            setForeground(Tema.TEXTO);
            return this;
        }
    }

    /** Desenha o selo de situação do atendimento: cor + ícone + texto. */
    public static class SeloSituacao extends JPanel implements TableCellRenderer {
        private StatusAgendamento status;
        private boolean selecionada;

        public SeloSituacao() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            status = (StatusAgendamento) v;
            selecionada = sel;
            setBackground(sel ? Tema.HOVER : Tema.SUPERFICIE);
            getAccessibleContext().setAccessibleName(rotulo(status));
            return this;
        }

        public static String rotulo(StatusAgendamento s) {
            switch (s) {
                case CONCLUIDO: return "Concluído";
                case CANCELADO: return "Cancelado";
                default: return "Agendado";
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (status != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                desenhar(g2, 10, (getHeight() - 24) / 2, status);
                g2.dispose();
            }
        }

        /** Desenha o selo com o canto superior esquerdo em (x, y). Largura 108 px, altura 24 px. */
        public static void desenhar(Graphics2D g2, int x, int y, StatusAgendamento s) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color fg = s == StatusAgendamento.CONCLUIDO ? Tema.OK_FG : s == StatusAgendamento.CANCELADO ? Tema.ERRO_FG : Tema.INFO_FG;
            Color bg = s == StatusAgendamento.CONCLUIDO ? Tema.OK_BG : s == StatusAgendamento.CANCELADO ? Tema.ERRO_BG : Tema.INFO_BG;
            g2.setColor(bg);
            g2.fillRoundRect(x, y, 108, 24, 24, 24);
            g2.setColor(fg);
            g2.drawRoundRect(x, y, 108, 24, 24, 24);
            int ix = x + 16, iy = y + 12;
            g2.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            if (s == StatusAgendamento.AGENDADO) {
                g2.drawOval(ix - 6, iy - 6, 12, 12);
                g2.drawLine(ix, iy - 3, ix, iy);
                g2.drawLine(ix, iy, ix + 3, iy + 2);
            } else if (s == StatusAgendamento.CONCLUIDO) {
                g2.drawLine(ix - 5, iy, ix - 1, iy + 4);
                g2.drawLine(ix - 1, iy + 4, ix + 5, iy - 4);
            } else {
                g2.drawLine(ix - 4, iy - 4, ix + 4, iy + 4);
                g2.drawLine(ix + 4, iy - 4, ix - 4, iy + 4);
            }
            g2.setFont(Tema.fonte(Font.BOLD, 12));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(rotulo(s), x + 30, y + (24 + fm.getAscent() - fm.getDescent()) / 2);
        }
    }

    /** Coluna de ações: "Concluir | Cancelar" (agendados) ou "Detalhes", sublinhados como links. */
    public static class Acoes extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            super.getTableCellRendererComponent(t, "<html><u>" + v.toString().replace(" | ", "</u> | <u>") + "</u></html>", sel, false, r, c);
            setFont(Tema.fonte(Font.BOLD, 13));
            setForeground(Tema.PRIMARIA);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }
}
