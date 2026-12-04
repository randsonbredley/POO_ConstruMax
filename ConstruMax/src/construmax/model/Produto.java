package construmax.model;

import construmax.exception.EstoqueInsuficienteException;
import construmax.exception.ValidacaoException;
import construmax.util.Formatador;
import construmax.util.Validador;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Superclasse ABSTRATA de todos os produtos à venda.
 *
 * Guarda o que é comum (nome, marca, preços, estoque...) e OBRIGA cada
 * subclasse a implementar o que é específico:
 *   - getTipo()            -> qual é o tipo do produto
 *   - getDetalhes()        -> texto com os atributos próprios
 *   - validarEspecifico()  -> regras de validação próprias
 *
 * Valores monetários e quantidades usam BigDecimal (nunca double!), para
 * não ter erros de arredondamento como 0.1 + 0.2 = 0.30000000000000004.
 */
public abstract class Produto extends Entidade {

    private static final long serialVersionUID = 1L;

    private String nome = "";
    private String marca = "";
    private UnidadeMedida unidade = UnidadeMedida.UNIDADE;
    private BigDecimal precoCusto = BigDecimal.ZERO;   // quanto a loja PAGA
    private BigDecimal precoVenda = BigDecimal.ZERO;   // quanto a loja COBRA
    private BigDecimal estoqueAtual = BigDecimal.ZERO;
    private BigDecimal estoqueMinimo = BigDecimal.ZERO; // abaixo disso => ALERTA

    // ------------------- métodos abstratos (cada subclasse implementa) -------------------

    public abstract TipoProduto getTipo();

    /** Resumo dos atributos específicos, ex.: "Peso: 50 kg/un • Validade: 20/03/2027". */
    public abstract String getDetalhes();

    /** Regras de validação que só fazem sentido para o tipo específico. */
    protected abstract void validarEspecifico() throws ValidacaoException;

    // ------------------- comportamento comum -------------------

    /** Produtos sem validade (ferramentas, tubos) retornam null. Cimento e tinta sobrescrevem. */
    public LocalDate getValidade() {
        return null;
    }

    /** Código de exibição, ex.: "MAT-0007" (prefixo do tipo + id com 4 dígitos). */
    public String getCodigo() {
        return getTipo().getPrefixo() + "-" + (getId() == null ? "NOVO" : String.format("%04d", getId()));
    }

    /** Nome + marca, ex.: "Cimento CP II 50kg - Votorantim". */
    public String getDescricaoCompleta() {
        return Validador.vazio(marca) ? nome : nome + " - " + marca;
    }

    /**
     * REGRA DO ENUNCIADO: o alerta de estoque mínimo dispara quando o estoque
     * fica ABAIXO do mínimo. (Para alertar também quando for IGUAL, troque "< 0" por "<= 0".)
     */
    public boolean isEstoqueBaixo() {
        return estoqueAtual.compareTo(estoqueMinimo) < 0;
    }

    public boolean isVencido() {
        LocalDate v = getValidade();
        return v != null && v.isBefore(LocalDate.now());
    }

    /** true se já venceu OU vence nos próximos 'dias' dias. */
    public boolean venceEm(int dias) {
        LocalDate v = getValidade();
        return v != null && !v.isAfter(LocalDate.now().plusDays(dias));
    }

    /** Margem de lucro sobre o preço de venda, em %. Ex.: custo 80, venda 100 -> 20%. */
    public BigDecimal getMargemPercentual() {
        if (precoVenda.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        return precoVenda.subtract(precoCusto).multiply(new BigDecimal("100"))
                .divide(precoVenda, 1, RoundingMode.HALF_UP);
    }

    /** Dá ENTRADA no estoque (compra). */
    public void entrarEstoque(BigDecimal quantidade) {
        estoqueAtual = estoqueAtual.add(quantidade);
    }

    /** Dá SAÍDA no estoque (venda). Falha se não houver quantidade suficiente. */
    public void sairEstoque(BigDecimal quantidade) throws EstoqueInsuficienteException {
        if (estoqueAtual.compareTo(quantidade) < 0) {
            throw new EstoqueInsuficienteException("Estoque insuficiente de \"" + nome + "\": disponível "
                    + Formatador.quantidade(estoqueAtual) + " " + unidade.getSigla()
                    + ", solicitado " + Formatador.quantidade(quantidade) + " " + unidade.getSigla() + ".");
        }
        estoqueAtual = estoqueAtual.subtract(quantidade);
    }

    /** Validação completa: regras comuns + regras específicas da subclasse. */
    public final void validar() throws ValidacaoException {
        if (Validador.vazio(nome) || nome.trim().length() < 3) {
            throw new ValidacaoException("Informe o nome do produto (mínimo de 3 letras).");
        }
        if (unidade == null) {
            throw new ValidacaoException("Selecione a unidade de medida.");
        }
        if (precoCusto == null || precoCusto.signum() < 0) {
            throw new ValidacaoException("O preço de custo não pode ser negativo.");
        }
        if (precoVenda == null || precoVenda.signum() <= 0) {
            throw new ValidacaoException("O preço de venda deve ser maior que zero.");
        }
        if (estoqueAtual == null || estoqueAtual.signum() < 0) {
            throw new ValidacaoException("O estoque atual não pode ser negativo.");
        }
        if (estoqueMinimo == null || estoqueMinimo.signum() < 0) {
            throw new ValidacaoException("O estoque mínimo não pode ser negativo.");
        }
        if (!unidade.isFracionavel()) {
            // Produto vendido por saco/caixa/lata... só aceita número inteiro.
            if (estoqueAtual.stripTrailingZeros().scale() > 0 || estoqueMinimo.stripTrailingZeros().scale() > 0) {
                throw new ValidacaoException("Para a unidade \"" + unidade.getNome()
                        + "\" o estoque deve ser um número inteiro.");
            }
        }
        validarEspecifico();
    }

    // ------------------- getters / setters -------------------

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? "" : nome.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca == null ? "" : marca.trim();
    }

    public UnidadeMedida getUnidade() {
        return unidade;
    }

    public void setUnidade(UnidadeMedida unidade) {
        this.unidade = unidade;
    }

    public BigDecimal getPrecoCusto() {
        return precoCusto;
    }

    public void setPrecoCusto(BigDecimal precoCusto) {
        this.precoCusto = precoCusto == null ? null : precoCusto.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(BigDecimal precoVenda) {
        this.precoVenda = precoVenda == null ? null : precoVenda.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getEstoqueAtual() {
        return estoqueAtual;
    }

    public void setEstoqueAtual(BigDecimal estoqueAtual) {
        this.estoqueAtual = estoqueAtual == null ? null : estoqueAtual.setScale(3, RoundingMode.HALF_UP);
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo == null ? null : estoqueMinimo.setScale(3, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return getCodigo() + " - " + getDescricaoCompleta();
    }
}
