package petcare.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import petcare.model.RegraDeNegocioException;
import petcare.model.Servico;
import petcare.service.Sistema;

/**
 * Catálogo de serviços (RF03): lista à esquerda e formulário de edição à direita.
 */
public class PainelServicos extends JPanel implements Tela {

    private final Sistema sistema;
    private Servico atual; // null = cadastrando um novo
    private List<Servico> listados = new ArrayList<>();
    private boolean carregando;

    private final Tabela tabela = new Tabela(new String[] {"Serviço", "Descrição", "Preço", "Duração"},
            new int[] {170, 250, 100, 100}, "Lista de serviços");
    private final JLabel lblForm = Ui.titulo("Novo serviço");
    private final CampoTexto txtNome = new CampoTexto();
    private final CampoTexto txtDescricao = new CampoTexto();
    private final CampoTexto txtPreco = new CampoTexto("0,00");
    private final CampoTexto txtDuracao = new CampoTexto("minutos");
    private final Ui.Aviso aviso = new Ui.Aviso();
    private final Botao btnSalvar = new Botao("Salvar", Botao.Tipo.PRIMARIO);
    private final Botao btnCancelar = new Botao("Cancelar", Botao.Tipo.SECUNDARIO);
    private final Botao btnExcluir = new Botao("Excluir serviço", Botao.Tipo.PERIGO);

