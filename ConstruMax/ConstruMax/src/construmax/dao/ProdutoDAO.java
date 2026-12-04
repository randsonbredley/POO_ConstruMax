package construmax.dao;

import construmax.exception.PersistenciaException;
import construmax.model.Produto;

/** Persistência de produtos (arquivo dados/produtos.dat). */
public class ProdutoDAO extends ArquivoDAO<Produto> {

    public ProdutoDAO() throws PersistenciaException {
        super("produtos.dat");
    }
}
