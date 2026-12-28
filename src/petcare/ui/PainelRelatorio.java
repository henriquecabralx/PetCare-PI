package petcare.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import petcare.model.Agendamento;
import petcare.model.RegraDeNegocioException;
import petcare.service.Sistema;

/**
 * Relatório de faturamento por período (RF08), com exportação para CSV.
 */
public class PainelRelatorio extends JPanel implements Tela {

    private final Sistema sistema;
    private List<Agendamento> resultado = new ArrayList<>();
    private boolean gerouAlgumaVez;
    private LocalDate inicioGerado;
    private LocalDate fimGerado;

    private final CampoTexto txtInicio = new CampoTexto("dd/mm/aaaa");
    private final CampoTexto txtFim = new CampoTexto("dd/mm/aaaa");
    private final JLabel valTotal = new JLabel();
    private final JLabel valQuantidade = new JLabel();
    private final JLabel valMedia = new JLabel();
    private final Tabela tabela = new Tabela(new String[] {"Data", "Pet", "Tutor", "Serviço", "Valor"},
            new int[] {130, 150, 200, 190, 120}, "Atendimentos concluídos no período");
    private final Ui.Aviso aviso = new Ui.Aviso();
    private final Botao btnExportar = new Botao("Exportar (CSV)", Botao.Tipo.SECUNDARIO);

    public PainelRelatorio(Sistema sistema) {
        this.sistema = sistema;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        Mascara.data(txtInicio);
        Mascara.data(txtFim);
        txtInicio.comNomeAcessivel("Data inicial do período");
        txtFim.comNomeAcessivel("Data final do período");

        Botao gerar = new Botao("Gerar relatório", Botao.Tipo.PRIMARIO);
        gerar.setMnemonic(KeyEvent.VK_G);
        btnExportar.setMnemonic(KeyEvent.VK_E);
        gerar.addActionListener(e -> gerar());
        btnExportar.addActionListener(e -> exportar());
        txtInicio.addActionListener(e -> gerar());
        txtFim.addActionListener(e -> gerar());

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        filtros.setOpaque(false);
        txtInicio.setPreferredSize(new Dimension(170, 38));
        txtFim.setPreferredSize(new Dimension(170, 38));
        filtros.add(Ui.bloco("Data inicial", txtInicio));
        filtros.add(Ui.bloco("Data final", txtFim));
        JPanel botaoGerar = new JPanel(new BorderLayout());
        botaoGerar.setOpaque(false);
        botaoGerar.add(gerar, BorderLayout.SOUTH);
        filtros.add(botaoGerar);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(filtros, BorderLayout.WEST);
        JPanel botaoExportar = new JPanel(new BorderLayout());
        botaoExportar.setOpaque(false);
        botaoExportar.add(btnExportar, BorderLayout.SOUTH);
        topo.add(botaoExportar, BorderLayout.EAST);

        JPanel cartoes = new JPanel(new GridLayout(1, 3, 16, 0));
        cartoes.setOpaque(false);
        cartoes.add(cartao("Total faturado no período", valTotal));
        cartoes.add(cartao("Atendimentos concluídos", valQuantidade));
        cartoes.add(cartao("Valor médio por atendimento", valMedia));
        cartoes.setPreferredSize(new Dimension(10, 80));

        JPanel norte = new JPanel();
        norte.setOpaque(false);
        norte.setLayout(new BoxLayout(norte, BoxLayout.Y_AXIS));
        topo.setAlignmentX(Component.LEFT_ALIGNMENT);
        aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        norte.add(topo);
        norte.add(Box.createVerticalStrut(8));
        norte.add(aviso);
        norte.add(Box.createVerticalStrut(8));
        norte.add(cartoes);
        add(norte, BorderLayout.NORTH);
        add(tabela.comRolagem(), BorderLayout.CENTER);
    }

    private JPanel cartao(String titulo, JLabel valor) {
        Ui.Cartao c = new Ui.Cartao();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        JLabel t = new JLabel(titulo);
        t.setFont(Tema.fonte(Font.PLAIN, 13));
        t.setForeground(Tema.TEXTO_SEC);
        valor.setFont(Tema.fonte(Font.BOLD, 26));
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
        return "Relatório de Faturamento";
    }

