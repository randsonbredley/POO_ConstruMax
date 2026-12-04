package construmax.service;

import construmax.dao.ClienteDAO;
import construmax.dao.VendaDAO;
import construmax.exception.NegocioException;
import construmax.exception.RegistroNaoEncontradoException;
import construmax.exception.ValidacaoException;
import construmax.model.Cliente;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Regras de negócio dos CLIENTES (CRUD + pesquisa). */
public class ClienteService {

    private final ClienteDAO clienteDAO;
    private final VendaDAO vendaDAO;

    public ClienteService(ClienteDAO clienteDAO, VendaDAO vendaDAO) {
        this.clienteDAO = clienteDAO;
        this.vendaDAO = vendaDAO;
    }

    /** INSERIR ou MODIFICAR. Regra: não pode haver dois clientes com o mesmo CPF/CNPJ. */
    public Cliente salvar(Cliente cliente) throws NegocioException {
        cliente.validar();
        Cliente existente = clienteDAO.buscarPorDocumento(cliente.getDocumento());
        if (existente != null && !Objects.equals(existente.getId(), cliente.getId())) {
            throw new ValidacaoException("Já existe um cliente cadastrado com este documento: " + existente.getNome() + ".");
        }
        return clienteDAO.salvar(cliente);
    }

    /** EXCLUIR. Regra: cliente com vendas registradas não pode ser apagado. */
    public void excluir(Long id) throws NegocioException {
        Cliente c = buscarPorId(id);
        if (vendaDAO.existePorCliente(id)) {
            throw new ValidacaoException("O cliente \"" + c.getNome() + "\" não pode ser excluído porque possui vendas registradas.");
        }
        clienteDAO.excluir(id);
    }

    public Cliente buscarPorId(Long id) throws RegistroNaoEncontradoException {
        Cliente c = clienteDAO.buscarPorId(id);
        if (c == null) {
            throw new RegistroNaoEncontradoException("Cliente não encontrado (código " + id + ").");
        }
        return c;
    }

    public List<Cliente> listar() {
        List<Cliente> lista = clienteDAO.listar();
        lista.sort(Comparator.comparing(c -> c.getNome().toLowerCase(Locale.ROOT)));
        return lista;
    }

    public List<Cliente> pesquisar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        String t = termo.trim().toLowerCase(Locale.ROOT);
        List<Cliente> resultado = new ArrayList<>();
        for (Cliente c : listar()) {
            String texto = (c.getNome() + " " + c.getDocumento() + " " + c.getDocumentoFormatado() + " "
                    + c.getEmail() + " " + c.getTelefone() + " " + c.getTipo().getDescricao()).toLowerCase(Locale.ROOT);
            if (texto.contains(t)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public int contar() {
        return clienteDAO.contar();
    }
}
