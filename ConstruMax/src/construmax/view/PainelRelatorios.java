package construmax.view;

import construmax.service.RelatorioService;
import construmax.service.RelatorioService.LinhaRanking;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tela de RELATÓRIOS: responde às perguntas gerenciais do enunciado para um mês
 * (ou para todo o período):
 *   total de vendas, produto mais/menos vendido, melhor cliente, dia com mais vendas, etc.
 */
public class PainelRelatorios extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    /** Item do filtro de período (mes == null significa "todo o período"). */
    private static final class Periodo {
        private final YearMonth mes;

        Periodo(YearMonth mes) {
            this.mes = mes;
        }

        @Override
        public String toString() {
            if (mes == null) {
                return "Todo o período";
            }
            String nome = mes.getMonth().getDisplayName(TextStyle.FULL, Formatador.PT_BR);
            return Character.toUpperCase(nome.charAt(0)) + nome.substring(1) + " de " + mes.getYear();
        }
    }

    private final transient Sistema sistema;
    private final JComboBox<Periodo> cbPeriodo = Ui.combo(new Periodo[]{new Periodo(null)});
    private boolean carregando;

    private final Kpi kpiTotal = new Kpi("Total vendido", Tema.PRIMARIA);
    private final Kpi kpiLucro = new Kpi("Lucro bruto", Tema.SUCESSO);
    private final Kpi kpiTicket = new Kpi("Ticket médio", Tema.INFO);
    private final Kpi kpiCompras = new Kpi("Total comprado", Tema.TEXTO_SUAVE);

    private final JLabel respMais = resposta();
    private final JLabel respMenos = resposta();
    private final JLabel respCliente = resposta();
    private final JLabel respDia = resposta();
    private final GraficoBarras grafico = new GraficoBarras();

    private final ModeloLista<LinhaRanking> modProdutos = modelo("Produto", "Qtd. vendida", "Faturamento");
    private final ModeloLista<LinhaRanking> modClientes = modelo("Cliente", "Compras", "Total gasto");
    private final ModeloLista<LinhaRanking> modCategorias = modelo("Categoria", "Itens", "Faturamento");
    private final ModeloLista<LinhaRanking> modPagamentos = modelo("Forma de pagamento", "Vendas", "Total");

    private final ModeloLista<LinhaRanking> modVendedores = modelo("Vendedor", "Vendas", "Total vendido");
    private final ModeloLista<LinhaRanking> modResponsaveis = modelo("Responsável", "Compras", "Total comprado");

    public PainelRelatorios(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 20, 30));

        // ---- cabeçalho + filtro de período ----
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JPanel titulos = new JPanel(new BorderLayout(0, 3));
        titulos.setOpaque(false);
        titulos.add(Ui.titulo("Relatórios"), BorderLayout.NORTH);
        titulos.add(Ui.subtitulo("Informações sobre o funcionamento da loja, por mês ou em todo o período."), BorderLayout.CENTER);
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filtro.setOpaque(false);
        JLabel lp = new JLabel("Período:");
        lp.setFont(Tema.FONTE_NEGRITO);
        lp.setForeground(Tema.TEXTO_SUAVE);
        cbPeriodo.setPreferredSize(new Dimension(220, 38));
        filtro.add(lp);
        filtro.add(cbPeriodo);
        cab.add(titulos, BorderLayout.WEST);
        cab.add(filtro, BorderLayout.EAST);
        add(cab, BorderLayout.NORTH);

        // ---- linha de KPIs ----
        JPanel linhaKpi = new JPanel(new GridLayout(1, 4, 16, 0));
        linhaKpi.setOpaque(false);
        linhaKpi.add(kpiTotal);
        linhaKpi.add(kpiLucro);
        linhaKpi.add(kpiTicket);
        linhaKpi.add(kpiCompras);

        // ---- respostas rápidas + gráfico ----
        JPanel respostas = new JPanel(new GridLayout(4, 1, 0, 10));
        respostas.setOpaque(false);
        respostas.add(blocoResposta("PRODUTO MAIS VENDIDO (por quantidade)", respMais));
        respostas.add(blocoResposta("PRODUTO MENOS VENDIDO (por quantidade)", respMenos));
        respostas.add(blocoResposta("MELHOR CLIENTE (por valor gasto)", respCliente));
        respostas.add(blocoResposta("DIA COM MAIS VENDAS (por faturamento)", respDia));
        Cartao cartaoResp = new Cartao();
        cartaoResp.setLayout(new BorderLayout(0, 10));
        cartaoResp.add(Ui.secao("Respostas rápidas"), BorderLayout.NORTH);
        cartaoResp.add(respostas, BorderLayout.CENTER);

        Cartao cartaoGrafico = new Cartao();
        cartaoGrafico.setLayout(new BorderLayout(0, 8));
        cartaoGrafico.add(Ui.secao("Faturamento por dia"), BorderLayout.NORTH);
        cartaoGrafico.add(grafico, BorderLayout.CENTER);

        // GridLayout divide a largura em partes IGUAIS (o gráfico precisa de espaço)
        JPanel linhaResp = new JPanel(new GridLayout(1, 2, 16, 0));
        linhaResp.setOpaque(false);
        linhaResp.add(cartaoResp);
        linhaResp.add(cartaoGrafico);

        // ---- rankings ----
        JPanel grade = new JPanel(new GridLayout(3, 2, 16, 16));
        grade.setOpaque(false);
        grade.add(cartaoTabela("Ranking de produtos", modProdutos));
        grade.add(cartaoTabela("Ranking de clientes", modClientes));
        grade.add(cartaoTabela("Vendas por categoria", modCategorias));
        grade.add(cartaoTabela("Vendas por forma de pagamento", modPagamentos));
        grade.add(cartaoTabela("Vendas por vendedor", modVendedores));
        grade.add(cartaoTabela("Compras por responsável", modResponsaveis));

        JPanel conteudo = new JPanel(new GridBagLayout());
        conteudo.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 16, 0);
        g.gridy = 0;
        g.weighty = 0;
        conteudo.add(linhaKpi, g);
        g.gridy = 1;
        g.weighty = 0;
        linhaResp.setPreferredSize(new Dimension(900, 330));
        conteudo.add(linhaResp, g);
        g.gridy = 2;
        g.weighty = 1;
        g.insets = new Insets(0, 0, 0, 0);
        grade.setPreferredSize(new Dimension(900, 840));
        conteudo.add(grade, g);

        add(Ui.rolagemLivre(conteudo), BorderLayout.CENTER);

        cbPeriodo.addActionListener(e -> {
            if (!carregando) {
                recalcular();
            }
        });
    }

    // ------------------------------------------------------------------

    private static JLabel resposta() {
        JLabel l = new JLabel("-");
        l.setFont(Tema.FONTE_NEGRITO.deriveFont(14f));
        l.setForeground(Tema.TEXTO);
        l.setVerticalAlignment(JLabel.TOP);
        return l;
    }

    /** Texto com quebra automática de linha (HTML com largura fixa) e caracteres especiais protegidos. */
    private static String quebra(String texto) {
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><body style='width:330px'>" + seguro + "</body></html>";
    }

    private static JPanel blocoResposta(String rotulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, Tema.PRIMARIA));
        JPanel interno = new JPanel(new BorderLayout(0, 2));
        interno.setOpaque(false);
        interno.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        JLabel r = new JLabel(rotulo);
        r.setFont(new java.awt.Font(Tema.FONTE.getFamily(), java.awt.Font.BOLD, 11));
        r.setForeground(Tema.TEXTO_SUAVE);
        interno.add(r, BorderLayout.NORTH);
        interno.add(valor, BorderLayout.CENTER);
        p.add(interno, BorderLayout.CENTER);
        return p;
    }

    private static GridBagConstraints celula(int x, double peso) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.weightx = peso;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, x == 0 ? 0 : 8, 0, x == 0 ? 8 : 0);
        return g;
    }

    private static ModeloLista<LinhaRanking> modelo(String c1, String c2, String c3) {
        return new ModeloLista<>(new String[]{c1, c2, c3},
                l -> new Object[]{l.getRotulo(), Valor.quantidade(l.getQuantidade(), ""), Valor.moeda(l.getValor())});
    }

    private static Cartao cartaoTabela(String titulo, ModeloLista<LinhaRanking> modelo) {
        javax.swing.JTable t = Ui.tabela(modelo);
        t.setRowHeight(32);
        Ui.larguras(t, 260, 90, 110);
        Cartao c = new Cartao();
        c.setLayout(new BorderLayout(0, 10));
        c.add(Ui.secao(titulo), BorderLayout.NORTH);
        c.add(Ui.rolagem(t), BorderLayout.CENTER);
        return c;
    }

    // ------------------------------------------------------------------

    /** Recarrega a lista de meses (preservando a escolha) e recalcula. */
    @Override
    public void atualizar() {
        carregando = true;
        Periodo escolhido = (Periodo) cbPeriodo.getSelectedItem();
        List<Periodo> opcoes = new ArrayList<>();
        opcoes.add(new Periodo(null));
        for (YearMonth m : sistema.relatorios.mesesComVendas()) {
            opcoes.add(new Periodo(m));
        }
        cbPeriodo.setModel(new javax.swing.DefaultComboBoxModel<>(opcoes.toArray(new Periodo[0])));
        int indice = opcoes.size() > 1 ? 1 : 0; // padrão: mês mais recente com vendas
        if (escolhido != null) {
            for (int i = 0; i < opcoes.size(); i++) {
                if (java.util.Objects.equals(opcoes.get(i).mes, escolhido.mes)) {
                    indice = i;
                }
            }
        }
        cbPeriodo.setSelectedIndex(indice);
        carregando = false;
        recalcular();
    }

    private void recalcular() {
        Periodo p = (Periodo) cbPeriodo.getSelectedItem();
        YearMonth mes = p == null ? null : p.mes;
        RelatorioService rel = sistema.relatorios;

        RelatorioService.Resumo r = rel.resumo(mes);
        kpiTotal.setValor(Formatador.moeda(r.totalVendas), r.quantidadeVendas + (r.quantidadeVendas == 1 ? " venda" : " vendas"));
        kpiLucro.setValor(Formatador.moeda(r.lucroBruto), "receita - custo das mercadorias");
        kpiTicket.setValor(Formatador.moeda(r.ticketMedio), "valor médio por venda");
        kpiCompras.setValor(Formatador.moeda(r.totalCompras), "gasto com fornecedores");

        List<LinhaRanking> produtos = rel.rankingProdutos(mes);
        List<LinhaRanking> clientes = rel.rankingClientes(mes);
        LinhaRanking melhorDia = rel.melhorDia(mes);
        String vazio = "Sem vendas no período";

        respMais.setText(quebra(produtos.isEmpty() ? vazio : texto(produtos.get(0))));
        respMenos.setText(quebra(produtos.isEmpty() ? vazio : texto(produtos.get(produtos.size() - 1))));
        respCliente.setText(quebra(clientes.isEmpty() ? vazio : clientes.get(0).getRotulo() + "  -  "
                + Formatador.moeda(clientes.get(0).getValor()) + " em " + Formatador.quantidade(clientes.get(0).getQuantidade())
                + (clientes.get(0).getQuantidade().intValue() == 1 ? " compra" : " compras")));
        respDia.setText(quebra(melhorDia == null ? vazio : melhorDia.getRotulo() + "  -  " + Formatador.moeda(melhorDia.getValor())
                + " (" + Formatador.quantidade(melhorDia.getQuantidade()) + (melhorDia.getQuantidade().intValue() == 1 ? " venda)" : " vendas)")));

        modProdutos.setItens(produtos);
        modClientes.setItens(clientes);
        modCategorias.setItens(rel.vendasPorCategoria(mes));
        modPagamentos.setItens(rel.vendasPorFormaPagamento(mes));
        modVendedores.setItens(rel.vendasPorVendedor(mes));
        modResponsaveis.setItens(rel.comprasPorResponsavel(mes));

        // gráfico: dias com venda (se for um mês, todos os dias do mês)
        List<String> rotulos = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();
        List<LinhaRanking> dias = rel.vendasPorDia(mes);
        if (mes != null && !dias.isEmpty()) {
            Map<Integer, BigDecimal> porDia = new HashMap<>();
            for (LinhaRanking l : dias) {
                porDia.put(Integer.parseInt(l.getRotulo().substring(0, 2)), l.getValor());
            }
            for (int d = 1; d <= mes.lengthOfMonth(); d++) {
                rotulos.add(String.format("%02d/%02d", d, mes.getMonthValue()));
                valores.add(porDia.getOrDefault(d, BigDecimal.ZERO));
            }
        } else {
            for (LinhaRanking l : dias) {
                rotulos.add(l.getRotulo().substring(0, 5));
                valores.add(l.getValor());
            }
        }
        grafico.setDados(rotulos, valores);
    }

    private static String texto(LinhaRanking l) {
        return l.getRotulo() + "  -  " + Formatador.quantidade(l.getQuantidade()) + " vendidos  ("
                + Formatador.moeda(l.getValor()) + ")";
    }
}
