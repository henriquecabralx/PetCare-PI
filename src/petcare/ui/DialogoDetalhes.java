package petcare.ui;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import petcare.model.Agendamento;
import petcare.model.RegraDeNegocioException;
import petcare.model.StatusAgendamento;
import petcare.service.Agenda;

/**
 * Detalhes de um atendimento, com as ações Concluir e Cancelar quando ainda estiver agendado (RF06).
 */
public class DialogoDetalhes extends DialogoBase {

    private boolean alterou;

    public DialogoDetalhes(Window dono, Agenda agenda, Agendamento a) {
        super(dono, "Detalhes do atendimento", 520, 470);
        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));

        JPanel grade = new JPanel(new GridLayout(0, 2, 12, 12));
        grade.setOpaque(false);
        adicionar(grade, "Atendimento", "#" + a.getId());
        adicionar(grade, "Data e hora", Formatos.data(a.getDataHora().toLocalDate()) + " às " + Formatos.hora(a.getDataHora().toLocalTime()));
        adicionar(grade, "Pet", a.getPet().toString());
        adicionar(grade, "Tutor", a.getTutor().getNome() + (a.getTutor().getTelefone() == null ? "" : " – " + a.getTutor().getTelefone()));
        adicionar(grade, "Serviço", a.getServico().getNome() + " (" + a.getServico().getDuracaoMinutos() + " min)");
        adicionar(grade, "Valor cobrado", Formatos.moeda(a.getValorCobrado()));
        grade.setAlignmentX(Component.LEFT_ALIGNMENT);
        corpo.add(grade);
        corpo.add(Box.createVerticalStrut(14));

        JPanel situacao = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        situacao.setOpaque(false);
        situacao.add(Ui.rotulo("Situação:  "));
        situacao.add(new JPanel() {
            { setOpaque(false); setPreferredSize(new java.awt.Dimension(112, 28)); getAccessibleContext().setAccessibleName(Tabela.SeloSituacao.rotulo(a.getStatus())); }
            @Override protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                Tabela.SeloSituacao.desenhar((java.awt.Graphics2D) g.create(), 0, 2, a.getStatus());
            }
        });
        situacao.setAlignmentX(Component.LEFT_ALIGNMENT);
        corpo.add(situacao);
        corpo.add(Box.createVerticalStrut(10));
        Ui.Aviso aviso = new Ui.Aviso();
        corpo.add(aviso);
        corpo.add(Box.createVerticalGlue());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        Botao fechar = new Botao("Fechar", Botao.Tipo.SECUNDARIO);
        fechar.setMnemonic(KeyEvent.VK_F);
        fechar.addActionListener(e -> dispose());
        if (a.getStatus() == StatusAgendamento.AGENDADO) {
            Botao cancelar = new Botao("Cancelar atendimento", Botao.Tipo.PERIGO);
            Botao concluir = new Botao("Concluir", Botao.Tipo.PRIMARIO);
            concluir.setMnemonic(KeyEvent.VK_O);
            cancelar.addActionListener(e -> {
                if (Dialogos.confirmar(this, "Cancelar atendimento", "Cancelar o atendimento de " + a.getPet().getNome() + "?", "Cancelar atendimento", "Voltar")) {
                    try { agenda.cancelar(a); alterou = true; dispose(); } catch (RegraDeNegocioException ex) { aviso.erro(ex.getMessage()); }
                }
            });
            concluir.addActionListener(e -> {
                try { agenda.concluir(a); alterou = true; dispose(); } catch (RegraDeNegocioException ex) { aviso.erro(ex.getMessage()); }
            });
            botoes.add(cancelar);
            botoes.add(fechar);
            botoes.add(concluir);
            getRootPane().setDefaultButton(concluir);
        } else {
            botoes.add(fechar);
            getRootPane().setDefaultButton(fechar);
        }
        botoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        corpo.add(botoes);
    }

    public boolean alterou() {
        return alterou;
    }

    private static void adicionar(JPanel grade, String rotulo, String valor) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel r = Ui.auxiliar(rotulo);
        JLabel v = new JLabel("<html>" + valor.replace("&", "&amp;") + "</html>");
        v.setFont(Tema.fonte(java.awt.Font.BOLD, 14));
        v.setForeground(Tema.TEXTO);
        r.setLabelFor(v);
        p.add(r);
        p.add(v);
        grade.add(p);
    }
}
