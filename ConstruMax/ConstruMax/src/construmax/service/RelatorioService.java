package construmax.service;

import construmax.dao.CompraDAO;
import construmax.dao.VendaDAO;
import construmax.model.Compra;
import construmax.model.ItemVenda;
import construmax.model.TipoProduto;
import construmax.model.Venda;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Consultas gerenciais ("informação sobre o funcionamento da loja"), pedidas no enunciado:
 *  - Qual o total de vendas do mês?            -> totalVendas / resumoMes
 *  - Qual o produto mais / menos vendido?      -> rankingProdutos (primeiro / último)
 *  - Qual o melhor cliente?                    -> rankingClientes
 *  - Qual o dia do mês com mais vendas?        -> vendasPorDia
 *  - Extras: lucro bruto, ticket médio, vendas por forma de pagamento e por categoria.
 *
 * Todos os métodos recebem um YearMonth (mês/ano). Se for null, consideram TODO o período.
 * Só LEEM dados; nunca alteram nada.
 */
public class RelatorioService {

    /** Linha genérica de ranking: um rótulo, uma quantidade e um valor em R$. */
    public static class LinhaRanking {
        private final String rotulo;
        private final BigDecimal quantidade;
        private final BigDecimal valor;

        public LinhaRanking(String rotulo, BigDecimal quantidade, BigDecimal valor) {
            this.rotulo = rotulo;
            this.quantidade = quantidade;
            this.valor = valor;
        }

        public String getRotulo() {
            return rotulo;
        }

        public BigDecimal getQuantidade() {
            return quantidade;
        }

        public BigDecimal getValor() {
            return valor;
        }
    }

    /** Resumo numérico de um período. */
    public static class Resumo {
        public int quantidadeVendas;
        public BigDecimal totalVendas = BigDecimal.ZERO;
        public BigDecimal lucroBruto = BigDecimal.ZERO;
        public BigDecimal ticketMedio = BigDecimal.ZERO;
        public BigDecimal totalCompras = BigDecimal.ZERO;
    }

    private final VendaDAO vendaDAO;
    private final CompraDAO compraDAO;

    public RelatorioService(VendaDAO vendaDAO, CompraDAO compraDAO) {
        this.vendaDAO = vendaDAO;
        this.compraDAO = compraDAO;
    }

    /** Total vendido, lucro, ticket médio e total comprado no período. */
    public Resumo resumo(YearMonth mes) {
        Resumo r = new Resumo();
        for (Venda v : vendaDAO.listarPorMes(mes)) {
            r.quantidadeVendas++;
            r.totalVendas = r.totalVendas.add(v.getTotal());
            r.lucroBruto = r.lucroBruto.add(v.getLucroBruto());
        }
        if (r.quantidadeVendas > 0) {
            r.ticketMedio = r.totalVendas.divide(new BigDecimal(r.quantidadeVendas), 2, java.math.RoundingMode.HALF_UP);
        }
        for (Compra c : compraDAO.listarPorMes(mes)) {
            r.totalCompras = r.totalCompras.add(c.getTotal());
        }
        return r;
    }

