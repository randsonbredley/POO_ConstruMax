package construmax.view;

import construmax.util.Formatador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Valor de uma célula de tabela que sabe: (1) como SE MOSTRAR ("R$ 1.234,00") e
 * (2) como se COMPARAR (pelo número real). Assim, ao clicar no cabeçalho para ordenar,
 * "R$ 900,00" vem antes de "R$ 1.200,00", o que não aconteceria ordenando por texto.
 */
public final class Valor implements Comparable<Valor> {

    private final Comparable<?> chave;
    private final String texto;
    private final boolean direita;

    private Valor(Comparable<?> chave, String texto, boolean direita) {
        this.chave = chave;
        this.texto = texto;
        this.direita = direita;
    }

    public static Valor moeda(BigDecimal v) {
        BigDecimal x = v == null ? BigDecimal.ZERO : v;
        return new Valor(x, Formatador.moeda(x), true);
    }

    public static Valor quantidade(BigDecimal v, String sigla) {
        BigDecimal x = v == null ? BigDecimal.ZERO : v;
        return new Valor(x, Formatador.quantidade(x) + (sigla == null || sigla.isEmpty() ? "" : " " + sigla), true);
    }

    public static Valor percentual(BigDecimal v) {
        BigDecimal x = v == null ? BigDecimal.ZERO : v;
        return new Valor(x, Formatador.percentual(x), true);
    }

    public static Valor inteiro(long v) {
        return new Valor(v, String.valueOf(v), true);
    }

    public static Valor data(LocalDate d) {
        return new Valor(d == null ? LocalDate.MIN : d, Formatador.data(d), false);
    }

    public static Valor dataHora(LocalDateTime d) {
        return new Valor(d == null ? LocalDateTime.MIN : d, Formatador.dataHora(d), false);
    }

    public boolean isDireita() {
        return direita;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public int compareTo(Valor outro) {
        return ((Comparable) chave).compareTo(outro.chave);
    }

    @Override
    public String toString() {
        return texto;
    }
}
