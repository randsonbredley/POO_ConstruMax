package construmax.util;

import java.util.regex.Pattern;

/**
 * Validações reutilizáveis: CPF, CNPJ, e-mail e texto vazio.
 * Também tem "geradores" de CPF/CNPJ válidos, usados apenas para criar
 * os DADOS DE EXEMPLO (nunca são números de pessoas reais).
 */
public final class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validador() {
    }

    public static boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean emailValido(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    // ---------------------------- CPF ----------------------------------

    /**
     * Calcula um dígito verificador do CPF usando os 'n' primeiros dígitos.
     * Regra oficial: multiplica cada dígito por (n+1 .. 2), soma, multiplica por 10
     * e pega o resto da divisão por 11 (10 vira 0).
     */
    private static int digitoCpf(String d, int n) {
        int soma = 0;
        for (int i = 0; i < n; i++) {
            soma += (d.charAt(i) - '0') * (n + 1 - i);
        }
        int r = (soma * 10) % 11;
        return r == 10 ? 0 : r;
    }

    public static boolean cpfValido(String cpf) {
        String d = Formatador.apenasDigitos(cpf);
        if (d.length() != 11 || d.matches("(\\d)\\1{10}")) { // rejeita 111.111.111-11 etc.
            return false;
        }
        return digitoCpf(d, 9) == d.charAt(9) - '0' && digitoCpf(d, 10) == d.charAt(10) - '0';
    }

    /** Recebe 9 dígitos e devolve o CPF completo (11 dígitos) com DVs corretos. */
    public static String gerarCpf(String base9) {
        String d = base9;
        d += digitoCpf(d, 9);
        d += digitoCpf(d, 10);
        return d;
    }

    // ---------------------------- CNPJ ---------------------------------

    private static final int[] PESOS_CNPJ_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private static int digitoCnpj(String d, int n) {
        int[] pesos = n == 12 ? PESOS_CNPJ_1 : PESOS_CNPJ_2;
        int soma = 0;
        for (int i = 0; i < n; i++) {
            soma += (d.charAt(i) - '0') * pesos[i];
        }
        int r = soma % 11;
        return r < 2 ? 0 : 11 - r;
    }

    public static boolean cnpjValido(String cnpj) {
        String d = Formatador.apenasDigitos(cnpj);
        if (d.length() != 14 || d.matches("(\\d)\\1{13}")) {
            return false;
        }
        return digitoCnpj(d, 12) == d.charAt(12) - '0' && digitoCnpj(d, 13) == d.charAt(13) - '0';
    }

    /** Recebe 12 dígitos e devolve o CNPJ completo (14 dígitos) com DVs corretos. */
    public static String gerarCnpj(String base12) {
        String d = base12;
        d += digitoCnpj(d, 12);
        d += digitoCnpj(d, 13);
        return d;
    }
}
