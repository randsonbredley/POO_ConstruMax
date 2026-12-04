package construmax.service;

import construmax.dao.CompraDAO;
import construmax.dao.FornecedorDAO;
import construmax.exception.NegocioException;
import construmax.exception.RegistroNaoEncontradoException;
import construmax.exception.ValidacaoException;
import construmax.model.Fornecedor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Regras de negócio dos FORNECEDORES (CRUD + pesquisa). */
public class FornecedorService {

    private final FornecedorDAO fornecedorDAO;
    private final CompraDAO compraDAO;

    public FornecedorService(FornecedorDAO fornecedorDAO, CompraDAO compraDAO) {
        this.fornecedorDAO = fornecedorDAO;
        this.compraDAO = compraDAO;
    }

    public Fornecedor salvar(Fornecedor fornecedor) throws NegocioException {
        fornecedor.validar();
        Fornecedor existente = fornecedorDAO.buscarPorCnpj(fornecedor.getCnpj());
        if (existente != null && !Objects.equals(existente.getId(), fornecedor.getId())) {
            throw new ValidacaoException("Já existe um fornecedor com este CNPJ: " + existente.getNome() + ".");
        }
        return fornecedorDAO.salvar(fornecedor);
    }

    public void excluir(Long id) throws NegocioException {
        Fornecedor f = buscarPorId(id);
        if (compraDAO.existePorFornecedor(id)) {
            throw new ValidacaoException("O fornecedor \"" + f.getNome() + "\" não pode ser excluído porque possui compras registradas.");
        }
        fornecedorDAO.excluir(id);
    }

    public Fornecedor buscarPorId(Long id) throws RegistroNaoEncontradoException {
        Fornecedor f = fornecedorDAO.buscarPorId(id);
        if (f == null) {
            throw new RegistroNaoEncontradoException("Fornecedor não encontrado (código " + id + ").");
        }
        return f;
    }

    public List<Fornecedor> listar() {
        List<Fornecedor> lista = fornecedorDAO.listar();
        lista.sort(Comparator.comparing(f -> f.getNome().toLowerCase(Locale.ROOT)));
        return lista;
    }

    public List<Fornecedor> pesquisar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        String t = termo.trim().toLowerCase(Locale.ROOT);
        List<Fornecedor> resultado = new ArrayList<>();
        for (Fornecedor f : listar()) {
            String texto = (f.getNome() + " " + f.getCnpj() + " " + f.getDocumentoFormatado() + " "
                    + f.getContato() + " " + f.getEmail() + " " + f.getTelefone()).toLowerCase(Locale.ROOT);
            if (texto.contains(t)) {
                resultado.add(f);
            }
        }
        return resultado;
    }
}
