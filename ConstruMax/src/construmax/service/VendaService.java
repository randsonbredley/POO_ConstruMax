package construmax.service;

import construmax.dao.ClienteDAO;
import construmax.dao.ProdutoDAO;
import construmax.dao.VendaDAO;
import construmax.exception.EstoqueInsuficienteException;
import construmax.exception.NegocioException;
import construmax.exception.RegistroNaoEncontradoException;
import construmax.exception.ValidacaoException;
import construmax.model.Cliente;
import construmax.model.Fatura;
import construmax.model.Funcionario;
import construmax.model.ItemVenda;
import construmax.model.Produto;
import construmax.model.Venda;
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
 * Regras de negócio das VENDAS (a parte mais importante do sistema).
 *
 * Ao registrar uma venda este serviço:
 *   1. valida cliente, forma de pagamento, desconto e frete;
 *   2. valida os itens (quantidade > 0, inteira quando a unidade exige, produto não vencido);
 *   3. confere o ESTOQUE de todos os itens ANTES de mexer em qualquer coisa
 *      (assim, se faltar estoque em um item, nada é alterado -> "tudo ou nada");
 *   4. dá baixa no estoque;
 *   5. emite a FATURA (número FAT-ano-id);
 *   6. grava a venda e devolve os ALERTAS de estoque mínimo.
 *
 * Editar ou excluir uma venda também acerta o estoque (devolve o que foi vendido).
 */
public class VendaService {

    private final VendaDAO vendaDAO;
    private final ProdutoDAO produtoDAO;
    private final ClienteDAO clienteDAO;
    private final Sessao sessao;

    public VendaService(VendaDAO vendaDAO, ProdutoDAO produtoDAO, ClienteDAO clienteDAO, Sessao sessao) {
        this.vendaDAO = vendaDAO;
        this.produtoDAO = produtoDAO;
        this.clienteDAO = clienteDAO;
        this.sessao = sessao;
    }

    // ------------------------------------------------------------------
    // INSERIR
    // ------------------------------------------------------------------

    public ResultadoVenda registrar(Venda venda) throws NegocioException {
        // REGRA: só quem fez login vende; o vendedor é SEMPRE o usuário logado (a tela não escolhe).
        Funcionario vendedor = sessao.exigirUsuario();
        Cliente cliente = validarCabecalho(venda);
        List<ItemVenda> itens = prepararItens(venda.getItens(), Collections.<ItemVenda>emptyList());

        // Dá baixa no estoque (lança exceção sem alterar nada se faltar produto).
        List<Produto> afetados = ajustarEstoque(Collections.<ItemVenda>emptyList(), itens);

        venda.setItens(itens);
        venda.setVendedorId(vendedor.getId());
        venda.setVendedorNome(vendedor.getNome());
        venda.setClienteNome(cliente.getNome());
        venda.setClienteDocumento(cliente.getDocumentoFormatado());
        if (venda.getData() == null) {
            venda.setData(LocalDateTime.now());
        }
        // O número da fatura usa o id que o DAO vai atribuir a esta venda.
        venda.setFatura(new Fatura(vendaDAO.getProximoId(), venda.getData()));
        vendaDAO.salvar(venda);

        return new ResultadoVenda(venda, gerarAlertas(afetados, itens));
    }

    // ------------------------------------------------------------------
    // MODIFICAR
    // ------------------------------------------------------------------

    /**
     * Atualiza uma venda existente (cliente, itens, pagamento, desconto, frete...).
     * A data e o número da fatura originais são mantidos.
     */
    public ResultadoVenda atualizar(Venda editada) throws NegocioException {
        sessao.exigirUsuario();
        Venda antiga = buscarPorId(editada.getId());
        Cliente cliente = validarCabecalho(editada);
        List<ItemVenda> itens = prepararItens(editada.getItens(), antiga.getItens());

        List<Produto> afetados = ajustarEstoque(antiga.getItens(), itens);

        editada.setItens(itens);
        editada.setClienteNome(cliente.getNome());
        editada.setClienteDocumento(cliente.getDocumentoFormatado());
        editada.setData(antiga.getData());
        editada.setFatura(antiga.getFatura());
        editada.setVendedorId(antiga.getVendedorId());       // o vendedor original é mantido
        editada.setVendedorNome(antiga.getVendedorNome().equals("-") ? null : antiga.getVendedorNome());
        vendaDAO.salvar(editada);

        return new ResultadoVenda(editada, gerarAlertas(afetados, itens));
    }

    // ------------------------------------------------------------------
    // EXCLUIR (cancelar)
    // ------------------------------------------------------------------

