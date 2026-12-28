package petcare.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import petcare.model.Agendamento;
import petcare.model.RegraDeNegocioException;
import petcare.model.StatusAgendamento;
import petcare.service.Sistema;

/**
 * Tela inicial: agenda do dia (RF05) com resumo, tabela de atendimentos e as ações
 * Concluir e Cancelar (RF06). Abre o diálogo de novo agendamento (RF04).
 */
public class PainelAgenda extends JPanel implements Tela {

    private static final int COL_SITUACAO = 5;
    private static final int COL_ACOES = 6;

    private final Sistema sistema;
    private LocalDate dia = LocalDate.now();
    private final JLabel lblData = new JLabel("", SwingConstants.CENTER);
    private final JLabel valAgendados = new JLabel();
    private final JLabel valConcluidos = new JLabel();
    private final JLabel valCancelados = new JLabel();
    private final JLabel valFaturamento = new JLabel();
    private final Tabela tabela = new Tabela(
            new String[] {"Hora", "Pet", "Tutor", "Serviço", "Valor", "Situação", "Ações"},
            new int[] {80, 150, 200, 150, 110, 140, 190}, "Atendimentos do dia");
    private final JLabel vazio = new JLabel("Nenhum atendimento neste dia. Use \"+ Novo agendamento\" para marcar um horário.", SwingConstants.CENTER);
    private final Botao btnDetalhes = new Botao("Detalhes", Botao.Tipo.SECUNDARIO);
    private final Botao btnConcluir = new Botao("Concluir atendimento", Botao.Tipo.PRIMARIO);
    private final Botao btnCancelar = new Botao("Cancelar atendimento", Botao.Tipo.PERIGO);
    private List<Agendamento> linhas = new ArrayList<>();

