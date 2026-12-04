package construmax.model;

/**
 * Os 4 "tipos" de produto da loja. Cada tipo corresponde a uma SUBCLASSE de
 * {@link Produto} com atributos próprios (é o que faz a entidade refletir o
 * negócio, como pede o enunciado):
 *
 *  MATERIAL_BASICO     -> {@link MaterialBasico}   (cimento, areia, tijolo: peso e VALIDADE)
 *  TINTA               -> {@link Tinta}            (cor, acabamento, rendimento, VALIDADE)
 *  FERRAMENTA          -> {@link Ferramenta}       (voltagem, GARANTIA)
 *  HIDRAULICA_ELETRICA -> {@link MaterialHidraulicoEletrico} (bitola/tensão, norma técnica)
 */
public enum TipoProduto {

    MATERIAL_BASICO("Material Básico", "MAT"),
    TINTA("Tinta", "TIN"),
    FERRAMENTA("Ferramenta", "FER"),
    HIDRAULICA_ELETRICA("Hidráulica / Elétrica", "HEL");

    private final String descricao;
    private final String prefixo; // usado no código do produto: MAT-0001

    TipoProduto(String descricao, String prefixo) {
        this.descricao = descricao;
        this.prefixo = prefixo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getPrefixo() {
        return prefixo;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
