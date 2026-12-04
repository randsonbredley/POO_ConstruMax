package construmax.dao;

import construmax.exception.PersistenciaException;
import construmax.model.ItemVenda;
import construmax.model.Venda;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Persistência de vendas (arquivo dados/vendas.dat) com consultas específicas. */
public class VendaDAO extends ArquivoDAO<Venda> {

    public VendaDAO() throws PersistenciaException {
        super("vendas.dat");
    }

    /** Vendas de um mês/ano. Se 'mes' for null, devolve todas. */
    public List<Venda> listarPorMes(YearMonth mes) {
        List<Venda> resultado = new ArrayList<>();
        for (Venda v : listar()) {
            if (mes == null || YearMonth.from(v.getData()).equals(mes)) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    /** Existe alguma venda para este cliente? (impede excluir cliente com histórico) */
    public boolean existePorCliente(Long clienteId) {
        for (Venda v : listar()) {
            if (clienteId.equals(v.getClienteId())) {
                return true;
            }
        }
        return false;
    }

    /** Existe alguma venda feita por este vendedor? (impede excluir funcionário com histórico) */
    public boolean existePorVendedor(Long funcionarioId) {
        for (Venda v : listar()) {
            if (funcionarioId.equals(v.getVendedorId())) {
                return true;
            }
        }
        return false;
    }

    /** Existe alguma venda contendo este produto? (impede excluir produto com histórico) */
    public boolean existePorProduto(Long produtoId) {
        for (Venda v : listar()) {
            for (ItemVenda i : v.getItens()) {
                if (produtoId.equals(i.getProdutoId())) {
                    return true;
                }
            }
        }
        return false;
    }
}
