package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Validador;

/**
 * Tubos, conexões, fios, disjuntores, tomadas, caixas d'água...
 * Atributos próprios: linha (hidráulica ou elétrica), especificação
 * (bitola do tubo, seção do fio, amperagem) e norma técnica (ABNT NBR).
 */
public class MaterialHidraulicoEletrico extends Produto {

    private static final long serialVersionUID = 1L;

    private String linha = "Hidráulica";      // "Hidráulica" ou "Elétrica"
    private String especificacao = "";        // ex.: "25 mm", "2,5 mm²", "32 A"
    private String normaTecnica = "";         // ex.: "NBR 5410" (opcional)

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.HIDRAULICA_ELETRICA;
    }

    @Override
    public String getDetalhes() {
        return linha + " • " + especificacao + (Validador.vazio(normaTecnica) ? "" : " • " + normaTecnica);
    }

    @Override
    protected void validarEspecifico() throws ValidacaoException {
        if (Validador.vazio(linha)) {
            throw new ValidacaoException("Selecione a linha (Hidráulica ou Elétrica).");
        }
        if (Validador.vazio(especificacao)) {
            throw new ValidacaoException("Informe a especificação (bitola, seção, amperagem...).");
        }
    }

    public String getLinha() {
        return linha;
    }

    public void setLinha(String linha) {
        this.linha = linha;
    }

    public String getEspecificacao() {
        return especificacao;
    }

    public void setEspecificacao(String especificacao) {
        this.especificacao = especificacao == null ? "" : especificacao.trim();
    }

    public String getNormaTecnica() {
        return normaTecnica;
    }

    public void setNormaTecnica(String normaTecnica) {
        this.normaTecnica = normaTecnica == null ? "" : normaTecnica.trim();
    }
}
