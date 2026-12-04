package construmax.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Fatura emitida para uma venda. Guarda o número (ex.: FAT-2026-000012) e a
 * data de emissão. O texto impresso da fatura é montado pelo FaturaService
 * a partir da Venda (que contém os itens e totais).
 */
public class Fatura implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String numero;
    private final LocalDateTime dataEmissao;

    /**
     * @param sequencial número sequencial (usamos o próprio id da venda)
     * @param emissao    data/hora da emissão
     */
    public Fatura(long sequencial, LocalDateTime emissao) {
        this.numero = String.format("FAT-%d-%06d", emissao.getYear(), sequencial);
        this.dataEmissao = emissao;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDateTime getDataEmissao() {
        return dataEmissao;
    }

    @Override
    public String toString() {
        return numero;
    }
}
