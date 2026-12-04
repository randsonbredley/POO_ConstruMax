package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Formatador;
import construmax.util.Validador;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tintas, vernizes e seladores.
 * Atributos próprios: cor, acabamento, volume da lata (litros),
 * rendimento (m² cobertos por litro) e validade (tinta também vence).
 */
public class Tinta extends Produto {

    private static final long serialVersionUID = 1L;

    private String cor = "";
    private String acabamento = "Fosco"; // Fosco, Acetinado, Brilhante...
    private BigDecimal volumeLitros = BigDecimal.ZERO;
    private BigDecimal rendimentoM2PorLitro = BigDecimal.ZERO;
    private LocalDate validade;

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.TINTA;
    }

    @Override
    public LocalDate getValidade() {
        return validade;
    }

    @Override
    public String getDetalhes() {
        return "Cor: " + cor + " • " + acabamento + " • " + Formatador.quantidade(volumeLitros) + " L"
                + " • Rende " + Formatador.quantidade(rendimentoM2PorLitro) + " m²/L"
                + (validade == null ? "" : " • Validade: " + Formatador.data(validade));
    }

    @Override
    protected void validarEspecifico() throws ValidacaoException {
        if (Validador.vazio(cor)) {
            throw new ValidacaoException("Informe a cor da tinta.");
        }
        if (volumeLitros == null || volumeLitros.signum() <= 0) {
            throw new ValidacaoException("O volume da embalagem (litros) deve ser maior que zero.");
        }
        if (rendimentoM2PorLitro == null || rendimentoM2PorLitro.signum() <= 0) {
            throw new ValidacaoException("O rendimento (m² por litro) deve ser maior que zero.");
        }
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor == null ? "" : cor.trim();
    }

    public String getAcabamento() {
        return acabamento;
    }

    public void setAcabamento(String acabamento) {
        this.acabamento = acabamento;
    }

    public BigDecimal getVolumeLitros() {
        return volumeLitros;
    }

    public void setVolumeLitros(BigDecimal volumeLitros) {
        this.volumeLitros = volumeLitros;
    }

    public BigDecimal getRendimentoM2PorLitro() {
        return rendimentoM2PorLitro;
    }

    public void setRendimentoM2PorLitro(BigDecimal rendimentoM2PorLitro) {
        this.rendimentoM2PorLitro = rendimentoM2PorLitro;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }
}
