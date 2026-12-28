package petcare.service;

/**
 * Validações e formatações de dados cadastrais.
 */
public final class Validacao {

    private Validacao() { }

    public static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    /** Confere os dígitos verificadores do CPF. */
    public static boolean cpfValido(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1) {
            return false;
        }
        return d.charAt(9) - '0' == digitoVerificador(d.substring(0, 9))
                && d.charAt(10) - '0' == digitoVerificador(d.substring(0, 10));
    }

    private static int digitoVerificador(String base) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - '0') * (base.length() + 1 - i);
        }
        int r = (soma * 10) % 11;
        return r == 10 ? 0 : r;
    }

    public static String formatarCpf(String cpf) {
        String d = somenteDigitos(cpf);
        return d.length() != 11 ? cpf : d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    public static boolean emailValido(String email) {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    /** Telefone com DDD: 10 ou 11 dígitos. */
    public static boolean telefoneValido(String telefone) {
        int n = somenteDigitos(telefone).length();
        return n == 10 || n == 11;
    }
}
