package construmax.dao;

import construmax.exception.PersistenciaException;
import construmax.model.Compra;
import construmax.model.ItemCompra;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Persistência de compras (arquivo dados/compras.dat). */
public class CompraDAO extends ArquivoDAO<Compra> {

    public CompraDAO() throws PersistenciaException {
        super("compras.dat");
    }

    public List<Compra> listarPorMes(YearMonth mes) {
        List<Compra> resultado = new ArrayList<>();
        for (Compra c : listar()) {
            if (mes == null || YearMonth.from(c.getData()).equals(mes)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public boolean existePorFornecedor(Long fornecedorId) {
        for (Compra c : listar()) {
            if (fornecedorId.equals(c.getFornecedorId())) {
                return true;
            }
        }
        return false;
    }

    public boolean existePorResponsavel(Long funcionarioId) {
        for (Compra c : listar()) {
            if (funcionarioId.equals(c.getResponsavelId())) {
                return true;
            }
        }
        return false;
    }

    public boolean existePorProduto(Long produtoId) {
        for (Compra c : listar()) {
            for (ItemCompra i : c.getItens()) {
                if (produtoId.equals(i.getProdutoId())) {
                    return true;
                }
            }
        }
        return false;
    }
}
