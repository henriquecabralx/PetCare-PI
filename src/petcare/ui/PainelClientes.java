package petcare.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import petcare.model.Cliente;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;
import petcare.service.Sistema;

/**
 * Clientes e Pets (RF01, RF02, RF07): busca e lista de clientes à esquerda;
 * dados do cliente e lista de pets à direita.
 */
public class PainelClientes extends JPanel implements Tela {

    private final Sistema sistema;
    private Cliente atual; // null = cadastrando um novo cliente
    private List<Cliente> listados = new ArrayList<>();
    private List<Pet> petsListados = new ArrayList<>();
    private boolean carregando;

    private final CampoTexto txtBusca = new CampoTexto("Digite para buscar…");
    private final Tabela tabClientes = new Tabela(new String[] {"Nome", "CPF"}, new int[] {232, 180}, "Lista de clientes");
    private final JLabel lblForm = Ui.titulo("Novo cliente");
    private final CampoTexto txtNome = new CampoTexto();
    private final CampoTexto txtCpf = new CampoTexto("000.000.000-00");
    private final CampoTexto txtTelefone = new CampoTexto("(00) 00000-0000");
    private final CampoTexto txtEmail = new CampoTexto("nome@email.com");
    private final Tabela tabPets = new Tabela(new String[] {"Nome", "Espécie", "Raça", "Nascimento"},
            new int[] {110, 100, 160, 110}, "Pets do cliente");
    private final Ui.Aviso aviso = new Ui.Aviso();
    private final Botao btnSalvar = new Botao("Salvar", Botao.Tipo.PRIMARIO);
    private final Botao btnCancelar = new Botao("Cancelar", Botao.Tipo.SECUNDARIO);
    private final Botao btnExcluir = new Botao("Excluir", Botao.Tipo.PERIGO);
    private final Botao btnAddPet = new Botao("+ Adicionar pet", Botao.Tipo.SECUNDARIO);
    private final Botao btnEditPet = new Botao("Alterar pet", Botao.Tipo.SECUNDARIO);
    private final Botao btnRemPet = new Botao("Remover pet", Botao.Tipo.SECUNDARIO);

    public PainelClientes(Sistema sistema) {
        this.sistema = sistema;
        setOpaque(false);
        setLayout(new BorderLayout(24, 0));
        add(montarEsquerda(), BorderLayout.WEST);
        add(montarDireita(), BorderLayout.CENTER);

        Mascara.cpf(txtCpf);
        Mascara.telefone(txtTelefone);
        txtNome.comNomeAcessivel("Nome completo");
        txtCpf.comNomeAcessivel("CPF");
        txtTelefone.comNomeAcessivel("Telefone");
        txtEmail.comNomeAcessivel("E-mail");
        txtBusca.comNomeAcessivel("Buscar cliente por nome ou CPF");
        configurarEventos();
    }

