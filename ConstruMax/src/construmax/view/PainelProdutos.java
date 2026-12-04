package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Produto;
import construmax.model.TipoProduto;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JTable;

/** Tela de PRODUTOS: CRUD completo + filtro por categoria + status de estoque/validade. */
public class PainelProdutos extends PainelCrud<Produto> {

    private static final long serialVersionUID = 1L;
    private static final String TODAS = "Todas as categorias";

    private final transient Sistema sistema;
    private final JComboBox<Object> cbCategoria;

    public PainelProdutos(Sistema sistema) {
        super("Produtos", "Catálogo da loja: preços, estoque, validade e alertas de reposição.",
                "Novo produto", "Buscar nome, marca ou código...");
        this.sistema = sistema;

        Object[] opcoes = new Object[TipoProduto.values().length + 1];
        opcoes[0] = TODAS;
        System.arraycopy(TipoProduto.values(), 0, opcoes, 1, TipoProduto.values().length);
        cbCategoria = Ui.combo(opcoes);
        cbCategoria.setPreferredSize(new java.awt.Dimension(190, 38));

        montar();
        adicionarFiltro(cbCategoria);
        cbCategoria.addActionListener(e -> atualizar());
    }

    @Override
    protected String[] colunas() {
        // A categoria aparece no prefixo do código (MAT, TIN, FER, HEL) e no filtro acima da tabela.
        return new String[]{"Código", "Produto", "Detalhes", "Custo", "Venda", "Margem", "Estoque", "Mínimo", "Status"};
    }

    @Override
    protected int[] colunasStatus() {
        return new int[]{8};
    }

    @Override
    protected void configurarTabela(JTable t) {
        Ui.larguras(t, 104, 200, 160, 92, 92, 84, 96, 86, 118);
    }

    @Override
    protected Object[] linha(Produto p) {
        String sigla = p.getUnidade().getSigla();
        return new Object[]{p.getCodigo(), p.getDescricaoCompleta(), p.getDetalhes(),
                Valor.moeda(p.getPrecoCusto()), Valor.moeda(p.getPrecoVenda()), Valor.percentual(p.getMargemPercentual()),
                Valor.quantidade(p.getEstoqueAtual(), sigla), Valor.quantidade(p.getEstoqueMinimo(), sigla), status(p)};
    }

    /** Texto de status mostrado (e colorido) na última coluna. */
    private static String status(Produto p) {
        if (p.isVencido()) {
            return "Vencido";
        }
        if (p.isEstoqueBaixo()) {
            return "Baixo estoque";
        }
        if (p.venceEm(30)) {
            long dias = ChronoUnit.DAYS.between(LocalDate.now(), p.getValidade());
            return "Vence em " + dias + "d";
        }
        return "Normal";
    }

    @Override
    protected List<Produto> carregar(String termo) {
        List<Produto> todos = sistema.produtos.pesquisar(termo);
        Object escolha = cbCategoria == null ? TODAS : cbCategoria.getSelectedItem();
        if (!(escolha instanceof TipoProduto)) {
            return todos;
        }
        List<Produto> filtrados = new ArrayList<>();
        for (Produto p : todos) {
            if (p.getTipo() == escolha) {
                filtrados.add(p);
            }
        }
        return filtrados;
    }

    @Override
    protected void novo() {
        ProdutoDialog d = new ProdutoDialog(janela(), sistema, null);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void editar(Produto p) {
        ProdutoDialog d = new ProdutoDialog(janela(), sistema, p);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void excluir(Produto p) {
        if (!Mensagem.confirmar(this, "Excluir produto",
                "Deseja excluir \"" + p.getDescricaoCompleta() + "\"?\nEsta ação não pode ser desfeita.", "Excluir")) {
            return;
        }
        try {
            sistema.produtos.excluir(p.getId());
            atualizar();
        } catch (NegocioException e) {
            Mensagem.erro(this, e.getMessage());
        }
    }

    @Override
    protected void consultar(Produto p) {
        String s = p.getUnidade().getSigla();
        StringBuilder sb = new StringBuilder();
        sb.append("Categoria: ").append(p.getTipo().getDescricao()).append('\n');
        sb.append("Marca: ").append(p.getMarca().isEmpty() ? "-" : p.getMarca()).append('\n');
        sb.append("Especificações: ").append(p.getDetalhes()).append('\n');
        sb.append("Unidade de venda: ").append(p.getUnidade().getNome()).append('\n');
        sb.append("Preço de custo: ").append(Formatador.moeda(p.getPrecoCusto())).append('\n');
        sb.append("Preço de venda: ").append(Formatador.moeda(p.getPrecoVenda()))
                .append("  (margem ").append(Formatador.percentual(p.getMargemPercentual())).append(")\n");
        sb.append("Estoque atual: ").append(Formatador.quantidade(p.getEstoqueAtual())).append(' ').append(s).append('\n');
        sb.append("Estoque mínimo: ").append(Formatador.quantidade(p.getEstoqueMinimo())).append(' ').append(s).append('\n');
        sb.append("Situação: ").append(status(p));
        Mensagem.info(this, p.getCodigo() + " - " + p.getNome(), sb.toString());
    }
}
