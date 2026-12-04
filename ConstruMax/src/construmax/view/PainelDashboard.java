package construmax.view;

import construmax.model.Produto;
import construmax.model.Venda;
import construmax.service.RelatorioService;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 * Painel inicial: visão geral da loja no mês atual (indicadores, gráfico de vendas por dia,
 * produtos com estoque baixo, produtos vencidos/vencendo e últimas vendas).
 */
public class PainelDashboard extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;

    private final Kpi kpiVendas = new Kpi("Vendas no mês", Tema.PRIMARIA);
    private final Kpi kpiLucro = new Kpi("Lucro bruto no mês", Tema.SUCESSO);
    private final Kpi kpiTicket = new Kpi("Ticket médio", Tema.INFO);
    private final Kpi kpiAlertas = new Kpi("Produtos em alerta", Tema.PERIGO);
    private final GraficoBarras grafico = new GraficoBarras();
    private final JLabel lblTituloGrafico = Ui.secao("Vendas por dia");

    private final ModeloLista<Produto> modeloBaixo = new ModeloLista<>(
            new String[]{"Produto", "Estoque", "Mínimo"},
            p -> new Object[]{p.getDescricaoCompleta(), Valor.quantidade(p.getEstoqueAtual(), p.getUnidade().getSigla()),
                    Valor.quantidade(p.getEstoqueMinimo(), p.getUnidade().getSigla())});
    private final ModeloLista<Produto> modeloVenc = new ModeloLista<>(
            new String[]{"Produto", "Validade", "Situação"},
            p -> new Object[]{p.getDescricaoCompleta(), Valor.data(p.getValidade()), p.isVencido() ? "Vencido"
                    : "Vence em " + ChronoUnit.DAYS.between(LocalDate.now(), p.getValidade()) + "d"});
    private final ModeloLista<Venda> modeloUltimas = new ModeloLista<>(
            new String[]{"Fatura", "Cliente", "Total"},
            v -> new Object[]{v.getFatura().getNumero(), v.getClienteNome(), Valor.moeda(v.getTotal())});

    public PainelDashboard(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(0, 18));
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 20, 30));

        JPanel cab = new JPanel(new BorderLayout(0, 3));
        cab.setOpaque(false);
        cab.add(Ui.titulo("Visão geral"), BorderLayout.NORTH);
        cab.add(Ui.subtitulo("Resumo do desempenho da loja no mês atual."), BorderLayout.CENTER);
        add(cab, BorderLayout.NORTH);

        // linha 1: indicadores
        JPanel linhaKpi = new JPanel(new GridLayout(1, 4, 16, 0));
        linhaKpi.setOpaque(false);
        linhaKpi.add(kpiVendas);
        linhaKpi.add(kpiLucro);
        linhaKpi.add(kpiTicket);
        linhaKpi.add(kpiAlertas);

        // linha 2: gráfico + estoque baixo
        Cartao cartaoGrafico = new Cartao();
        cartaoGrafico.setLayout(new BorderLayout(0, 8));
        cartaoGrafico.add(lblTituloGrafico, BorderLayout.NORTH);
        cartaoGrafico.add(grafico, BorderLayout.CENTER);

        JPanel linha2 = new JPanel(new GridBagLayout());
        linha2.setOpaque(false);
        linha2.add(cartaoGrafico, celula(0, 0.58));
        JTable tBaixo = Ui.tabela(modeloBaixo);
        Ui.larguras(tBaixo, 230, 80, 80);
        linha2.add(cartaoTabela("Estoque abaixo do mínimo", "Repor o quanto antes", tBaixo), celula(1, 0.42));

        // linha 3: validade + últimas vendas
        JPanel linha3 = new JPanel(new GridBagLayout());
        linha3.setOpaque(false);
        JTable tVenc = Ui.tabela(modeloVenc, 2);
        Ui.larguras(tVenc, 220, 90, 110);
        JTable tUltimas = Ui.tabela(modeloUltimas);
        Ui.larguras(tUltimas, 120, 190, 100);
        linha3.add(cartaoTabela("Validade", "Vencidos ou vencendo em até 30 dias", tVenc), celula(0, 0.5));
        linha3.add(cartaoTabela("Últimas vendas", "As 5 vendas mais recentes", tUltimas), celula(1, 0.5));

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
        g.weighty = 0.5;
        conteudo.add(linha2, g);
        g.gridy = 2;
        g.weighty = 0.5;
        g.insets = new Insets(0, 0, 0, 0);
        conteudo.add(linha3, g);
        conteudo.setPreferredSize(new Dimension(900, 700));

        add(Ui.rolagemLivre(conteudo), BorderLayout.CENTER);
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

    private static Cartao cartaoTabela(String titulo, String subtitulo, JTable tabela) {
        tabela.setRowHeight(32);
        Cartao c = new Cartao();
        c.setLayout(new BorderLayout(0, 10));
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(Ui.secao(titulo), BorderLayout.WEST);
        JLabel sub = new JLabel(subtitulo, JLabel.RIGHT);
        sub.setFont(Tema.FONTE_PEQUENA);
        sub.setForeground(Tema.TEXTO_SUAVE);
        cab.add(sub, BorderLayout.EAST);
        c.add(cab, BorderLayout.NORTH);
        c.add(Ui.rolagem(tabela), BorderLayout.CENTER);
        return c;
    }

    @Override
    public void atualizar() {
        YearMonth mes = YearMonth.now();
        String nomeMes = mes.getMonth().getDisplayName(TextStyle.FULL, Formatador.PT_BR) + " de " + mes.getYear();

        RelatorioService.Resumo r = sistema.relatorios.resumo(mes);
        kpiVendas.setValor(Formatador.moeda(r.totalVendas), r.quantidadeVendas + (r.quantidadeVendas == 1 ? " venda em " : " vendas em ") + nomeMes);
        kpiLucro.setValor(Formatador.moeda(r.lucroBruto), "receita das mercadorias - custo");
        kpiTicket.setValor(Formatador.moeda(r.ticketMedio), "valor médio por venda");

        List<Produto> baixos = sistema.produtos.listarEstoqueBaixo();
        kpiAlertas.setValor(String.valueOf(baixos.size()), baixos.isEmpty() ? "estoque em dia" : "abaixo do estoque mínimo");
        kpiAlertas.setCorValor(baixos.isEmpty() ? Tema.SUCESSO : Tema.PERIGO);
        modeloBaixo.setItens(baixos);
        modeloVenc.setItens(sistema.produtos.listarVencendo(30));

        List<Venda> todas = sistema.vendas.listar();
        modeloUltimas.setItens(todas.size() > 5 ? new ArrayList<>(todas.subList(0, 5)) : todas);

        // gráfico: um valor para CADA dia do mês (dias sem venda = 0)
        Map<Integer, BigDecimal> porDia = new HashMap<>();
        for (RelatorioService.LinhaRanking l : sistema.relatorios.vendasPorDia(mes)) {
            porDia.put(Integer.parseInt(l.getRotulo().substring(0, 2)), l.getValor());
        }
        List<String> rotulos = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();
        for (int d = 1; d <= mes.lengthOfMonth(); d++) {
            rotulos.add(String.format("%02d/%02d", d, mes.getMonthValue()));
            valores.add(porDia.getOrDefault(d, BigDecimal.ZERO));
        }
        lblTituloGrafico.setText("Vendas por dia - " + nomeMes);
        grafico.setDados(r.quantidadeVendas == 0 ? new ArrayList<String>() : rotulos,
                r.quantidadeVendas == 0 ? new ArrayList<BigDecimal>() : valores);
    }
}
