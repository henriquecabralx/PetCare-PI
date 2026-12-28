package petcare.ui;

import java.util.function.Function;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

/**
 * Máscaras de digitação (CPF, telefone, data e hora). O usuário digita apenas números e
 * os separadores são inseridos automaticamente.
 */
public final class Mascara {

    private Mascara() { }

    public static void cpf(JTextComponent c) {
        aplicar(c, d -> padrao("###.###.###-##", d), 11);
    }

    public static void telefone(JTextComponent c) {
        aplicar(c, d -> padrao(d.length() <= 10 ? "(##) ####-####" : "(##) #####-####", d), 11);
    }

    public static void data(JTextComponent c) {
        aplicar(c, d -> padrao("##/##/####", d), 8);
    }

    public static void hora(JTextComponent c) {
        aplicar(c, d -> padrao("##:##", d), 4);
    }

    /** Aceita somente dígitos, com limite de tamanho. */
    public static void inteiro(JTextComponent c, int maximoDigitos) {
        aplicar(c, d -> d, maximoDigitos);
    }

    private static void aplicar(JTextComponent c, Function<String, String> formato, int maximoDigitos) {
        ((AbstractDocument) c.getDocument()).setDocumentFilter(new Filtro(formato, maximoDigitos));
    }

    private static String padrao(String modelo, String digitos) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (char m : modelo.toCharArray()) {
            if (i >= digitos.length()) {
                break;
            }
            if (m == '#') {
                sb.append(digitos.charAt(i++));
            } else {
                sb.append(m);
            }
        }
        return sb.toString();
    }

    private static String digitos(String s) {
        return s.replaceAll("\\D", "");
    }

    private static final class Filtro extends DocumentFilter {
        private final Function<String, String> formato;
        private final int maximo;

        Filtro(Function<String, String> formato, int maximo) {
            this.formato = formato;
            this.maximo = maximo;
        }

        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
            replace(fb, off, 0, s, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
            String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String novo = atual.substring(0, off) + (s == null ? "" : s) + atual.substring(off + len);
            gravar(fb, atual, novo);
        }

        @Override
        public void remove(FilterBypass fb, int off, int len) throws BadLocationException {
            String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String removido = atual.substring(off, off + len);
            String novo = atual.substring(0, off) + atual.substring(off + len);
            if (digitos(removido).isEmpty() && off > 0) {
                // apagou só um separador: apaga o dígito anterior
                for (int i = off - 1; i >= 0; i--) {
                    if (Character.isDigit(atual.charAt(i))) {
                        novo = atual.substring(0, i) + atual.substring(i + 1);
                        break;
                    }
                }
            }
            gravar(fb, atual, novo);
        }

        private void gravar(FilterBypass fb, String atual, String novo) throws BadLocationException {
            String d = digitos(novo);
            if (d.length() > maximo) {
                d = d.substring(0, maximo);
            }
            fb.replace(0, atual.length(), formato.apply(d), null);
        }
    }
}
