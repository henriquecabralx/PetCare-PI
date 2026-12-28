package petcare.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Collections;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Cores e fontes do guia de estilo (Etapa 2). Todas as telas usam estas constantes.
 */
public final class Tema {

    private Tema() { }

    public static final Color PRIMARIA = new Color(0x0B5F73);
    public static final Color PRIMARIA_ESCURA = new Color(0x084656);
    public static final Color MENU = new Color(0x0A3D4D);
    public static final Color MENU_ATIVO = new Color(0x12677D);
    public static final Color DESTAQUE = new Color(0xF2A541);
    public static final Color FUNDO = new Color(0xF4F7F8);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color TEXTO = new Color(0x1F2933);
    public static final Color TEXTO_SEC = new Color(0x52606D);
    public static final Color BORDA = new Color(0x7B8794);
    public static final Color GRADE = new Color(0xD9E2EC);
    public static final Color FOCO = new Color(0x1D4ED8);
    public static final Color HOVER = new Color(0xE6F0F3);
    public static final Color OK_FG = new Color(0x146C2E);
    public static final Color OK_BG = new Color(0xE3F5E8);
    public static final Color ERRO_FG = new Color(0xB42318);
    public static final Color ERRO_BG = new Color(0xFDECEA);
    public static final Color INFO_FG = new Color(0x0B4A6F);
    public static final Color INFO_BG = new Color(0xE1F0FA);

    private static final String FAMILIA = escolherFamilia();

    private static String escolherFamilia() {
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferida : new String[] {"Segoe UI", "Arial", "Liberation Sans", "DejaVu Sans"}) {
            if (Arrays.asList(instaladas).contains(preferida)) {
                return preferida;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, 1).deriveFont(estilo, tamanho);
    }

    /** Ajusta fontes e textos padrão do Swing (inclusive caixas de diálogo) para o guia de estilo. */
    public static void aplicar() {
        for (Object chave : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(chave) instanceof FontUIResource) {
                UIManager.put(chave, new FontUIResource(fonte(Font.PLAIN, 14)));
            }
        }
        UIManager.put("OptionPane.background", SUPERFICIE);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Panel.background", SUPERFICIE);
        UIManager.put("ToolTip.background", new Color(0xFFF8DC));
        UIManager.put("ToolTip.foreground", TEXTO);
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("FileChooser.saveButtonText", "Salvar");
        UIManager.put("FileChooser.cancelButtonText", "Cancelar");
    }
}