    @Override
    public void aoExibir() {
        if (!gerouAlgumaVez) {
            LocalDate hoje = LocalDate.now();
            txtInicio.setText(Formatos.data(hoje.withDayOfMonth(1)));
            txtFim.setText(Formatos.data(hoje));
        }
        gerar();
    }

    private void gerar() {
        Bordas.marcarErro(txtInicio, false);
        Bordas.marcarErro(txtFim, false);
        aviso.ocultar();
        try {
            LocalDate ini = Formatos.lerData(txtInicio.getText(), "inicio");
            LocalDate fim = Formatos.lerData(txtFim.getText(), "fim");
            if (ini == null) {
                throw new RegraDeNegocioException("Informe a data inicial.", "inicio");
            }
            if (fim == null) {
                throw new RegraDeNegocioException("Informe a data final.", "fim");
            }
            if (fim.isBefore(ini)) {
                throw new RegraDeNegocioException("A data final não pode ser anterior à data inicial.", "fim");
            }
            resultado = sistema.getAgenda().concluidosNoPeriodo(ini, fim);
            inicioGerado = ini;
            fimGerado = fim;
            gerouAlgumaVez = true;
            tabela.limpar();
            double total = 0;
            for (Agendamento a : resultado) {
                total += a.getValorCobrado();
                tabela.adicionarLinha(Formatos.data(a.getDataHora().toLocalDate()), a.getPet().getNome(), a.getTutor().getNome(),
                        a.getServico().getNome(), Formatos.moeda(a.getValorCobrado()));
            }
            valTotal.setText(Formatos.moeda(total));
            valQuantidade.setText(String.valueOf(resultado.size()));
            valMedia.setText(Formatos.moeda(resultado.isEmpty() ? 0 : total / resultado.size()));
            btnExportar.setEnabled(!resultado.isEmpty());
            if (resultado.isEmpty()) {
                aviso.erro("Nenhum atendimento concluído entre " + Formatos.data(ini) + " e " + Formatos.data(fim) + ".");
            }
        } catch (RegraDeNegocioException ex) {
            aviso.erro(ex.getMessage());
            CampoTexto campo = "inicio".equals(ex.getCampo()) ? txtInicio : txtFim;
            campo.setErro(true);
            campo.requestFocusInWindow();
        }
    }

    private void exportar() {
        if (resultado.isEmpty()) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exportar relatório");
        fc.setFileFilter(new FileNameExtensionFilter("Planilha CSV (*.csv)", "csv"));
        fc.setSelectedFile(new File("faturamento_" + inicioGerado + "_a_" + fimGerado + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arquivo = fc.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".csv")) {
            arquivo = new File(arquivo.getPath() + ".csv");
        }
        if (arquivo.exists() && !Dialogos.confirmar(this, "Substituir arquivo", "O arquivo " + arquivo.getName() + " já existe. Substituir?", "Substituir", "Voltar")) {
            return;
        }
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(Files.newOutputStream(arquivo.toPath()), StandardCharsets.UTF_8))) {
            w.print('\uFEFF'); // para o Excel reconhecer os acentos
            w.print("Data;Pet;Tutor;Serviço;Valor (R$)\r\n");
            double total = 0;
            for (Agendamento a : resultado) {
                total += a.getValorCobrado();
                w.print(Formatos.data(a.getDataHora().toLocalDate()) + ";" + a.getPet().getNome() + ";" + a.getTutor().getNome() + ";"
                        + a.getServico().getNome() + ";" + Formatos.decimal(a.getValorCobrado()) + "\r\n");
            }
            w.print(";;;Total;" + Formatos.decimal(total) + "\r\n");
            aviso.sucesso("Relatório exportado para " + arquivo.getName() + ".");
        } catch (IOException ex) {
            aviso.erro("Não foi possível gravar o arquivo: " + ex.getMessage());
        }
    }
}
