package construmax.dao;

import construmax.exception.PersistenciaException;
import construmax.model.Fornecedor;

/** Persistência de fornecedores (arquivo dados/fornecedores.dat). */
public class FornecedorDAO extends ArquivoDAO<Fornecedor> {

    public FornecedorDAO() throws PersistenciaException {
        super("fornecedores.dat");
    }

    public Fornecedor buscarPorCnpj(String cnpjDigitos) {
        for (Fornecedor f : listar()) {
            if (f.getCnpj().equals(cnpjDigitos)) {
                return f;
            }
        }
        return null;
    }
}
