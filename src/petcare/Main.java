package petcare;

import java.awt.Component;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import petcare.dao.Conexao;
import petcare.model.RegraDeNegocioException;
import petcare.service.Sistema;
import petcare.ui.JanelaPrincipal;
import petcare.ui.Tema;

/**
 * Ponto de entrada do PetCare. Confere a conexão com o MySQL e abre a janela principal.
 */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        // qualquer erro inesperado em uma tela vira uma mensagem, em vez de falhar em silêncio
        Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> SwingUtilities.invokeLater(() -> {
            erro.printStackTrace();
            String texto = erro instanceof RegraDeNegocioException ? erro.getMessage()
                    : "Ocorreu um erro inesperado: " + erro;
            JOptionPane.showMessageDialog((Component) null, texto, "Atenção", JOptionPane.WARNING_MESSAGE);
        }));
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // segue com o visual padrão
            }
            Tema.aplicar();
            try {
                Conexao.testar();
            } catch (RegraDeNegocioException e) {
                JOptionPane.showMessageDialog(null,
                        e.getMessage() + "\n\nEndereço usado: " + Conexao.getUrl(),
                        "PetCare – sem conexão com o banco de dados", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new JanelaPrincipal(new Sistema()).setVisible(true);
        });
    }
}
