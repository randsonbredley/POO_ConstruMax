package construmax.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Uma linha da venda: "10 sacos de Cimento a R$ 36,90".
 *
 * DECISÃO DE PROJETO (boa para explicar na arguição):
 * o item guarda uma FOTO (snapshot) dos dados do produto no momento da venda
 * (código, descrição, preço de venda e custo). Assim, se amanhã o preço do
 * produto mudar, a fatura antiga continua mostrando o valor que foi realmente
 * cobrado -> o histórico nunca é alterado.
 */
public class ItemVenda implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long produtoId;
    private final String codigo;
    private final String descricao;
    private final UnidadeMedida unidade;
    private final BigDecimal quantidade;
    private final BigDecimal precoUnitario;
    private final BigDecimal custoUnitario;
    private final TipoProduto tipoProduto;

    /** Cria o item tirando a "foto" do produto (preço e custo de agora). */
    public ItemVenda(Produto p, BigDecimal quantidade) {
        this.produtoId = p.getId();
        this.codigo = p.getCodigo();
        this.descricao = p.getDescricaoCompleta();
        this.unidade = p.getUnidade();
        this.quantidade = quantidade;
        this.precoUnitario = p.getPrecoVenda();
        this.custoUnitario = p.getPrecoCusto();
        this.tipoProduto = p.getTipo();
    }

    /** Copia um item existente trocando só a quantidade (mantém o preço original). */
    public ItemVenda(ItemVenda base, BigDecimal novaQuantidade) {
        this.produtoId = base.produtoId;
        this.codigo = base.codigo;
        this.descricao = base.descricao;
        this.unidade = base.unidade;
        this.quantidade = novaQuantidade;
        this.precoUnitario = base.precoUnitario;
        this.custoUnitario = base.custoUnitario;
        this.tipoProduto = base.tipoProduto;
    }

    /** Total da linha = preço unitário x quantidade (2 casas decimais). */
    public BigDecimal getTotal() {
        return precoUnitario.multiply(quantidade).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getCustoTotal() {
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

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public BigDecimal getCustoUnitario() {
        return custoUnitario;
    }

    public TipoProduto getTipoProduto() {
        return tipoProduto;
    }
}
