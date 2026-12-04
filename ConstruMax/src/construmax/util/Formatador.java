package construmax.util;

import construmax.exception.ValidacaoException;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Funções utilitárias de FORMATAÇÃO (objeto -> texto) e LEITURA (texto -> objeto)
 * no padrão brasileiro: R$ 1.234,56 / 31/12/2026 / (81) 98765-4321 etc.
 *
 * Classe "utilitária": só tem métodos estáticos e construtor privado
 * (não faz sentido criar objetos dela).
 */
public final class Formatador {

    public static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    // STRICT = rejeita datas impossíveis como 31/02/2026.
    private static final DateTimeFormatter FMT_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FMT_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    private Formatador() {
    }

    // ------------------------------------------------------------------
    // OBJETO -> TEXTO
    // ------------------------------------------------------------------

    /** Ex.: 1234.5 -> "R$ 1.234,50". */
    public static String moeda(BigDecimal valor) {
        if (valor == null) {
            valor = BigDecimal.ZERO;
        }
        // O Java usa espaço "não quebrável" (U+00A0) após o R$; trocamos por espaço comum.
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor).replace(' ', ' ');
    }

    /** Quantidade sem zeros inúteis: 10.000 -> "10"; 2.500 -> "2,5". */
    public static String quantidade(BigDecimal q) {
        if (q == null) {
            return "0";
        }
        DecimalFormat df = new DecimalFormat("#,##0.###", DecimalFormatSymbols.getInstance(PT_BR));
        return df.format(q);
    }

    /** Ex.: 5 -> "5%"; 2.5 -> "2,5%". */
    public static String percentual(BigDecimal p) {
        if (p == null) {
            return "0%";
        }
        DecimalFormat df = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(PT_BR));
        return df.format(p) + "%";
    }

    public static String data(LocalDate d) {
        return d == null ? "" : d.format(FMT_DATA);
    }

    public static String dataHora(LocalDateTime d) {
        return d == null ? "" : d.format(FMT_DATA_HORA);
    }

    /** Mantém somente os dígitos: "123.456.789-09" -> "12345678909". */
    public static String apenasDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    public static String cpf(String valor) {
        String d = apenasDigitos(valor);
        if (d.length() != 11) {
            return d;
        }
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    public static String cnpj(String valor) {
        String d = apenasDigitos(valor);
        if (d.length() != 14) {
            return d;
        }
        return d.substring(0, 2) + "." + d.substring(2, 5) + "." + d.substring(5, 8) + "/"
                + d.substring(8, 12) + "-" + d.substring(12);
    }

    public static String telefone(String valor) {
        String d = apenasDigitos(valor);
        if (d.length() == 11) {
            return "(" + d.substring(0, 2) + ") " + d.substring(2, 7) + "-" + d.substring(7);
        }
        if (d.length() == 10) {
            return "(" + d.substring(0, 2) + ") " + d.substring(2, 6) + "-" + d.substring(6);
        }
        return valor == null ? "" : valor;
    }

    // ------------------------------------------------------------------
    // TEXTO -> OBJETO (usados pelos formulários)
    // ------------------------------------------------------------------

    /**
     * Converte "1.234,56", "1234,56", "12,5" ou "12.5" em BigDecimal.
     * Dica de uso: no formulário, use vírgula para decimais.
     *
     * @param campo nome do campo, usado na mensagem de erro ("Preço de venda inválido")
     */
    public static BigDecimal lerDecimal(String texto, String campo) throws ValidacaoException {
        String t = texto == null ? "" : texto.trim()
                .replace("R$", "").replace(" ", "").replace(" ", "");
        if (t.isEmpty()) {
            throw new ValidacaoException("Informe o campo: " + campo + ".");
        }
        if (t.contains(",")) {
            // Formato brasileiro: ponto = milhar, vírgula = decimal.
            t = t.replace(".", "").replace(",", ".");
        } else if (t.chars().filter(c -> c == '.').count() > 1) {
            // Ex.: "1.234.567" -> só milhares.
            t = t.replace(".", "");
        }
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Valor inválido no campo \"" + campo + "\": " + texto);
        }
    }

    /** Igual a lerDecimal, mas campo vazio vira ZERO. */
    public static BigDecimal lerDecimalOuZero(String texto, String campo) throws ValidacaoException {
        if (texto == null || texto.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return lerDecimal(texto, campo);
    }

    /** Lê um número inteiro (ex.: meses de garantia). Vazio vira 0. */
    public static int lerInteiro(String texto, String campo) throws ValidacaoException {
        if (texto == null || texto.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Número inteiro inválido no campo \"" + campo + "\": " + texto);
        }
    }

    /** Lê "dd/MM/aaaa". Retorna null se o texto estiver vazio (data opcional). */
    public static LocalDate lerData(String texto, String campo) throws ValidacaoException {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FMT_DATA);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Data inválida no campo \"" + campo + "\". Use o formato dd/mm/aaaa.");
        }
    }

    // ------------------------------------------------------------------
    // Auxiliares para montar texto em colunas (usados na FATURA em .txt)
    // ------------------------------------------------------------------

    /** Texto alinhado à esquerda, completado/cortado para 'largura' caracteres. */
    public static String esquerda(String s, int largura) {
        if (s == null) {
            s = "";
        }
        if (s.length() > largura) {
            return s.substring(0, largura);
        }
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < largura) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /** Texto alinhado à direita. */
    public static String direita(String s, int largura) {
        if (s == null) {
            s = "";
        }
        if (s.length() > largura) {
            return s.substring(s.length() - largura);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = s.length(); i < largura; i++) {
            sb.append(' ');
        }
        return sb.append(s).toString();
    }

    /** Texto centralizado. */
    public static String centro(String s, int largura) {
        if (s == null) {
            s = "";
        }
        if (s.length() >= largura) {
            return s;
        }
        int esq = (largura - s.length()) / 2;
        return repetir(' ', esq) + s;
    }

    public static String repetir(char c, int vezes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vezes; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
