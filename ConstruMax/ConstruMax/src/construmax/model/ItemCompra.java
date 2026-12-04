package construmax.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Uma linha da compra (mercadoria que ENTRA no estoque).
 * Também guarda "foto" do produto (código e descrição) e o custo unitário pago.
 */
public class ItemCompra implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long produtoId;
    private final String codigo;
    private final String descricao;
    private final UnidadeMedida unidade;
    private final BigDecimal quantidade;
    private final BigDecimal custoUnitario;

    public ItemCompra(Produto p, BigDecimal quantidade, BigDecimal custoUnitario) {
        this.produtoId = p.getId();
        this.codigo = p.getCodigo();
        this.descricao = p.getDescricaoCompleta();
        this.unidade = p.getUnidade();
        this.quantidade = quantidade;
        this.custoUnitario = custoUnitario.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotal() {
        return custoUnitario.multiply(quantidade).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public UnidadeMedida getUnidade() {
        return unidade;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public BigDecimal getCustoUnitario() {
        return custoUnitario;
    }
}
