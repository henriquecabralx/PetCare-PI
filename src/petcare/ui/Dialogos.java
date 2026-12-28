package petcare.ui;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Caixas de mensagem padronizadas, em português.
 */
public final class Dialogos {

    private Dialogos() { }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String titulo, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Pergunta de confirmação. A opção marcada por padrão é sempre a segura ("não"). */
    public static boolean confirmar(Component pai, String titulo, String mensagem, String rotuloSim, String rotuloNao) {
        Object[] opcoes = {rotuloSim, rotuloNao};
        int r = JOptionPane.showOptionDialog(pai, mensagem, titulo, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, rotuloNao);
        return r == 0;
    }
}
