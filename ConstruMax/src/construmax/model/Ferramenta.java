package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Validador;

/**
 * Ferramentas manuais e elétricas (furadeira, martelo, trena...).
 * Atributos próprios: voltagem/alimentação e garantia em meses.
 */
public class Ferramenta extends Produto {

    private static final long serialVersionUID = 1L;

    private String voltagem = "Manual";
    private int garantiaMeses;

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.FERRAMENTA;
    }

    @Override
    public String getDetalhes() {
        return voltagem + " • Garantia: " + (garantiaMeses == 0 ? "sem garantia" : garantiaMeses + " meses");
    }

    @Override
    protected void validarEspecifico() throws ValidacaoException {
        if (Validador.vazio(voltagem)) {
            throw new ValidacaoException("Informe a voltagem/alimentação da ferramenta.");
        }
        if (garantiaMeses < 0 || garantiaMeses > 120) {
            throw new ValidacaoException("A garantia deve estar entre 0 e 120 meses.");
        }
    }

    public String getVoltagem() {
        return voltagem;
    }

    public void setVoltagem(String voltagem) {
        this.voltagem = voltagem;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public void setGarantiaMeses(int garantiaMeses) {
        this.garantiaMeses = garantiaMeses;
    }
}
