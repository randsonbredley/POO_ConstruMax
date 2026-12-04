package construmax.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Uma compra feita pela loja a um fornecedor. Ao ser registrada, aumenta o
 * estoque dos produtos comprados (a regra está no CompraService).
 */
public class Compra extends Entidade {

    private static final long serialVersionUID = 1L;

    private LocalDateTime data;
    private Long fornecedorId;
    private String fornecedorNome = "";
    private String numeroNotaFiscal = ""; // número da NF do fornecedor
    private String observacao = "";
    private List<ItemCompra> itens = new ArrayList<>();
    // Quem registrou a compra (foto do nome; arquivos antigos não têm: ficam null)
    private Long responsavelId;
    private String responsavelNome;

    public Long getResponsavelId() {
        return responsavelId;
    }

    public void setResponsavelId(Long responsavelId) {
        this.responsavelId = responsavelId;
    }

    /** Nome de quem registrou a compra; "-" para compras antigas, anteriores ao login. */
    public String getResponsavelNome() {
        return responsavelNome == null || responsavelNome.isEmpty() ? "-" : responsavelNome;
    }

    public void setResponsavelNome(String responsavelNome) {
        this.responsavelNome = responsavelNome;
    }

    public BigDecimal getTotal() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemCompra i : itens) {
            soma = soma.add(i.getTotal());
        }
        return soma;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public Long getFornecedorId() {
        return fornecedorId;
    }

    public void setFornecedorId(Long fornecedorId) {
        this.fornecedorId = fornecedorId;
    }

    public String getFornecedorNome() {
        return fornecedorNome;
    }

    public void setFornecedorNome(String fornecedorNome) {
        this.fornecedorNome = fornecedorNome;
    }

    public String getNumeroNotaFiscal() {
        return numeroNotaFiscal;
    }

    public void setNumeroNotaFiscal(String numeroNotaFiscal) {
        this.numeroNotaFiscal = numeroNotaFiscal == null ? "" : numeroNotaFiscal.trim();
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao == null ? "" : observacao.trim();
    }

    public List<ItemCompra> getItens() {
        return itens;
    }

    public void setItens(List<ItemCompra> itens) {
        this.itens = itens == null ? new ArrayList<>() : new ArrayList<>(itens);
    }
}