    /**
     * Ranking de PRODUTOS por quantidade de itens vendidos (do mais para o menos vendido).
     * O 1º da lista é o "mais vendido"; o último é o "menos vendido" (entre os que tiveram venda).
     * Em empate de quantidade, desempata pelo maior faturamento.
     */
    public List<LinhaRanking> rankingProdutos(YearMonth mes) {
        Map<String, BigDecimal[]> acumulado = new LinkedHashMap<>(); // [quantidade, valor]
        for (Venda v : vendaDAO.listarPorMes(mes)) {
            for (ItemVenda i : v.getItens()) {
                BigDecimal[] a = acumulado.computeIfAbsent(i.getDescricao(),
                        k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
                a[0] = a[0].add(i.getQuantidade());
                a[1] = a[1].add(i.getTotal());
            }
        }
        return ordenar(acumulado);
    }

    /** Ranking de CLIENTES por valor gasto (o 1º é o "melhor cliente"). */
    public List<LinhaRanking> rankingClientes(YearMonth mes) {
        Map<String, BigDecimal[]> acumulado = new LinkedHashMap<>(); // [nº compras, valor]
        for (Venda v : vendaDAO.listarPorMes(mes)) {
            BigDecimal[] a = acumulado.computeIfAbsent(v.getClienteNome(),
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            a[0] = a[0].add(BigDecimal.ONE);
            a[1] = a[1].add(v.getTotal());
        }
        List<LinhaRanking> lista = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> e : acumulado.entrySet()) {
            lista.add(new LinhaRanking(e.getKey(), e.getValue()[0], e.getValue()[1]));
        }
        lista.sort(Comparator.comparing(LinhaRanking::getValor).reversed());
        return lista;
    }

    /** Total vendido em cada DIA do período (ordenado por data). Mostra o "melhor dia". */
    public List<LinhaRanking> vendasPorDia(YearMonth mes) {
        Map<String, BigDecimal[]> acumulado = new java.util.TreeMap<>(); // chave yyyy-MM-dd ordena sozinha
        for (Venda v : vendaDAO.listarPorMes(mes)) {
            BigDecimal[] a = acumulado.computeIfAbsent(v.getData().toLocalDate().toString(),
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            a[0] = a[0].add(BigDecimal.ONE);
            a[1] = a[1].add(v.getTotal());
        }
        List<LinhaRanking> lista = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> e : acumulado.entrySet()) {
            java.time.LocalDate d = java.time.LocalDate.parse(e.getKey());
            lista.add(new LinhaRanking(construmax.util.Formatador.data(d), e.getValue()[0], e.getValue()[1]));
        }
        return lista;
    }

    /** O dia com maior faturamento (null se não houver vendas). */
    public LinhaRanking melhorDia(YearMonth mes) {
        LinhaRanking melhor = null;
        for (LinhaRanking l : vendasPorDia(mes)) {
            if (melhor == null || l.getValor().compareTo(melhor.getValor()) > 0) {
                melhor = l;
            }
        }
        return melhor;
    }

    /** Faturamento por forma de pagamento. */
    public List<LinhaRanking> vendasPorFormaPagamento(YearMonth mes) {
        Map<String, BigDecimal[]> acumulado = new LinkedHashMap<>();
        for (Venda v : vendaDAO.listarPorMes(mes)) {
            BigDecimal[] a = acumulado.computeIfAbsent(v.getFormaPagamento().getDescricao(),
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            a[0] = a[0].add(BigDecimal.ONE);
            a[1] = a[1].add(v.getTotal());
        }
        return ordenar(acumulado);
    }

    /** Faturamento por categoria de produto (Material Básico, Tinta, Ferramenta...). */
    public List<LinhaRanking> vendasPorCategoria(YearMonth mes) {
        Map<String, BigDecimal[]> acumulado = new LinkedHashMap<>();
        for (Venda v : vendaDAO.listarPorMes(mes)) {
            for (ItemVenda i : v.getItens()) {
                TipoProduto t = i.getTipoProduto();
                BigDecimal[] a = acumulado.computeIfAbsent(t.getDescricao(),
                        k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
                a[0] = a[0].add(BigDecimal.ONE);
                a[1] = a[1].add(i.getTotal());
            }
        }
        return ordenar(acumulado);
    }

    /** Faturamento por VENDEDOR (maior para o menor): quantidade = nº de vendas, valor = total vendido. */
    public List<LinhaRanking> vendasPorVendedor(YearMonth mes) {
        Map<String, BigDecimal[]> acumulado = new LinkedHashMap<>();
        for (Venda v : vendaDAO.listarPorMes(mes)) {
            BigDecimal[] a = acumulado.computeIfAbsent(v.getVendedorNome().equals("-") ? "Não informado" : v.getVendedorNome(),
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            a[0] = a[0].add(BigDecimal.ONE);
            a[1] = a[1].add(v.getTotal());
        }
        return ordenarPorValor(acumulado);
    }

    /** Compras por RESPONSÁVEL (quem registrou): quantidade = nº de compras, valor = total comprado. */
    public List<LinhaRanking> comprasPorResponsavel(YearMonth mes) {
        Map<String, BigDecimal[]> acumulado = new LinkedHashMap<>();
        for (Compra c : compraDAO.listarPorMes(mes)) {
            BigDecimal[] a = acumulado.computeIfAbsent(c.getResponsavelNome().equals("-") ? "Não informado" : c.getResponsavelNome(),
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            a[0] = a[0].add(BigDecimal.ONE);
            a[1] = a[1].add(c.getTotal());
        }
        return ordenarPorValor(acumulado);
    }

    private List<LinhaRanking> ordenarPorValor(Map<String, BigDecimal[]> acumulado) {
        List<LinhaRanking> lista = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> e : acumulado.entrySet()) {
            lista.add(new LinhaRanking(e.getKey(), e.getValue()[0], e.getValue()[1]));
        }
        lista.sort(Comparator.comparing(LinhaRanking::getValor).reversed());
        return lista;
    }

    /** Meses que possuem vendas (para preencher o filtro de mês na tela), do mais recente ao mais antigo. */
    public List<YearMonth> mesesComVendas() {
        java.util.TreeSet<YearMonth> meses = new java.util.TreeSet<>(Comparator.reverseOrder());
        for (Venda v : vendaDAO.listar()) {
            meses.add(YearMonth.from(v.getData()));
        }
        return new ArrayList<>(meses);
    }

    // ------------------------------------------------------------------

    /** Converte o mapa [qtd, valor] em lista ordenada por quantidade desc., desempate por valor desc. */
    private List<LinhaRanking> ordenar(Map<String, BigDecimal[]> acumulado) {
        List<LinhaRanking> lista = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> e : acumulado.entrySet()) {
            lista.add(new LinhaRanking(e.getKey(), e.getValue()[0], e.getValue()[1]));
        }
        lista.sort(Comparator.comparing(LinhaRanking::getQuantidade).reversed()
                .thenComparing(Comparator.comparing(LinhaRanking::getValor).reversed()));
        return lista;
    }
}
