package construmax.service;

import construmax.dao.CompraDAO;
import construmax.dao.ProdutoDAO;
import construmax.dao.VendaDAO;
import construmax.exception.NegocioException;
import construmax.exception.RegistroNaoEncontradoException;
import construmax.exception.ValidacaoException;
import construmax.model.Produto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Regras de negócio dos PRODUTOS.
 *
 * Papel da camada de serviço: a tela (view) nunca fala direto com o DAO.
 * Ela pede ao service, que VALIDA, aplica as regras e só então manda o DAO gravar.
 * CRUD de produto: salvar (inserir/modificar), excluir, buscarPorId (consultar),
 * listar e pesquisar.
 */
public class ProdutoService {

    private final ProdutoDAO produtoDAO;
    private final VendaDAO vendaDAO;
    private final CompraDAO compraDAO;

    public ProdutoService(ProdutoDAO produtoDAO, VendaDAO vendaDAO, CompraDAO compraDAO) {
        this.produtoDAO = produtoDAO;
        this.vendaDAO = vendaDAO;
        this.compraDAO = compraDAO;
    }

    /** INSERIR (id == null) ou MODIFICAR (id preenchido). */
    public Produto salvar(Produto produto) throws NegocioException {
        produto.validar();

        // Regra: não pode haver dois produtos com mesmo nome E mesma marca.
        for (Produto outro : produtoDAO.listar()) {
            boolean mesmoRegistro = Objects.equals(outro.getId(), produto.getId());
            if (!mesmoRegistro
                    && outro.getNome().equalsIgnoreCase(produto.getNome())
                    && outro.getMarca().equalsIgnoreCase(produto.getMarca())) {
                throw new ValidacaoException("Já existe um produto com este nome e marca (código " + outro.getCodigo() + ").");
            }
        }
        return produtoDAO.salvar(produto);
    }

    /** EXCLUIR. Regra: produto que já aparece em vendas ou compras não pode ser apagado. */
    public void excluir(Long id) throws NegocioException {
        Produto p = buscarPorId(id);
        if (vendaDAO.existePorProduto(id)) {
            throw new ValidacaoException("O produto \"" + p.getNome() + "\" não pode ser excluído porque já foi vendido.\n"
                    + "(Isso preserva o histórico de vendas e faturas.)");
        }
        if (compraDAO.existePorProduto(id)) {
            throw new ValidacaoException("O produto \"" + p.getNome() + "\" não pode ser excluído porque possui compras registradas.");
        }
        produtoDAO.excluir(id);
    }

    /** CONSULTAR por código. */
    public Produto buscarPorId(Long id) throws RegistroNaoEncontradoException {
        Produto p = produtoDAO.buscarPorId(id);
        if (p == null) {
            throw new RegistroNaoEncontradoException("Produto não encontrado (código " + id + ").");
        }
        return p;
    }

    /** LISTAR todos, em ordem alfabética. */
    public List<Produto> listar() {
        List<Produto> lista = produtoDAO.listar();
        lista.sort(Comparator.comparing(p -> p.getNome().toLowerCase(Locale.ROOT)));
        return lista;
    }

    /** CONSULTAR por texto: procura no nome, marca, código, tipo e detalhes. */
    public List<Produto> pesquisar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        String t = termo.trim().toLowerCase(Locale.ROOT);
        List<Produto> resultado = new ArrayList<>();
        for (Produto p : listar()) {
            String texto = (p.getCodigo() + " " + p.getNome() + " " + p.getMarca() + " "
                    + p.getTipo().getDescricao() + " " + p.getDetalhes()).toLowerCase(Locale.ROOT);
            if (texto.contains(t)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /** Produtos com estoque ABAIXO do mínimo (precisam de reposição). */
    public List<Produto> listarEstoqueBaixo() {
        List<Produto> resultado = new ArrayList<>();
        for (Produto p : listar()) {
            if (p.isEstoqueBaixo()) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /** Produtos já vencidos ou que vencem nos próximos 'dias' dias. */
    public List<Produto> listarVencendo(int dias) {
        List<Produto> resultado = new ArrayList<>();
        for (Produto p : listar()) {
            if (p.venceEm(dias)) {
                resultado.add(p);
            }
        }
        resultado.sort(Comparator.comparing(Produto::getValidade));
        return resultado;
    }

    public int contar() {
        return produtoDAO.contar();
    }
}
