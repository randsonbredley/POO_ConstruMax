package construmax.service;

import construmax.dao.CompraDAO;
import construmax.dao.FornecedorDAO;
import construmax.dao.ProdutoDAO;
import construmax.exception.EstoqueInsuficienteException;
import construmax.exception.NegocioException;
import construmax.exception.RegistroNaoEncontradoException;
import construmax.exception.ValidacaoException;
import construmax.model.Compra;
import construmax.model.Fornecedor;
import construmax.model.Funcionario;
import construmax.model.ItemCompra;
import construmax.model.Produto;
import construmax.util.Formatador;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Regras de negócio das COMPRAS (reposição de estoque junto aos fornecedores).
 *
 * - Registrar compra: AUMENTA o estoque e atualiza o preço de custo do produto
 *   para o valor pago na compra mais recente.
 * - Modificar/excluir compra: acerta o estoque de volta. Se parte da mercadoria
 *   já foi vendida e o estoque ficaria negativo, a operação é recusada.
 */
public class CompraService {

    private final CompraDAO compraDAO;
    private final ProdutoDAO produtoDAO;
    private final FornecedorDAO fornecedorDAO;
    private final Sessao sessao;

    public CompraService(CompraDAO compraDAO, ProdutoDAO produtoDAO, FornecedorDAO fornecedorDAO, Sessao sessao) {
        this.compraDAO = compraDAO;
        this.produtoDAO = produtoDAO;
        this.fornecedorDAO = fornecedorDAO;
        this.sessao = sessao;
    }

    // ------------------------------------------------------------------
    // INSERIR
    // ------------------------------------------------------------------

    public Compra registrar(Compra compra) throws NegocioException {
        Funcionario responsavel = sessao.exigirUsuario(); // quem registra a compra fica gravado
        Fornecedor f = validarCabecalho(compra);
        List<ItemCompra> itens = prepararItens(compra.getItens());

        List<Produto> afetados = ajustarEstoque(Collections.<ItemCompra>emptyList(), itens);

        // Atualiza o custo de cada produto com o valor desta compra.
        for (ItemCompra i : itens) {
            for (Produto p : afetados) {
                if (p.getId().equals(i.getProdutoId())) {
                    p.setPrecoCusto(i.getCustoUnitario());
                }
            }
        }
        produtoDAO.salvarTodos(afetados);

        compra.setItens(itens);
        compra.setFornecedorNome(f.getNome());
        compra.setResponsavelId(responsavel.getId());
        compra.setResponsavelNome(responsavel.getNome());
        if (compra.getData() == null) {
            compra.setData(LocalDateTime.now());
        }
        return compraDAO.salvar(compra);
    }

    // ------------------------------------------------------------------
    // MODIFICAR
    // ------------------------------------------------------------------

    public Compra atualizar(Compra editada) throws NegocioException {
        sessao.exigirUsuario();
        Compra antiga = buscarPorId(editada.getId());
        Fornecedor f = validarCabecalho(editada);
        List<ItemCompra> itens = prepararItens(editada.getItens());

        ajustarEstoque(antiga.getItens(), itens);

        editada.setItens(itens);
        editada.setFornecedorNome(f.getNome());
        editada.setData(antiga.getData());
        editada.setResponsavelId(antiga.getResponsavelId());   // o responsável original é mantido
        editada.setResponsavelNome(antiga.getResponsavelNome().equals("-") ? null : antiga.getResponsavelNome());
        return compraDAO.salvar(editada);
    }

    // ------------------------------------------------------------------
    // EXCLUIR
    // ------------------------------------------------------------------

    /** Exclui a compra e RETIRA do estoque o que ela havia colocado. */
    public void excluir(Long id) throws NegocioException {
        sessao.exigirUsuario();
        Compra antiga = buscarPorId(id);
        ajustarEstoque(antiga.getItens(), Collections.<ItemCompra>emptyList());
        compraDAO.excluir(id);
    }

    // ------------------------------------------------------------------
    // CONSULTAR / LISTAR
    // ------------------------------------------------------------------

    public Compra buscarPorId(Long id) throws RegistroNaoEncontradoException {
        Compra c = compraDAO.buscarPorId(id);
        if (c == null) {
            throw new RegistroNaoEncontradoException("Compra não encontrada (código " + id + ").");
        }
        return c;
    }

    public List<Compra> listar() {
        List<Compra> lista = compraDAO.listar();
        lista.sort(Comparator.comparing(Compra::getData).reversed());
        return lista;
    }

