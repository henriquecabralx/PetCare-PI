package petcare.ui;

import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.Locale;
import petcare.model.RegraDeNegocioException;

/**
 * Formatação e leitura de datas, horas e valores no padrão brasileiro.
 */
public final class Formatos {

    private Formatos() { }

    public static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    public static String moeda(double valor) {
        return NumberFormat.getCurrencyInstance(BR).format(valor).replace('\u00a0', ' ');
    }

    /** Número com duas casas decimais, sem símbolo. Exemplo: 50,00 */
    public static String decimal(double valor) {
        NumberFormat nf = NumberFormat.getNumberInstance(BR);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(valor);
    }

    public static String data(LocalDate d) {
        return d == null ? "" : d.format(DATA);
    }

    public static String hora(LocalTime h) {
        return h.format(HORA);
    }

    /** Exemplo: "Sex, 11/12/2026". */
    public static String dataComDiaDaSemana(LocalDate d) {
        DayOfWeek dia = d.getDayOfWeek();
        String nome = dia.getDisplayName(TextStyle.SHORT, BR).replace(".", "");
        return Character.toUpperCase(nome.charAt(0)) + nome.substring(1) + ", " + data(d);
    }

    /** Lê uma data no formato dd/mm/aaaa. Texto vazio devolve null. */
    public static LocalDate lerData(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new RegraDeNegocioException("A data \"" + texto.trim() + "\" não é válida. Use o formato dd/mm/aaaa.", campo);
        }
    }

    /** Lê uma hora no formato hh:mm. Texto vazio devolve null. */
    public static LocalTime lerHora(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(texto.trim(), HORA);
        } catch (DateTimeParseException e) {
            throw new RegraDeNegocioException("A hora \"" + texto.trim() + "\" não é válida. Use o formato hh:mm, por exemplo 09:30.", campo);
        }
    }

    /** Lê um preço digitado como 40, 40,5 ou 1.234,50. */
    public static double lerPreco(String texto, String campo) {
        String s = texto == null ? "" : texto.replace("R$", "").trim();
        if (s.isEmpty()) {
            throw new RegraDeNegocioException("Informe o preço do serviço.", campo);
        }
        if (s.contains(",")) {
            s = s.replace(".", "").replace(',', '.');
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new RegraDeNegocioException("O preço \"" + texto.trim() + "\" não é válido. Exemplo: 40,00.", campo);
        }
    }

    public static int lerInteiro(String texto, String campo, String nomeCampo) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraDeNegocioException("Informe " + nomeCampo + " usando apenas números inteiros.", campo);
        }
    }
}
