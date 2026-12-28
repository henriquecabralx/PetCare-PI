package petcare;

import java.util.Locale;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import petcare.service.Sistema;
import petcare.ui.JanelaPrincipal;
import petcare.ui.Tema;

/**
 * Ponto de entrada do PetCare. Abre a janela principal com dados de exemplo em memória.
 */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // segue com o visual padrão
            }
            Tema.aplicar();
            new JanelaPrincipal(Sistema.comDadosDeExemplo()).setVisible(true);
        });
    }
}