    public PainelServicos(Sistema sistema) {
        this.sistema = sistema;
        setOpaque(false);
        setLayout(new BorderLayout(24, 0));

        Botao btnNovo = new Botao("+ Novo serviço (Ctrl+N)", Botao.Tipo.PRIMARIO);
        btnNovo.addActionListener(e -> novo());
        JPanel esquerda = new JPanel(new BorderLayout(0, 12));
        esquerda.setOpaque(false);
        JPanel linhaNovo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linhaNovo.setOpaque(false);
        linhaNovo.add(btnNovo);
        esquerda.add(linhaNovo, BorderLayout.NORTH);
        esquerda.add(tabela.comRolagem(), BorderLayout.CENTER);
        JLabel nota = Ui.auxiliar("Alterar o preço não muda atendimentos já agendados (RN05).");
        nota.setFont(nota.getFont().deriveFont(Font.ITALIC, 13f));
        esquerda.add(nota, BorderLayout.SOUTH);
        add(esquerda, BorderLayout.CENTER);

        txtNome.comNomeAcessivel("Nome do serviço");
        txtDescricao.comNomeAcessivel("Descrição do serviço");
        txtPreco.comNomeAcessivel("Preço em reais");
        txtDuracao.comNomeAcessivel("Duração em minutos");
        Mascara.inteiro(txtDuracao, 4);

        Ui.Cartao form = new Ui.Cartao();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        form.setPreferredSize(new java.awt.Dimension(300, 10));
        lblForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblForm);
        form.add(Box.createVerticalStrut(16));
        form.add(Ui.bloco("Nome *", txtNome));
        form.add(Box.createVerticalStrut(12));
        form.add(Ui.bloco("Descrição", txtDescricao));
        form.add(Box.createVerticalStrut(12));
        form.add(Ui.bloco("Preço (R$) *", txtPreco));
        form.add(Box.createVerticalStrut(12));
        form.add(Ui.bloco("Duração (min) *", txtDuracao));
        form.add(Box.createVerticalStrut(12));
        form.add(aviso);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.auxiliar("* campos obrigatórios"));
        form.add(Box.createVerticalStrut(10));

        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linha.setOpaque(false);
        linha.add(btnSalvar);
        linha.add(btnCancelar);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(linha);
        JPanel linhaExcluir = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linhaExcluir.setOpaque(false);
        linhaExcluir.add(btnExcluir);
        linhaExcluir.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(6));
        form.add(linhaExcluir);
        form.add(Box.createVerticalGlue());
        add(form, BorderLayout.EAST);

        btnSalvar.setMnemonic(KeyEvent.VK_S);
        btnCancelar.setMnemonic(KeyEvent.VK_C);
        btnExcluir.setMnemonic(KeyEvent.VK_X);
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> carregarFormulario());
        btnExcluir.addActionListener(e -> excluir());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!carregando && !e.getValueIsAdjusting()) {
                int r = tabela.getSelectedRow();
                if (r >= 0 && r < listados.size()) {
                    atual = listados.get(r);
                    carregarFormulario();
                }
            }
        });
    }

    @Override
    public String getTitulo() {
        return "Catálogo de Serviços";
    }

    @Override
    public void aoExibir() {
        listar();
        if (atual == null && !listados.isEmpty()) {
            tabela.selecionarLinha(0);
        }
        carregarFormulario();
    }

    @Override
    public void novo() {
        atual = null;
        carregando = true;
        tabela.clearSelection();
        carregando = false;
        carregarFormulario();
        txtNome.requestFocusInWindow();
    }

    private void listar() {
        carregando = true;
        listados = sistema.getServicos();
        tabela.limpar();
        for (Servico s : listados) {
            tabela.adicionarLinha(s.getNome(), s.getDescricao() == null ? "" : s.getDescricao(),
                    Formatos.moeda(s.getPreco()), s.getDuracaoMinutos() + " min");
        }
        if (atual != null) {
            int i = listados.indexOf(atual);
            tabela.selecionarLinha(i);
            atual = i >= 0 ? listados.get(i) : atual;
        }
        carregando = false;
    }

    private void carregarFormulario() {
        limparErros();
        aviso.ocultar();
        lblForm.setText(atual == null ? "Novo serviço" : "Editar serviço");
        txtNome.setText(atual == null ? "" : atual.getNome());
        txtDescricao.setText(atual == null || atual.getDescricao() == null ? "" : atual.getDescricao());
        txtPreco.setText(atual == null ? "" : Formatos.decimal(atual.getPreco()));
        txtDuracao.setText(atual == null ? "" : String.valueOf(atual.getDuracaoMinutos()));
        btnExcluir.setEnabled(atual != null);
    }

    private void limparErros() {
        for (JComponent c : new JComponent[] {txtNome, txtDescricao, txtPreco, txtDuracao}) {
            Bordas.marcarErro(c, false);
        }
    }

    private void salvar() {
        limparErros();
        aviso.ocultar();
        try {
            double preco = Formatos.lerPreco(txtPreco.getText(), "preco");
            int duracao = Formatos.lerInteiro(txtDuracao.getText(), "duracao", "a duração em minutos");
            if (atual == null) {
                atual = sistema.cadastrarServico(txtNome.getText(), txtDescricao.getText(), preco, duracao);
            } else {
                sistema.atualizarServico(atual, txtNome.getText(), txtDescricao.getText(), preco, duracao);
            }
            listar();
            carregarFormulario();
            aviso.sucesso("Serviço salvo com sucesso.");
        } catch (RegraDeNegocioException ex) {
            aviso.erro(ex.getMessage());
            CampoTexto campo = "nome".equals(ex.getCampo()) ? txtNome : "preco".equals(ex.getCampo()) ? txtPreco
                    : "duracao".equals(ex.getCampo()) ? txtDuracao : null;
            if (campo != null) {
                campo.setErro(true);
                campo.requestFocusInWindow();
            }
        }
    }

    private void excluir() {
        if (atual == null) {
            return;
        }
        if (!Dialogos.confirmar(this, "Excluir serviço", "Excluir o serviço \"" + atual.getNome() + "\"? Esta ação não pode ser desfeita.",
                "Excluir", "Voltar")) {
            return;
        }
        try {
            sistema.excluirServico(atual);
            atual = null;
            listar();
            carregarFormulario();
            aviso.sucesso("Serviço excluído.");
        } catch (RegraDeNegocioException ex) {
            aviso.erro(ex.getMessage());
        }
    }
}
