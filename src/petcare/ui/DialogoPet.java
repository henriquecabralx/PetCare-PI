package petcare.ui;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;

/**
 * Diálogo para cadastrar ou alterar um pet (RF02). Quem abre o diálogo informa o que fazer
 * ao salvar; se a regra de negócio recusar os dados, o erro aparece dentro do próprio diálogo.
 */
public class DialogoPet extends DialogoBase {

    /** Recebe os dados digitados e grava; deve lançar RegraDeNegocioException se algo estiver errado. */
    public interface Gravador {
        void gravar(String nome, String especie, String raca, LocalDate nascimento);
    }

    private final CampoTexto txtNome = new CampoTexto();
    private final CampoTexto txtEspecie = new CampoTexto("Cachorro, Gato…");
    private final CampoTexto txtRaca = new CampoTexto();
    private final CampoTexto txtNascimento = new CampoTexto("dd/mm/aaaa");
    private final Ui.Aviso aviso = new Ui.Aviso();
    private boolean salvo;

    public DialogoPet(Window dono, Pet existente, Gravador gravador) {
        super(dono, existente == null ? "Novo pet" : "Alterar pet", 500, 530);
        Mascara.data(txtNascimento);
        txtNome.comNomeAcessivel("Nome do pet");
        txtEspecie.comNomeAcessivel("Espécie");
        txtRaca.comNomeAcessivel("Raça");
        txtNascimento.comNomeAcessivel("Data de nascimento");
        if (existente != null) {
            txtNome.setText(existente.getNome());
            txtEspecie.setText(existente.getEspecie());
            txtRaca.setText(existente.getRaca() == null ? "" : existente.getRaca());
            txtNascimento.setText(Formatos.data(existente.getDataNascimento()));
        }

        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        corpo.add(Ui.bloco("Nome *", txtNome));
        corpo.add(Box.createVerticalStrut(14));
        corpo.add(Ui.bloco("Espécie *", txtEspecie));
        corpo.add(Box.createVerticalStrut(14));
        corpo.add(Ui.bloco("Raça", txtRaca));
        corpo.add(Box.createVerticalStrut(14));
        corpo.add(Ui.bloco("Data de nascimento", txtNascimento));
        corpo.add(Box.createVerticalStrut(12));
        corpo.add(aviso);
        corpo.add(Box.createVerticalGlue());

        Botao cancelar = new Botao("Cancelar", Botao.Tipo.SECUNDARIO);
        Botao salvar = new Botao("Salvar", Botao.Tipo.PRIMARIO);
        cancelar.setMnemonic(KeyEvent.VK_C);
        salvar.setMnemonic(KeyEvent.VK_S);
        cancelar.addActionListener(e -> dispose());
        salvar.addActionListener(e -> {
            for (JComponent c : new JComponent[] {txtNome, txtEspecie, txtRaca, txtNascimento}) {
                Bordas.marcarErro(c, false);
            }
            aviso.ocultar();
            try {
                gravador.gravar(txtNome.getText(), txtEspecie.getText(), txtRaca.getText(),
                        Formatos.lerData(txtNascimento.getText(), "nascimento"));
                salvo = true;
                dispose();
            } catch (RegraDeNegocioException ex) {
                aviso.erro(ex.getMessage());
                CampoTexto campo = "nome".equals(ex.getCampo()) ? txtNome : "especie".equals(ex.getCampo()) ? txtEspecie
                        : "nascimento".equals(ex.getCampo()) ? txtNascimento : null;
                if (campo != null) {
                    campo.setErro(true);
                    campo.requestFocusInWindow();
                }
            }
        });
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(salvar);
        botoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        corpo.add(botoes);
        getRootPane().setDefaultButton(salvar);
    }

    public boolean foiSalvo() {
        return salvo;
    }
}
