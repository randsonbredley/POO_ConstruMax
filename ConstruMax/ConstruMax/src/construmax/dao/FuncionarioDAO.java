package construmax.dao;

import construmax.exception.PersistenciaException;
import construmax.model.Funcionario;

/** Persistência de funcionários (arquivo dados/funcionarios.dat). */
public class FuncionarioDAO extends ArquivoDAO<Funcionario> {

    public FuncionarioDAO() throws PersistenciaException {
        super("funcionarios.dat");
    }

    /** Procura pelo login (já em minúsculas). */
    public Funcionario buscarPorLogin(String login) {
        for (Funcionario f : listar()) {
            if (f.getLogin().equals(login)) {
                return f;
            }
        }
        return null;
    }

    public Funcionario buscarPorCpf(String cpfDigitos) {
        if (cpfDigitos == null || cpfDigitos.isEmpty()) {
            return null;
        }
        for (Funcionario f : listar()) {
            if (f.getCpf().equals(cpfDigitos)) {
                return f;
            }
        }
        return null;
    }
}
