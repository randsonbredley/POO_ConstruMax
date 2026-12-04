package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Formatador;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Material básico de obra: cimento, areia, brita, tijolo, cal, argamassa, vergalhão...
 *
 * Atributos próprios:
 *  - pesoUnidadeKg: peso de cada unidade (ex.: saco de cimento = 50 kg) -> útil para o frete;
 *  - validade: cimento, cal e argamassa VENCEM (opcional; areia e tijolo não têm).
 */
public class MaterialBasico extends Produto {

    private static final long serialVersionUID = 1L;

    private BigDecimal pesoUnidadeKg = BigDecimal.ZERO;
    private LocalDate validade; // pode ser null

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.MATERIAL_BASICO;
    }

    @Override
    public LocalDate getValidade() {
        return validade;
    }

    @Override
    public String getDetalhes() {
        StringBuilder sb = new StringBuilder();
        if (pesoUnidadeKg != null && pesoUnidadeKg.signum() > 0) {
            sb.append("Peso: ").append(Formatador.quantidade(pesoUnidadeKg)).append(" kg/").append(getUnidade().getSigla());
        }
        if (validade != null) {
            if (sb.length() > 0) {
                sb.append(" • ");
            }
            sb.append("Validade: ").append(Formatador.data(validade));
        }
        return sb.length() == 0 ? "-" : sb.toString();
    }

    @Override
    protected void validarEspecifico() throws ValidacaoException {
        if (pesoUnidadeKg == null || pesoUnidadeKg.signum() < 0) {
            throw new ValidacaoException("O peso por unidade não pode ser negativo.");
        }
    }

    public BigDecimal getPesoUnidadeKg() {
        return pesoUnidadeKg;
    }

    public void setPesoUnidadeKg(BigDecimal pesoUnidadeKg) {
        this.pesoUnidadeKg = pesoUnidadeKg;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }
}
