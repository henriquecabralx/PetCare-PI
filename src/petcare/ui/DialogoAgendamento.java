package petcare.ui;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import petcare.model.Agendamento;
import petcare.model.Cliente;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;
import petcare.model.Servico;
import petcare.service.Sistema;

/**
 * Diálogo "Novo agendamento" (RF04). A lista de pets mostra só os pets do cliente escolhido
 * e o valor aparece sozinho ao escolher o serviço. As regras RN03 e RN06 são mostradas dentro do
 * próprio diálogo, junto ao campo com problema.
 */
public class DialogoAgendamento extends DialogoBase {

    private final Sistema sistema;
    private final JComboBox<Cliente> cbCliente;
    private final JComboBox<Pet> cbPet;
    private final JComboBox<Servico> cbServico;
    private final CampoTexto txtData = new CampoTexto("dd/mm/aaaa");
    private final CampoTexto txtHora = new CampoTexto("hh:mm");
    private final CampoTexto txtValor = new CampoTexto();
    private final Ui.Aviso aviso = new Ui.Aviso();
    private Agendamento resultado;

    public DialogoAgendamento(Window dono, Sistema sistema, LocalDate diaInicial) {
        super(dono, "Novo agendamento", 560, 690);
        this.sistema = sistema;

        cbCliente = Ui.combo(sistema.getClientes(), Cliente::getNome, "Cliente");
        cbPet = Ui.combo(new ArrayList<Pet>(), p -> p.getNome() + " (" + p.getEspecie() + (p.getRaca() == null ? "" : ", " + p.getRaca()) + ")", "Pet");
        cbServico = Ui.combo(sistema.getServicos(), s -> s.getNome() + " – " + s.getDuracaoMinutos() + " min", "Serviço");

        Mascara.data(txtData);
        Mascara.hora(txtHora);
        txtData.setText(Formatos.data(diaInicial));
        txtData.comNomeAcessivel("Data do atendimento");
        txtHora.comNomeAcessivel("Hora do atendimento");
        txtValor.setEditable(false);
        txtValor.setFocusable(false);
        txtValor.comNomeAcessivel("Valor do serviço, preenchido automaticamente");

        cbCliente.addActionListener(e -> aoEscolherCliente());
        cbServico.addActionListener(e -> aoEscolherServico());

        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        corpo.add(Ui.bloco("Cliente *", cbCliente));
        corpo.add(Box.createVerticalStrut(14));
        corpo.add(Ui.bloco("Pet *", cbPet));
        corpo.add(Box.createVerticalStrut(14));
        corpo.add(Ui.bloco("Serviço *", cbServico));
        corpo.add(Box.createVerticalStrut(14));

        JPanel linha = new JPanel(new java.awt.GridLayout(1, 2, 18, 0));
        linha.setOpaque(false);
        linha.add(Ui.bloco("Data *", txtData));
        linha.add(Ui.bloco("Hora *", txtHora));
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        linha.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 64));
        corpo.add(linha);
        corpo.add(Box.createVerticalStrut(12));
        corpo.add(aviso);
        corpo.add(Box.createVerticalStrut(12));

        JPanel valor = new JPanel(new java.awt.BorderLayout(14, 0));
        valor.setOpaque(false);
        valor.add(Ui.bloco("Valor (R$)", txtValor), java.awt.BorderLayout.WEST);
        valor.add(Ui.auxiliar("Valor definido pelo serviço"), java.awt.BorderLayout.CENTER);
        valor.setAlignmentX(Component.LEFT_ALIGNMENT);
        valor.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 66));
        txtValor.setPreferredSize(new java.awt.Dimension(200, 38));
        corpo.add(valor);
        corpo.add(Box.createVerticalGlue());

        Botao cancelar = new Botao("Cancelar", Botao.Tipo.SECUNDARIO);
        Botao agendar = new Botao("Agendar", Botao.Tipo.PRIMARIO);
        cancelar.setMnemonic(KeyEvent.VK_C);
        agendar.setMnemonic(KeyEvent.VK_A);
        cancelar.addActionListener(e -> dispose());
        agendar.addActionListener(e -> agendar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(agendar);
        botoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        corpo.add(botoes);
        getRootPane().setDefaultButton(agendar);

        if (sistema.getClientes().isEmpty()) {
            aviso.erro("Não há clientes cadastrados. Cadastre um cliente e um pet antes de agendar.");
        }
    }

    /** Pet escolhido na tela anterior pode ser pré-selecionado. */
    public Agendamento getResultado() {
        return resultado;
    }

    private void aoEscolherCliente() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        List<Pet> pets = c == null ? new ArrayList<>() : c.getPets();
        cbPet.setModel(new DefaultComboBoxModel<>(new java.util.Vector<>(pets)));
        cbPet.setSelectedIndex(pets.size() == 1 ? 0 : -1);
        limparErros();
        if (c != null && pets.isEmpty()) {
            aviso.erro("Este cliente ainda não tem pets cadastrados. Cadastre o pet na tela Clientes e Pets.");
            Bordas.marcarErro(cbCliente, true);
        }
    }

    private void aoEscolherServico() {
        Servico s = (Servico) cbServico.getSelectedItem();
        txtValor.setText(s == null ? "" : Formatos.decimal(s.getPreco()));
    }

    private void limparErros() {
        aviso.ocultar();
        for (JComponent c : new JComponent[] {cbCliente, cbPet, cbServico, txtData, txtHora}) {
            Bordas.marcarErro(c, false);
        }
    }

    private void agendar() {
        limparErros();
        try {
            Cliente cliente = (Cliente) cbCliente.getSelectedItem();
            if (cliente == null) {
                throw new RegraDeNegocioException("Escolha o cliente.", "cliente");
            }
            Pet pet = (Pet) cbPet.getSelectedItem();
            if (pet == null) {
                throw new RegraDeNegocioException(cliente.getPets().isEmpty()
                        ? "Este cliente ainda não tem pets cadastrados. Cadastre o pet na tela Clientes e Pets."
                        : "Escolha o pet que será atendido.", "pet");
            }
            Servico servico = (Servico) cbServico.getSelectedItem();
            if (servico == null) {
                throw new RegraDeNegocioException("Escolha o serviço.", "servico");
            }
            LocalDate data = Formatos.lerData(txtData.getText(), "data");
            if (data == null) {
                throw new RegraDeNegocioException("Informe a data do atendimento.", "data");
            }
            LocalTime hora = Formatos.lerHora(txtHora.getText(), "hora");
            if (hora == null) {
                throw new RegraDeNegocioException("Informe a hora do atendimento.", "hora");
            }
            resultado = sistema.getAgenda().agendar(pet, servico, LocalDateTime.of(data, hora));
            dispose();
        } catch (RegraDeNegocioException ex) {
            aviso.erro(ex.getMessage());
            JComponent campo = campoDe(ex.getCampo());
            if (campo != null) {
                Bordas.marcarErro(campo, true);
                campo.requestFocusInWindow();
            }
        }
    }

    private JComponent campoDe(String nome) {
        if (nome == null) {
            return null;
        }
        switch (nome) {
            case "cliente": return cbCliente;
            case "pet": return cbPet;
            case "servico": return cbServico;
            case "data": return txtData;
            case "hora": return txtHora;
            default: return null;
        }
    }
}
