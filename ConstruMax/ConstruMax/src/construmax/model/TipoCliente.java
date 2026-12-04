package construmax.model;

import java.math.BigDecimal;

/**
 * Tipos de cliente de uma loja de materiais de construção.
 * Cada tipo tem um DESCONTO PADRÃO sugerido na venda (o vendedor pode alterar).
 *  - Pessoa física: compra para si (reforma doméstica).
 *  - Profissional autônomo: pedreiro, eletricista, encanador (compra recorrente).
 *  - Construtora/Empresa: grandes volumes, usa CNPJ.
 */
public enum TipoCliente {

    PESSOA_FISICA("Pessoa Física", false, "0"),
    PROFISSIONAL("Profissional Autônomo", false, "3"),
    CONSTRUTORA("Construtora / Empresa", true, "5");

    private final String descricao;
    private final boolean pessoaJuridica;
    private final BigDecimal descontoPadrao;

    TipoCliente(String descricao, boolean pessoaJuridica, String descontoPadrao) {
        this.descricao = descricao;
        this.pessoaJuridica = pessoaJuridica;
        this.descontoPadrao = new BigDecimal(descontoPadrao);
    }

    public String getDescricao() {
        return descricao;
    }

    /** Se true, o documento exigido é CNPJ; senão, CPF. */
    public boolean isPessoaJuridica() {
        return pessoaJuridica;
    }

    public BigDecimal getDescontoPadrao() {
        return descontoPadrao;
    }

    /** Usado pelos ComboBox da interface. */
    @Override
    public String toString() {
        return descricao;
    }
}
