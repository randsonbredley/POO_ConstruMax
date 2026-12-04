package construmax.dao;

import construmax.exception.PersistenciaException;
import construmax.model.Cliente;

/** Persistência de clientes (arquivo dados/clientes.dat). */
public class ClienteDAO extends ArquivoDAO<Cliente> {

    public ClienteDAO() throws PersistenciaException {
        super("clientes.dat");
    }

    /** Procura um cliente pelo documento (somente dígitos). Usado para impedir duplicidade. */
    public Cliente buscarPorDocumento(String documentoDigitos) {
        for (Cliente c : listar()) {
            if (c.getDocumento().equals(documentoDigitos)) {
                return c;
            }
        }
        return null;
    }
}
