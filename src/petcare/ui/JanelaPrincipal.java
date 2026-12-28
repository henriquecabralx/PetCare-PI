package petcare.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import petcare.service.Sistema;

/**
 * Janela principal: barra de menus, menu lateral, área de conteúdo com troca de telas
 * (CardLayout) e barra de status, como no projeto de interfaces da Etapa 2.
 */
public class JanelaPrincipal extends JFrame {

    private static final String AGENDA = "agenda";
    private static final String CLIENTES = "clientes";
    private static final String SERVICOS = "servicos";
    private static final String RELATORIOS = "relatorios";

    private final Sistema sistema;
    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);
    private final JLabel lblTitulo = new JLabel();
    private final Map<String, Tela> telas = new LinkedHashMap<>();
    private final Map<String, ItemMenu> itens = new LinkedHashMap<>();
    private String telaAtual;

    public JanelaPrincipal(Sistema sistema) {
        super("PetCare – Gestão para Pet Shop");
        this.sistema = sistema;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { sair(); }
        });
        setMinimumSize(new Dimension(1100, 700));
        setPreferredSize(new Dimension(1280, 800));
        getContentPane().setBackground(Tema.FUNDO);
        setLayout(new BorderLayout());

        telas.put(AGENDA, new PainelAgenda(sistema));
        telas.put(CLIENTES, new PainelClientes(sistema));
        telas.put(SERVICOS, new PainelServicos(sistema));
        telas.put(RELATORIOS, new PainelRelatorio(sistema));
        for (Map.Entry<String, Tela> e : telas.entrySet()) {
            conteudo.add((Component) e.getValue(), e.getKey());
        }
        conteudo.setOpaque(false);

        setJMenuBar(criarMenu());
        add(criarMenuLateral(), BorderLayout.WEST);
        add(criarCentro(), BorderLayout.CENTER);
        add(criarBarraStatus(), BorderLayout.SOUTH);
        registrarAtalhos();

        pack();
        setLocationRelativeTo(null);
        navegar(AGENDA);
    }

    // ------------------------------------------------------------- construção

    private JMenuBar criarMenu() {
        JMenuBar barra = new JMenuBar();
        barra.setBackground(Tema.SUPERFICIE);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GRADE));

        JMenu arquivo = new JMenu("Arquivo");
        arquivo.setMnemonic(KeyEvent.VK_O);
        JMenuItem sair = new JMenuItem("Sair");
        sair.setMnemonic(KeyEvent.VK_S);
        sair.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        sair.addActionListener(e -> sair());
        arquivo.add(sair);

        JMenu editar = new JMenu("Editar");
        editar.setMnemonic(KeyEvent.VK_D);
        JMenuItem novo = new JMenuItem("Novo registro");
        novo.setMnemonic(KeyEvent.VK_N);
        novo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        novo.addActionListener(e -> telas.get(telaAtual).novo());
        editar.add(novo);

        JMenu exibir = new JMenu("Exibir");
        exibir.setMnemonic(KeyEvent.VK_X);
        exibir.add(itemDeTela("Agenda (Alt+A)", AGENDA, KeyEvent.VK_A));
        exibir.add(itemDeTela("Clientes e Pets (Alt+C)", CLIENTES, KeyEvent.VK_C));
        exibir.add(itemDeTela("Serviços (Alt+S)", SERVICOS, KeyEvent.VK_S));
        exibir.add(itemDeTela("Relatórios (Alt+R)", RELATORIOS, KeyEvent.VK_R));

        JMenu ajuda = new JMenu("Ajuda");
        ajuda.setMnemonic(KeyEvent.VK_J);
        JMenuItem atalhos = new JMenuItem("Atalhos de teclado");
        atalhos.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        atalhos.addActionListener(e -> mostrarAtalhos());
        JMenuItem sobre = new JMenuItem("Sobre o PetCare");
        sobre.addActionListener(e -> Dialogos.info(this, "Sobre o PetCare",
                "PetCare – Gestão para Pet Shop\nProjeto Integrador – Etapa 3\n\nNesta versão os dados ficam em memória e são\nperdidos ao fechar o programa. A ligação com o\nbanco MySQL será feita na próxima etapa."));
        ajuda.add(atalhos);
        ajuda.add(sobre);

        barra.add(arquivo);
        barra.add(editar);
        barra.add(exibir);
        barra.add(ajuda);
        return barra;
    }

    private JMenuItem itemDeTela(String texto, String tela, int mnemonico) {
        JMenuItem i = new JMenuItem(texto);
        i.addActionListener(e -> navegar(tela));
        return i;
    }

    private JComponent criarMenuLateral() {
        JPanel lateral = new JPanel();
        lateral.setBackground(Tema.MENU);
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBorder(BorderFactory.createEmptyBorder(24, 10, 16, 10));
        lateral.setPreferredSize(new Dimension(230, 10));
        String[][] def = {{AGENDA, "Agenda", "Alt+A"}, {CLIENTES, "Clientes e Pets", "Alt+C"},
                          {SERVICOS, "Serviços", "Alt+S"}, {RELATORIOS, "Relatórios", "Alt+R"}};
        for (String[] d : def) {
            ItemMenu item = new ItemMenu(d[1], d[2]);
            item.addActionListener(e -> navegar(d[0]));
            itens.put(d[0], item);
            lateral.add(item);
            lateral.add(Box.createVerticalStrut(10));
        }
        lateral.add(Box.createVerticalGlue());
        JLabel usuario = new JLabel("Usuário: Atendente");
        usuario.setFont(Tema.fonte(Font.PLAIN, 12));
        usuario.setForeground(Color.WHITE);
        usuario.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        lateral.add(usuario);
        return lateral;
    }

    private JComponent criarCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setBackground(Tema.FUNDO);
        centro.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 26));
        lblTitulo.setForeground(Tema.PRIMARIA);
        lblTitulo.getAccessibleContext().setAccessibleName("Título da tela");
        JPanel cabecalho = new JPanel(new BorderLayout(0, 8));
        cabecalho.setOpaque(false);
        cabecalho.add(lblTitulo, BorderLayout.NORTH);
        JPanel linha = new JPanel();
        linha.setBackground(Tema.GRADE);
        linha.setPreferredSize(new Dimension(10, 2));
        cabecalho.add(linha, BorderLayout.SOUTH);
        centro.add(cabecalho, BorderLayout.NORTH);
        centro.add(conteudo, BorderLayout.CENTER);
        return centro;
    }

    private JComponent criarBarraStatus() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.SUPERFICIE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GRADE), BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        JLabel esq = Ui.auxiliar("F1 Ajuda   |   Ctrl+N Novo   |   Tab/Shift+Tab navega   |   Esc fecha");
        JLabel dir = Ui.auxiliar("Dados simulados em memória (sem banco de dados) ●");
        barra.add(esq, BorderLayout.WEST);
        barra.add(dir, BorderLayout.EAST);
        return barra;
    }

    private void registrarAtalhos() {
        JComponent raiz = getRootPane();
        ligar(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.ALT_DOWN_MASK), "irAgenda", () -> navegar(AGENDA));
        ligar(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.ALT_DOWN_MASK), "irClientes", () -> navegar(CLIENTES));
        ligar(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.ALT_DOWN_MASK), "irServicos", () -> navegar(SERVICOS));
        ligar(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.ALT_DOWN_MASK), "irRelatorios", () -> navegar(RELATORIOS));
        ligar(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "novo", () -> telas.get(telaAtual).novo());
        ligar(raiz, KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "ajuda", this::mostrarAtalhos);
    }

    private static void ligar(JComponent raiz, KeyStroke tecla, String nome, Runnable acao) {
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, nome);
        raiz.getActionMap().put(nome, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { acao.run(); }
        });
    }

    // --------------------------------------------------------------- navegação

    /** Mostra a tela pedida, recarrega seus dados e marca o item do menu lateral. */
    public void navegar(String nome) {
        telaAtual = nome;
        Tela tela = telas.get(nome);
        cartas.show(conteudo, nome);
        lblTitulo.setText(tela.getTitulo());
        for (Map.Entry<String, ItemMenu> e : itens.entrySet()) {
            e.getValue().setAtivo(e.getKey().equals(nome));
        }
        tela.aoExibir();
    }

    private void mostrarAtalhos() {
        Dialogos.info(this, "Atalhos de teclado",
                "Alt+A  Agenda\nAlt+C  Clientes e Pets\nAlt+S  Serviços\nAlt+R  Relatórios\n\n"
                + "Ctrl+N  Novo registro da tela atual\nEnter  Abre os detalhes / confirma\nEsc  Fecha a janela de diálogo\n"
                + "Tab e Shift+Tab  Passam de campo em campo\nCtrl+Q  Sair");
    }

    private void sair() {
        if (Dialogos.confirmar(this, "Sair do PetCare",
                "Sair do PetCare? Nesta versão os dados ficam só na memória e serão perdidos.", "Sair", "Voltar")) {
            dispose();
            System.exit(0);
        }
    }
}