    /** Exclui a venda e DEVOLVE ao estoque tudo o que ela havia retirado. */
    public void excluir(Long id) throws NegocioException {
        sessao.exigirUsuario();
        Venda antiga = buscarPorId(id);
        ajustarEstoque(antiga.getItens(), Collections.<ItemVenda>emptyList());
        vendaDAO.excluir(id);
    }

    // ------------------------------------------------------------------
    // CONSULTAR / LISTAR
    // ------------------------------------------------------------------

    public Venda buscarPorId(Long id) throws RegistroNaoEncontradoException {
        Venda v = vendaDAO.buscarPorId(id);
        if (v == null) {
            throw new RegistroNaoEncontradoException("Venda não encontrada (código " + id + ").");
        }
        return v;
    }

    /** Todas as vendas, da mais recente para a mais antiga. */
    public List<Venda> listar() {
        List<Venda> lista = vendaDAO.listar();
        lista.sort(Comparator.comparing(Venda::getData).reversed());
        return lista;
    }

    /** Pesquisa por nº da fatura, cliente, documento, forma de pagamento ou produto vendido. */
    public List<Venda> pesquisar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        String t = termo.trim().toLowerCase(Locale.ROOT);
        List<Venda> resultado = new ArrayList<>();
        for (Venda v : listar()) {
            StringBuilder texto = new StringBuilder();
            texto.append(v.getFatura().getNumero()).append(' ')
                    .append(v.getClienteNome()).append(' ')
                    .append(v.getClienteDocumento()).append(' ')
                    .append(v.getVendedorNome()).append(' ')
                    .append(v.getFormaPagamento().getDescricao()).append(' ')
                    .append(Formatador.data(v.getData().toLocalDate())).append(' ');
            for (ItemVenda i : v.getItens()) {
                texto.append(i.getDescricao()).append(' ');
            }
            if (texto.toString().toLowerCase(Locale.ROOT).contains(t)) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // Métodos internos (regras)
    // ------------------------------------------------------------------

    /** Valida os dados "do cabeçalho" da venda e devolve o cliente. */
    private Cliente validarCabecalho(Venda v) throws NegocioException {
        if (v.getClienteId() == null) {
            throw new ValidacaoException("Selecione o cliente da venda.");
        }
        Cliente c = clienteDAO.buscarPorId(v.getClienteId());
        if (c == null) {
            throw new RegistroNaoEncontradoException("O cliente selecionado não existe mais.");
        }
        if (v.getFormaPagamento() == null) {
            throw new ValidacaoException("Selecione a forma de pagamento.");
        }
        BigDecimal d = v.getDescontoPercentual();
        if (d == null || d.signum() < 0 || d.compareTo(new BigDecimal("100")) > 0) {
            throw new ValidacaoException("O desconto deve estar entre 0% e 100%.");
        }
        if (!v.isEntrega()) {
            v.setFrete(BigDecimal.ZERO);
        } else if (v.getFrete() == null || v.getFrete().signum() < 0) {
            throw new ValidacaoException("O valor do frete não pode ser negativo.");
        }
        return c;
    }

    /**
     * Valida e "monta" a lista final de itens:
     *  - junta linhas repetidas do mesmo produto;
     *  - confere quantidade > 0 e inteira quando a unidade não é fracionável;
     *  - impede vender produto VENCIDO (regra do negócio de construção: cimento, tinta...);
     *  - tira a "foto" do produto (preço/custo atuais) para itens novos, mas MANTÉM
     *    o preço original dos itens que já faziam parte da venda (em caso de edição).
     */
    private List<ItemVenda> prepararItens(List<ItemVenda> brutos, List<ItemVenda> antigos) throws NegocioException {
        if (brutos == null || brutos.isEmpty()) {
            throw new ValidacaoException("Adicione pelo menos um produto à venda.");
        }
        Map<Long, BigDecimal> quantidades = new LinkedHashMap<>();
        for (ItemVenda i : brutos) {
            if (i.getQuantidade() == null || i.getQuantidade().signum() <= 0) {
                throw new ValidacaoException("A quantidade de \"" + i.getDescricao() + "\" deve ser maior que zero.");
            }
            quantidades.merge(i.getProdutoId(), i.getQuantidade(), BigDecimal::add);
        }

        List<ItemVenda> resultado = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> e : quantidades.entrySet()) {
            Produto p = produtoDAO.buscarPorId(e.getKey());
            if (p == null) {
                throw new RegistroNaoEncontradoException("Um dos produtos da venda não existe mais.");
            }
            BigDecimal qtd = e.getValue().setScale(3, RoundingMode.HALF_UP);

            if (!p.getUnidade().isFracionavel() && qtd.stripTrailingZeros().scale() > 0) {
                throw new ValidacaoException("O produto \"" + p.getNome() + "\" é vendido por "
                        + p.getUnidade().getNome().toLowerCase(Locale.ROOT) + ": use apenas quantidades inteiras.");
            }

            ItemVenda anterior = encontrar(antigos, e.getKey());
            boolean aumentou = anterior == null || qtd.compareTo(anterior.getQuantidade()) > 0;
            if (aumentou && p.isVencido()) {
                throw new ValidacaoException("O produto \"" + p.getNome() + "\" está com a validade vencida ("
                        + Formatador.data(p.getValidade()) + ") e não pode ser vendido.");
            }

            resultado.add(anterior != null ? new ItemVenda(anterior, qtd) : new ItemVenda(p, qtd));
        }
        return resultado;
    }