    public PainelAgenda(Sistema sistema) {
        this.sistema = sistema;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        // ---- topo: navegação por dia e botão de novo agendamento
        Botao anterior = new Botao("<", Botao.Tipo.SECUNDARIO);
        Botao proximo = new Botao(">", Botao.Tipo.SECUNDARIO);
        Botao hoje = new Botao("Hoje", Botao.Tipo.SECUNDARIO);
        Botao novo = new Botao("+ Novo agendamento (Ctrl+N)", Botao.Tipo.PRIMARIO);
        anterior.setPreferredSize(new Dimension(52, 44));
        proximo.setPreferredSize(new Dimension(52, 44));
        anterior.getAccessibleContext().setAccessibleName("Dia anterior");
        proximo.getAccessibleContext().setAccessibleName("Próximo dia");
        anterior.setToolTipText("Dia anterior");
        proximo.setToolTipText("Próximo dia");
        hoje.setMnemonic(KeyEvent.VK_H);
        anterior.addActionListener(e -> mudarDia(dia.minusDays(1)));
        proximo.addActionListener(e -> mudarDia(dia.plusDays(1)));
        hoje.addActionListener(e -> mudarDia(LocalDate.now()));
        novo.addActionListener(e -> novo());
        lblData.setFont(Tema.fonte(Font.BOLD, 14));
        lblData.setForeground(Tema.TEXTO);
        lblData.setOpaque(true);
        lblData.setBackground(Tema.SUPERFICIE);
        lblData.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        lblData.setPreferredSize(new Dimension(190, 38));
        lblData.getAccessibleContext().setAccessibleName("Dia exibido na agenda");

        JPanel navegacao = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        navegacao.setOpaque(false);
        navegacao.add(anterior);
        navegacao.add(lblData);
        navegacao.add(proximo);
        navegacao.add(hoje);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(navegacao, BorderLayout.WEST);
        topo.add(novo, BorderLayout.EAST);

        // ---- cartões de resumo
        JPanel cartoes = new JPanel(new GridLayout(1, 4, 16, 0));
        cartoes.setOpaque(false);
        cartoes.add(cartao("Agendados", valAgendados));
        cartoes.add(cartao("Concluídos", valConcluidos));
        cartoes.add(cartao("Cancelados", valCancelados));
        cartoes.add(cartao("Faturamento do dia", valFaturamento));
        cartoes.setPreferredSize(new Dimension(10, 80));

        JPanel norte = new JPanel();
        norte.setOpaque(false);
        norte.setLayout(new BoxLayout(norte, BoxLayout.Y_AXIS));
        topo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        norte.add(topo);
        norte.add(Box.createVerticalStrut(14));
        norte.add(cartoes);
        add(norte, BorderLayout.NORTH);

        // ---- tabela
        tabela.getColumnModel().getColumn(COL_SITUACAO).setCellRenderer(new Tabela.SeloSituacao());
        tabela.getColumnModel().getColumn(COL_ACOES).setCellRenderer(new Tabela.Acoes());
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarBotoes());
        tabela.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { aoClicar(e); }
        });
        tabela.getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "detalhes");
        tabela.getActionMap().put("detalhes", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { detalhes(selecionado()); }
        });
        vazio.setFont(Tema.fonte(Font.ITALIC, 14));
        vazio.setForeground(Tema.TEXTO_SEC);
        vazio.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(tabela.comRolagem(), BorderLayout.CENTER);
        centro.add(vazio, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        // ---- rodapé: dica e ações para o atendimento selecionado
        btnDetalhes.setMnemonic(KeyEvent.VK_D);
        btnConcluir.setMnemonic(KeyEvent.VK_O);
        btnDetalhes.addActionListener(e -> detalhes(selecionado()));
        btnConcluir.addActionListener(e -> concluir(selecionado()));
        btnCancelar.addActionListener(e -> cancelar(selecionado()));
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(btnDetalhes);
        acoes.add(btnConcluir);
        acoes.add(btnCancelar);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        JLabel dica = Ui.auxiliar("Selecione uma linha e use Enter para abrir os detalhes do atendimento.");
        dica.setFont(dica.getFont().deriveFont(Font.ITALIC, 13f));
        rodape.add(dica, BorderLayout.WEST);
        rodape.add(acoes, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);
    }

    private JPanel cartao(String titulo, JLabel valor) {
        Ui.Cartao c = new Ui.Cartao();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        JLabel t = new JLabel(titulo);
        t.setFont(Tema.fonte(Font.PLAIN, 13));
        t.setForeground(Tema.TEXTO_SEC);
        valor.setFont(Tema.fonte(Font.BOLD, 24));
        valor.setForeground(Tema.PRIMARIA);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        valor.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setLabelFor(valor);
        c.add(t);
        c.add(valor);
        return c;
    }

    @Override
    public String getTitulo() {
        return "Agenda do dia";
    }

    @Override
    public void aoExibir() {
        atualizar();
    }

    /** Ctrl+N: abre o diálogo de novo agendamento. */
    @Override
    public void novo() {
        DialogoAgendamento d = new DialogoAgendamento(SwingUtilities.getWindowAncestor(this), sistema, dia);
        d.setVisible(true);
        Agendamento criado = d.getResultado();
        if (criado != null) {
            dia = criado.getDataHora().toLocalDate();
            atualizar();
            selecionar(criado);
        }
    }

    private void mudarDia(LocalDate novoDia) {
        dia = novoDia;
        atualizar();
    }

    private void atualizar() {
        linhas = sistema.getAgenda().listarPorDia(dia);
        tabela.limpar();
        int agendados = 0, concluidos = 0, cancelados = 0;
        double faturado = 0;
        for (Agendamento a : linhas) {
            String acoes = a.getStatus() == StatusAgendamento.AGENDADO ? "Concluir | Cancelar" : "Detalhes";
            tabela.adicionarLinha(Formatos.hora(a.getDataHora().toLocalTime()), a.getPet().getNome(), a.getTutor().getNome(),
                    a.getServico().getNome(), Formatos.moeda(a.getValorCobrado()), a.getStatus(), acoes);
            switch (a.getStatus()) {
                case AGENDADO: agendados++; break;
                case CONCLUIDO: concluidos++; faturado += a.getValorCobrado(); break;
                default: cancelados++;
            }
        }
        lblData.setText(Formatos.dataComDiaDaSemana(dia));
        valAgendados.setText(String.valueOf(agendados));
        valConcluidos.setText(String.valueOf(concluidos));
        valCancelados.setText(String.valueOf(cancelados));
        valFaturamento.setText(Formatos.moeda(faturado));
        vazio.setVisible(linhas.isEmpty());
        atualizarBotoes();
    }

    private Agendamento selecionado() {
        int r = tabela.getSelectedRow();
        return r < 0 || r >= linhas.size() ? null : linhas.get(r);
    }

    private void selecionar(Agendamento a) {
        tabela.selecionarLinha(linhas.indexOf(a));
    }

    private void atualizarBotoes() {
        Agendamento a = selecionado();
        btnDetalhes.setEnabled(a != null);
        btnConcluir.setEnabled(a != null && a.getStatus() == StatusAgendamento.AGENDADO);
        btnCancelar.setEnabled(a != null && a.getStatus() == StatusAgendamento.AGENDADO);
    }

    /** Clique duplo abre os detalhes; clique na coluna Ações executa a ação sob o ponteiro. */
    private void aoClicar(MouseEvent e) {
        int r = tabela.rowAtPoint(e.getPoint());
        int c = tabela.columnAtPoint(e.getPoint());
        if (r < 0 || r >= linhas.size()) {
            return;
        }
        Agendamento a = linhas.get(r);
        if (c != COL_ACOES) {
            if (e.getClickCount() == 2) {
                detalhes(a);
            }
            return;
        }
        Rectangle celula = tabela.getCellRect(r, c, false);
        int x = e.getX() - celula.x;
        FontMetrics fm = tabela.getFontMetrics(Tema.fonte(Font.BOLD, 13));
        int fimPrimeiro = 12 + fm.stringWidth(a.getStatus() == StatusAgendamento.AGENDADO ? "Concluir" : "Detalhes");
        if (a.getStatus() != StatusAgendamento.AGENDADO) {
            if (x <= fimPrimeiro + 4) detalhes(a);
        } else if (x <= fimPrimeiro + 4) {
            concluir(a);
        } else if (x >= fimPrimeiro + fm.stringWidth(" | ") - 4) {
            cancelar(a);
        }
    }

    private void detalhes(Agendamento a) {
        if (a == null) {
            return;
        }
        DialogoDetalhes d = new DialogoDetalhes(SwingUtilities.getWindowAncestor(this), sistema.getAgenda(), a);
        d.setVisible(true);
        if (d.alterou()) {
            atualizar();
            selecionar(a);
        }
    }

    private void concluir(Agendamento a) {
        if (a == null) {
            return;
        }
        try {
            sistema.getAgenda().concluir(a);
        } catch (RegraDeNegocioException ex) {
            Dialogos.erro(this, ex.getMessage());
        }
        atualizar();
        selecionar(a);
    }

    private void cancelar(Agendamento a) {
        if (a == null) {
            return;
        }
        String quando = Formatos.hora(a.getDataHora().toLocalTime());
        if (!Dialogos.confirmar(this, "Cancelar atendimento",
                "Cancelar o atendimento de " + a.getPet().getNome() + " (" + a.getServico().getNome() + " às " + quando + ")?",
                "Cancelar atendimento", "Voltar")) {
            return;
        }
        try {
            sistema.getAgenda().cancelar(a);
        } catch (RegraDeNegocioException ex) {
            Dialogos.erro(this, ex.getMessage());
        }
        atualizar();
        selecionar(a);
    }
}