    public List<Compra> pesquisar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        String t = termo.trim().toLowerCase(Locale.ROOT);
        List<Compra> resultado = new ArrayList<>();
        for (Compra c : listar()) {
            StringBuilder texto = new StringBuilder();
            texto.append(c.getId()).append(' ').append(c.getFornecedorNome()).append(' ')
                    .append(c.getNumeroNotaFiscal()).append(' ')
                    .append(c.getResponsavelNome()).append(' ')
                    .append(Formatador.data(c.getData().toLocalDate())).append(' ');
            for (ItemCompra i : c.getItens()) {
                texto.append(i.getDescricao()).append(' ');
            }
            if (texto.toString().toLowerCase(Locale.ROOT).contains(t)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // Métodos internos
    // ------------------------------------------------------------------

    private Fornecedor validarCabecalho(Compra c) throws NegocioException {
        if (c.getFornecedorId() == null) {
            throw new ValidacaoException("Selecione o fornecedor.");
        }
        Fornecedor f = fornecedorDAO.buscarPorId(c.getFornecedorId());
        if (f == null) {
            throw new RegistroNaoEncontradoException("O fornecedor selecionado não existe mais.");
        }
        return f;
    }

    private List<ItemCompra> prepararItens(List<ItemCompra> brutos) throws NegocioException {
        if (brutos == null || brutos.isEmpty()) {
            throw new ValidacaoException("Adicione pelo menos um produto à compra.");
        }
        // Junta repetidos do mesmo produto somando quantidades (mantém o último custo informado).
        Map<Long, ItemCompra> mapa = new LinkedHashMap<>();
        for (ItemCompra i : brutos) {
            if (i.getQuantidade() == null || i.getQuantidade().signum() <= 0) {
                throw new ValidacaoException("A quantidade de \"" + i.getDescricao() + "\" deve ser maior que zero.");
            }
            if (i.getCustoUnitario() == null || i.getCustoUnitario().signum() <= 0) {
                throw new ValidacaoException("O custo unitário de \"" + i.getDescricao() + "\" deve ser maior que zero.");
            }
            Produto p = produtoDAO.buscarPorId(i.getProdutoId());
            if (p == null) {
                throw new RegistroNaoEncontradoException("Um dos produtos da compra não existe mais.");
            }
            if (!p.getUnidade().isFracionavel() && i.getQuantidade().stripTrailingZeros().scale() > 0) {
                throw new ValidacaoException("O produto \"" + p.getNome() + "\" só aceita quantidades inteiras.");
            }
            ItemCompra existente = mapa.get(i.getProdutoId());
            BigDecimal qtd = i.getQuantidade().setScale(3, RoundingMode.HALF_UP);
            if (existente == null) {
                mapa.put(i.getProdutoId(), new ItemCompra(p, qtd, i.getCustoUnitario()));
            } else {
                mapa.put(i.getProdutoId(),
                        new ItemCompra(p, existente.getQuantidade().add(qtd), i.getCustoUnitario()));
            }
        }
        return new ArrayList<>(mapa.values());
    }

    /**
     * Estoque novo = estoque atual - quantidade das compras antigas + quantidade das novas.
     * Se algum produto ficar negativo (porque a mercadoria já foi vendida), recusa a operação.
     */
    private List<Produto> ajustarEstoque(List<ItemCompra> antigos, List<ItemCompra> novos) throws NegocioException {
        Map<Long, BigDecimal> qtdAntiga = somarPorProduto(antigos);
        Map<Long, BigDecimal> qtdNova = somarPorProduto(novos);

        Map<Long, Boolean> ids = new LinkedHashMap<>();
        for (Long id : qtdAntiga.keySet()) {
            ids.put(id, Boolean.TRUE);
        }
        for (Long id : qtdNova.keySet()) {
            ids.put(id, Boolean.TRUE);
        }

        for (Long id : ids.keySet()) { // 1ª passada: conferir
            Produto p = produtoDAO.buscarPorId(id);
            if (p == null) {
                continue;
            }
            BigDecimal resultado = p.getEstoqueAtual()
                    .subtract(qtdAntiga.getOrDefault(id, BigDecimal.ZERO))
                    .add(qtdNova.getOrDefault(id, BigDecimal.ZERO));
            if (resultado.signum() < 0) {
                throw new EstoqueInsuficienteException("Operação recusada: parte da mercadoria de \"" + p.getNome()
                        + "\" já foi vendida e o estoque ficaria negativo (" + Formatador.quantidade(resultado)
                        + " " + p.getUnidade().getSigla() + ").");
            }
        }

        List<Produto> afetados = new ArrayList<>(); // 2ª passada: aplicar
        for (Long id : ids.keySet()) {
            Produto p = produtoDAO.buscarPorId(id);
            if (p == null) {
                continue;
            }
            p.setEstoqueAtual(p.getEstoqueAtual()
                    .subtract(qtdAntiga.getOrDefault(id, BigDecimal.ZERO))
                    .add(qtdNova.getOrDefault(id, BigDecimal.ZERO)));
            afetados.add(p);
        }
        produtoDAO.salvarTodos(afetados);
        return afetados;
    }

    private Map<Long, BigDecimal> somarPorProduto(List<ItemCompra> itens) {
        Map<Long, BigDecimal> mapa = new LinkedHashMap<>();
        for (ItemCompra i : itens) {
            mapa.merge(i.getProdutoId(), i.getQuantidade(), BigDecimal::add);
        }
        return mapa;
    }
}