    private ItemVenda encontrar(List<ItemVenda> lista, Long produtoId) {
        for (ItemVenda i : lista) {
            if (i.getProdutoId().equals(produtoId)) {
                return i;
            }
        }
        return null;
    }

    /**
     * Acerta o estoque comparando os itens ANTIGOS (que serão devolvidos) com os NOVOS
     * (que serão retirados). Funciona para os 3 casos:
     *   registrar -> antigos vazio;   excluir -> novos vazio;   editar -> os dois preenchidos.
     *
     * Duas passadas: 1ª só CONFERE (se faltar estoque, lança exceção sem alterar nada);
     * 2ª APLICA e grava os produtos com uma única escrita em disco.
     */
    private List<Produto> ajustarEstoque(List<ItemVenda> antigos, List<ItemVenda> novos) throws NegocioException {
        Map<Long, BigDecimal> qtdAntiga = somarPorProduto(antigos);
        Map<Long, BigDecimal> qtdNova = somarPorProduto(novos);

        Map<Long, Boolean> ids = new LinkedHashMap<>();
        for (Long id : qtdAntiga.keySet()) {
            ids.put(id, Boolean.TRUE);
        }
        for (Long id : qtdNova.keySet()) {
            ids.put(id, Boolean.TRUE);
        }

        // 1ª passada: conferir
        for (Long id : ids.keySet()) {
            Produto p = produtoDAO.buscarPorId(id);
            if (p == null) {
                continue; // produto removido: nada a ajustar
            }
            BigDecimal devolvido = qtdAntiga.getOrDefault(id, BigDecimal.ZERO);
            BigDecimal retirado = qtdNova.getOrDefault(id, BigDecimal.ZERO);
            BigDecimal disponivel = p.getEstoqueAtual().add(devolvido);
            if (disponivel.compareTo(retirado) < 0) {
                throw new EstoqueInsuficienteException("Estoque insuficiente de \"" + p.getNome() + "\": disponível "
                        + Formatador.quantidade(disponivel) + " " + p.getUnidade().getSigla()
                        + ", solicitado " + Formatador.quantidade(retirado) + " " + p.getUnidade().getSigla() + ".");
            }
        }

        // 2ª passada: aplicar
        List<Produto> afetados = new ArrayList<>();
        for (Long id : ids.keySet()) {
            Produto p = produtoDAO.buscarPorId(id);
            if (p == null) {
                continue;
            }
            BigDecimal devolvido = qtdAntiga.getOrDefault(id, BigDecimal.ZERO);
            BigDecimal retirado = qtdNova.getOrDefault(id, BigDecimal.ZERO);
            p.setEstoqueAtual(p.getEstoqueAtual().add(devolvido).subtract(retirado));
            afetados.add(p);
        }
        produtoDAO.salvarTodos(afetados);
        return afetados;
    }

    private Map<Long, BigDecimal> somarPorProduto(List<ItemVenda> itens) {
        Map<Long, BigDecimal> mapa = new LinkedHashMap<>();
        for (ItemVenda i : itens) {
            mapa.merge(i.getProdutoId(), i.getQuantidade(), BigDecimal::add);
        }
        return mapa;
    }

    /**
     * REGRA DO ENUNCIADO: gera um ALERTA para cada produto desta venda cujo
     * estoque ficou abaixo do estoque mínimo (que é definido por produto).
     */
    private List<String> gerarAlertas(List<Produto> afetados, List<ItemVenda> itensVendidos) {
        List<String> alertas = new ArrayList<>();
        for (ItemVenda i : itensVendidos) {
            for (Produto p : afetados) {
                if (p.getId().equals(i.getProdutoId()) && p.isEstoqueBaixo()) {
                    alertas.add(p.getCodigo() + " - " + p.getNome() + ": restam "
                            + Formatador.quantidade(p.getEstoqueAtual()) + " " + p.getUnidade().getSigla()
                            + " (mínimo: " + Formatador.quantidade(p.getEstoqueMinimo()) + " "
                            + p.getUnidade().getSigla() + "). Repor o estoque!");
                }
            }
        }
        return alertas;
    }
}
