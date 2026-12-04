package construmax.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Uma venda da loja: cliente + itens + forma de pagamento + desconto + frete.
 *
 * O cliente também é guardado como "foto" (id + nome + documento), pelo mesmo
 * motivo do ItemVenda: o histórico não muda se o cadastro do cliente mudar.
 *
 * Fórmulas:
 *   subtotal = soma dos totais dos itens
 *   desconto = subtotal x desconto% / 100
 *   total    = subtotal - desconto + frete
 */
public class Venda extends Entidade {

    private static final long serialVersionUID = 1L;
    private static final BigDecimal CEM = new BigDecimal("100");

    private LocalDateTime data;
    private Long clienteId;
    private String clienteNome = "";
    private String clienteDocumento = "";
    private List<ItemVenda> itens = new ArrayList<>();
    private FormaPagamento formaPagamento = FormaPagamento.DINHEIRO;
    private BigDecimal descontoPercentual = BigDecimal.ZERO;
    private boolean entrega;                       // entrega na obra/casa do cliente?
    private BigDecimal frete = BigDecimal.ZERO;
    private String observacao = "";
    private Fatura fatura;
    // Quem vendeu (foto do nome no momento da venda; arquivos antigos não têm: ficam null)
    private Long vendedorId;
    private String vendedorNome;

    // ------------------- cálculos -------------------

    public BigDecimal getSubtotal() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemVenda i : itens) {
            soma = soma.add(i.getTotal());
        }
        return soma;
    }

    public BigDecimal getValorDesconto() {
        return getSubtotal().multiply(descontoPercentual).divide(CEM, 2, RoundingMode.HALF_UP);
    }

    /** Receita só das mercadorias (sem o frete). */
    public BigDecimal getReceitaProdutos() {
        return getSubtotal().subtract(getValorDesconto());
    }

    public BigDecimal getTotal() {
        return getReceitaProdutos().add(frete);
    }

    /** CMV = Custo das Mercadorias Vendidas. */
    public BigDecimal getCustoMercadorias() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemVenda i : itens) {
            soma = soma.add(i.getCustoTotal());
        }
        return soma;
    }

    /** Lucro bruto = receita das mercadorias - custo das mercadorias. */
    public BigDecimal getLucroBruto() {
        return getReceitaProdutos().subtract(getCustoMercadorias());
    }

    // ------------------- getters / setters -------------------

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }

    public String getClienteDocumento() {
        return clienteDocumento;
    }

    public void setClienteDocumento(String clienteDocumento) {
        this.clienteDocumento = clienteDocumento;
    }

    public List<ItemVenda> getItens() {
        return itens;
    }

    public void setItens(List<ItemVenda> itens) {
        this.itens = itens == null ? new ArrayList<>() : new ArrayList<>(itens);
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public BigDecimal getDescontoPercentual() {
        return descontoPercentual;
    }

    public void setDescontoPercentual(BigDecimal descontoPercentual) {
        this.descontoPercentual = descontoPercentual == null ? BigDecimal.ZERO : descontoPercentual;
    }

    public boolean isEntrega() {
        return entrega;
    }

    public void setEntrega(boolean entrega) {
        this.entrega = entrega;
    }

    public BigDecimal getFrete() {
        return frete;
    }

    public void setFrete(BigDecimal frete) {
        this.frete = frete == null ? BigDecimal.ZERO : frete.setScale(2, RoundingMode.HALF_UP);
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao == null ? "" : observacao.trim();
    }

    public Long getVendedorId() {
        return vendedorId;
    }

    public void setVendedorId(Long vendedorId) {
        this.vendedorId = vendedorId;
    }

    /** Nome do vendedor; "-" para vendas antigas, anteriores ao login. */
    public String getVendedorNome() {
        return vendedorNome == null || vendedorNome.isEmpty() ? "-" : vendedorNome;
    }

    public void setVendedorNome(String vendedorNome) {
        this.vendedorNome = vendedorNome;
    }

    public Fatura getFatura() {
        return fatura;
    }

    public void setFatura(Fatura fatura) {
        this.fatura = fatura;
    }
}