    private JComponent montarEsquerda() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(412, 10));

        Botao buscar = new Botao("Buscar", Botao.Tipo.SECUNDARIO);
        buscar.setMnemonic(KeyEvent.VK_B);
        buscar.addActionListener(e -> { listar(); tabClientes.requestFocusInWindow(); });
        txtBusca.addActionListener(e -> buscar.doClick());
        JPanel linhaBusca = new JPanel(new BorderLayout(10, 0));
        linhaBusca.setOpaque(false);
        linhaBusca.add(Ui.bloco("Buscar cliente (nome ou CPF)", txtBusca), BorderLayout.CENTER);
        JPanel botaoBusca = new JPanel(new BorderLayout());
        botaoBusca.setOpaque(false);
        botaoBusca.add(buscar, BorderLayout.SOUTH);
        linhaBusca.add(botaoBusca, BorderLayout.EAST);
        linhaBusca.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaBusca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        p.add(linhaBusca);
        p.add(Box.createVerticalStrut(10));

        Botao novo = new Botao("+ Novo cliente (Ctrl+N)", Botao.Tipo.PRIMARIO);
        novo.addActionListener(e -> novo());
        novo.setAlignmentX(Component.LEFT_ALIGNMENT);
        novo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        p.add(novo);
        p.add(Box.createVerticalStrut(10));
        tabClientes.comRolagem().setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(tabClientes.comRolagem());
        return p;
    }

    private JComponent montarDireita() {
        Ui.Cartao c = new Ui.Cartao();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        lblForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(lblForm);
        c.add(Box.createVerticalStrut(14));

        JPanel grade = new JPanel(new GridLayout(2, 2, 18, 12));
        grade.setOpaque(false);
        grade.add(Ui.bloco("Nome completo *", txtNome));
        grade.add(Ui.bloco("CPF *", txtCpf));
        grade.add(Ui.bloco("Telefone", txtTelefone));
        grade.add(Ui.bloco("E-mail", txtEmail));
        grade.setAlignmentX(Component.LEFT_ALIGNMENT);
        grade.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        c.add(grade);
        c.add(Box.createVerticalStrut(10));
        c.add(aviso);
        c.add(Box.createVerticalStrut(8));

        JPanel cabPets = new JPanel(new BorderLayout());
        cabPets.setOpaque(false);
        cabPets.add(Ui.titulo("Pets do cliente"), BorderLayout.WEST);
        JPanel botoesPets = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoesPets.setOpaque(false);
        botoesPets.add(btnEditPet);
        botoesPets.add(btnRemPet);
        botoesPets.add(btnAddPet);
        cabPets.add(botoesPets, BorderLayout.EAST);
        cabPets.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabPets.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        c.add(cabPets);
        c.add(Box.createVerticalStrut(4));
        tabPets.comRolagem().setAlignmentX(Component.LEFT_ALIGNMENT);
        tabPets.comRolagem().setPreferredSize(new Dimension(400, 180));
        tabPets.comRolagem().setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        c.add(tabPets.comRolagem());
        c.add(Box.createVerticalGlue());
        JLabel nota = Ui.auxiliar("* campos obrigatórios");
        nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(nota);
        c.add(Box.createVerticalStrut(8));

        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        JPanel esq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        esq.setOpaque(false);
        esq.add(btnSalvar);
        esq.add(btnCancelar);
        acoes.add(esq, BorderLayout.WEST);
        acoes.add(btnExcluir, BorderLayout.EAST);
        acoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        acoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        c.add(acoes);
        return c;
    }

    private void configurarEventos() {
        btnSalvar.setMnemonic(KeyEvent.VK_S);
        btnCancelar.setMnemonic(KeyEvent.VK_C);
        btnExcluir.setMnemonic(KeyEvent.VK_X);
        btnAddPet.setMnemonic(KeyEvent.VK_P);
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> carregarFormulario());
        btnExcluir.addActionListener(e -> excluir());
        btnAddPet.addActionListener(e -> adicionarPet());
        btnEditPet.addActionListener(e -> alterarPet());
        btnRemPet.addActionListener(e -> removerPet());
        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { listar(); }
            @Override public void removeUpdate(DocumentEvent e) { listar(); }
            @Override public void changedUpdate(DocumentEvent e) { listar(); }
        });
        tabClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!carregando && !e.getValueIsAdjusting()) {
                int r = tabClientes.getSelectedRow();
                if (r >= 0 && r < listados.size()) {
                    atual = listados.get(r);
                    carregarFormulario();
                }
            }
        });
        tabPets.getSelectionModel().addListSelectionListener(e -> atualizarBotoesPets());
        tabPets.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) alterarPet(); }
        });
    }

    @Override
    public String getTitulo() {
        return "Clientes e Pets";
    }

    @Override
    public void aoExibir() {
        listar();
        if (atual == null && !listados.isEmpty()) {
            tabClientes.selecionarLinha(0);
        }
        carregarFormulario();
    }

    @Override
    public void novo() {
        atual = null;
        carregando = true;
        tabClientes.clearSelection();
        carregando = false;
        carregarFormulario();
        txtNome.requestFocusInWindow();
    }

    private void listar() {
        carregando = true;
        listados = sistema.buscarClientes(txtBusca.getText());
        tabClientes.limpar();
        for (Cliente c : listados) {
            tabClientes.adicionarLinha(c.getNome(), c.getCpf());
        }
        if (atual != null) {
            int i = listados.indexOf(atual);
            tabClientes.selecionarLinha(i);
            atual = i >= 0 ? listados.get(i) : atual;
        }
        carregando = false;
    }

    private void carregarFormulario() {
        limparErros();
        aviso.ocultar();
        lblForm.setText(atual == null ? "Novo cliente" : "Dados do cliente");
        txtNome.setText(atual == null ? "" : atual.getNome());
        txtCpf.setText(atual == null ? "" : atual.getCpf());
        txtTelefone.setText(atual == null || atual.getTelefone() == null ? "" : atual.getTelefone());
        txtEmail.setText(atual == null || atual.getEmail() == null ? "" : atual.getEmail());
        btnExcluir.setEnabled(atual != null);
        btnAddPet.setEnabled(atual != null);
        listarPets();
    }

    private void listarPets() {
        petsListados = atual == null ? new ArrayList<>() : new ArrayList<>(atual.getPets());
        tabPets.limpar();
        for (Pet p : petsListados) {
            tabPets.adicionarLinha(p.getNome(), p.getEspecie(), p.getRaca() == null ? "" : p.getRaca(), Formatos.data(p.getDataNascimento()));
        }
        atualizarBotoesPets();
    }

    private void atualizarBotoesPets() {
        boolean tem = tabPets.getSelectedRow() >= 0;
        btnEditPet.setEnabled(tem);
        btnRemPet.setEnabled(tem);
    }

    private void limparErros() {
        for (JComponent c : new JComponent[] {txtNome, txtCpf, txtTelefone, txtEmail}) {
            Bordas.marcarErro(c, false);
        }
    }

    private void salvar() {
        limparErros();
        aviso.ocultar();
        try {
            if (atual == null) {
                atual = sistema.cadastrarCliente(txtNome.getText(), txtCpf.getText(), txtTelefone.getText(), txtEmail.getText());
            } else {
                sistema.atualizarCliente(atual, txtNome.getText(), txtCpf.getText(), txtTelefone.getText(), txtEmail.getText());
            }
            listar();
            carregarFormulario();
            aviso.sucesso("Cliente salvo com sucesso. Agora você pode adicionar os pets dele.");
        } catch (RegraDeNegocioException ex) {
            aviso.erro(ex.getMessage());
            CampoTexto campo = "nome".equals(ex.getCampo()) ? txtNome : "cpf".equals(ex.getCampo()) ? txtCpf
                    : "telefone".equals(ex.getCampo()) ? txtTelefone : "email".equals(ex.getCampo()) ? txtEmail : null;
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
        String detalhe = atual.getPets().isEmpty() ? "" : " e " + atual.getPets().size() + " pet(s)";
        if (!Dialogos.confirmar(this, "Excluir cliente", "Excluir " + atual.getNome() + detalhe + "? Esta ação não pode ser desfeita.",
                "Excluir", "Voltar")) {
            return;
        }
        try {
            sistema.excluirCliente(atual);
            atual = null;
            listar();
            carregarFormulario();
            aviso.sucesso("Cliente excluído.");
        } catch (RegraDeNegocioException ex) {
            aviso.erro(ex.getMessage());
        }
    }

    private void adicionarPet() {
        if (atual == null) {
            aviso.erro("Salve o cliente antes de adicionar pets.");
            return;
        }
        DialogoPet d = new DialogoPet(SwingUtilities.getWindowAncestor(this), null,
                (nome, especie, raca, nasc) -> sistema.adicionarPet(atual, nome, especie, raca, nasc));
        d.setVisible(true);
        if (d.foiSalvo()) {
            listarPets();
            tabPets.selecionarLinha(petsListados.size() - 1);
            aviso.sucesso("Pet cadastrado.");
        }
    }

    private void alterarPet() {
        int r = tabPets.getSelectedRow();
        if (r < 0 || r >= petsListados.size()) {
            return;
        }
        Pet pet = petsListados.get(r);
        DialogoPet d = new DialogoPet(SwingUtilities.getWindowAncestor(this), pet,
                (nome, especie, raca, nasc) -> sistema.atualizarPet(pet, nome, especie, raca, nasc));
        d.setVisible(true);
        if (d.foiSalvo()) {
            listarPets();
            tabPets.selecionarLinha(r);
            aviso.sucesso("Pet atualizado.");
        }
    }

    private void removerPet() {
        int r = tabPets.getSelectedRow();
        if (r < 0 || r >= petsListados.size()) {
            return;
        }
        Pet pet = petsListados.get(r);
        if (!Dialogos.confirmar(this, "Remover pet", "Remover o pet " + pet.getNome() + "? Esta ação não pode ser desfeita.", "Remover", "Voltar")) {
            return;
        }
        try {
            sistema.removerPet(pet);
            listarPets();
            aviso.sucesso("Pet removido.");
        } catch (RegraDeNegocioException ex) {
            aviso.erro(ex.getMessage());
        }
    }
}
