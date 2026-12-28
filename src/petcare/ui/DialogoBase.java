package petcare.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Base dos diálogos: faixa de título colorida, fechamento com Esc e centralização na janela.
 */
abstract class DialogoBase extends JDialog {

    protected final JPanel corpo = new JPanel();

    DialogoBase(Window dono, String titulo, int largura, int altura) {
        super(dono, titulo, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        JPanel faixa = new JPanel(new BorderLayout());
        faixa.setBackground(Tema.PRIMARIA);
        faixa.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel t = new JLabel(titulo);
        t.setForeground(Color.WHITE);
        t.setFont(Tema.fonte(Font.BOLD, 18));
        faixa.add(t);
        add(faixa, BorderLayout.NORTH);
        corpo.setBackground(Tema.SUPERFICIE);
        corpo.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        add(corpo, BorderLayout.CENTER);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(new Dimension(largura, altura));
        setMinimumSize(new Dimension(largura, altura));
        setLocationRelativeTo(dono);
    }
}
