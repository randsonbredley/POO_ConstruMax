package construmax.view;

import construmax.exception.NegocioException;
import construmax.exception.ValidacaoException;
import construmax.model.Compra;
import construmax.model.Fornecedor;
import construmax.model.ItemCompra;
import construmax.model.Produto;
import construmax.service.Sistema;
import construmax.util.Copia;
import construmax.util.Formatador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Janela de COMPRA (reposição de estoque): escolhe o fornecedor, informa nota fiscal
 * e adiciona produtos com quantidade e custo unitário. Ao salvar, o estoque AUMENTA.
 */
public class CompraDialog extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Compra editando;

    private final JComboBox<Fornecedor> cbFornecedor;
    private final JTextField tfNota = Ui.campo();
    private final JTextField tfObs = Ui.campo();

    private final JComboBox<Produto> cbProduto;
    private final JTextField tfQtd = Ui.campo(6);
    private final JTextField tfCusto = Ui.campo(8);

    private final transient List<ItemCompra> itens = new ArrayList<>();
    private final ModeloLista<ItemCompra> modeloItens;
    private final JTable tabItens;
    private final JLabel lblTotal = new JLabel("R$ 0,00", JLabel.RIGHT);

    public CompraDialog(Window dono, Sistema sistema, Compra existente) {
        super(dono, existente == null ? "Nova compra" : "Editar compra");
        this.sistema = sistema;
        this.editando = existente == null ? null : Copia.profunda(existente);

        cbFornecedor = Ui.combo(sistema.fornecedores.listar());
        cbFornecedor.setRenderer(new RenderizadorEntidades());
        cbProduto = Ui.combo(sistema.produtos.listar());
        cbProduto.setRenderer(new RenderizadorEntidades());

        modeloItens = new ModeloLista<>(new String[]{"Produto", "Qtd.", "Custo", "Total"}, i -> new Object[]{
                i.getDescricao(), Valor.quantidade(i.getQuantidade(), i.getUnidade().getSigla()),
                Valor.moeda(i.getCustoUnitario()), Valor.moeda(i.getTotal())});
        tabItens = Ui.tabela(modeloItens);
        Ui.larguras(tabItens, 300, 100, 100, 110);

        Botao btnAdd = new Botao("Adicionar", Botao.Estilo.PRIMARIO, new Icone(Icone.Tipo.MAIS, 16, Tema.BRANCO));
        Botao btnRemover = new Botao("Remover item selecionado", Botao.Estilo.SECUNDARIO,
                new Icone(Icone.Tipo.LIXEIRA, 16, Tema.PERIGO));
        btnAdd.addActionListener(e -> adicionarItem());
        btnRemover.addActionListener(e -> removerItem());
        cbProduto.addActionListener(e -> sugerirCusto());
        tfQtd.setText("1");

        // dados do documento (fornecedor / NF)
        Ui.Grade cab = new Ui.Grade();
        cab.adicionar("Fornecedor *", cbFornecedor, 0, 0, 2);
        cab.adicionar("Nº da nota fiscal", tfNota, 0, 1, 1);
        cab.adicionar("Observação", tfObs, 1, 1, 1);

        // linha de adição de item
        JPanel linhaAdd = new JPanel(new GridBagLayout());
        linhaAdd.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 8);
        g.weightx = 1;
        linhaAdd.add(Ui.comRotulo("Produto", cbProduto), g);
        g.weightx = 0;
        linhaAdd.add(Ui.comRotulo("Quantidade", tfQtd), g);
        linhaAdd.add(Ui.comRotulo("Custo unit. (R$)", tfCusto), g);
        g.insets = new Insets(18, 0, 0, 0);
        g.anchor = GridBagConstraints.SOUTH;
        linhaAdd.add(btnAdd, g);

        lblTotal.setFont(Tema.FONTE_KPI.deriveFont(java.awt.Font.BOLD, 20f));
        lblTotal.setForeground(Tema.PRIMARIA_ESCURA);
        JLabel rotTotal = new JLabel("Total da compra:  ");
        rotTotal.setFont(Tema.FONTE_SECAO);
        JPanel rodapeItens = new JPanel(new BorderLayout());
        rodapeItens.setOpaque(false);
        rodapeItens.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JPanel esq = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        esq.setOpaque(false);
        esq.add(btnRemover);
        JPanel dir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        dir.setOpaque(false);
        dir.add(rotTotal);
        dir.add(lblTotal);
        rodapeItens.add(esq, BorderLayout.WEST);
        rodapeItens.add(dir, BorderLayout.EAST);

        Cartao cartao = new Cartao();
        cartao.setLayout(new BorderLayout(0, 10));
        JPanel topo = new JPanel(new BorderLayout(0, 4));
        topo.setOpaque(false);
        topo.add(cab, BorderLayout.NORTH);
        JPanel secaoItens = new JPanel(new BorderLayout(0, 6));
        secaoItens.setOpaque(false);
        secaoItens.setBorder(BorderFactory.createEmptyBorder(6, 6, 0, 6));
        secaoItens.add(Ui.secao("Itens da compra"), BorderLayout.NORTH);
        secaoItens.add(linhaAdd, BorderLayout.CENTER);
        topo.add(secaoItens, BorderLayout.CENTER);
        cartao.add(topo, BorderLayout.NORTH);
        cartao.add(Ui.rolagem(tabItens), BorderLayout.CENTER);
        cartao.add(rodapeItens, BorderLayout.SOUTH);

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setOpaque(false);
        conteudo.add(cartao, BorderLayout.CENTER);
        conteudo.setPreferredSize(new Dimension(820, 560));

        if (editando != null) {
            Fornecedor f = null;
            try {
                f = sistema.fornecedores.buscarPorId(editando.getFornecedorId());
            } catch (NegocioException ex) {
                // fornecedor removido: segue sem seleção
            }
            cbFornecedor.setSelectedItem(f);
            tfNota.setText(editando.getNumeroNotaFiscal());
            tfObs.setText(editando.getObservacao());
            itens.addAll(editando.getItens());
        }
        sugerirCusto();
        atualizarTabela();

        montar(editando == null ? "Nova compra" : "Editar compra #" + editando.getId(),
                (editando == null
                        ? "Responsável: " + sistema.sessao.getUsuario().getNome()
                        : "Responsável: " + editando.getResponsavelNome())
                        + "  •  Ao salvar, o estoque aumenta e o custo passa a ser o valor pago.",
                conteudo, editando == null ? "Registrar compra" : "Salvar alterações");
    }

    /** Ao escolher um produto, preenche o custo com o último custo conhecido. */
    private void sugerirCusto() {
        Produto p = (Produto) cbProduto.getSelectedItem();
        if (p != null) {
            tfCusto.setText(p.getPrecoCusto().toPlainString().replace('.', ','));
        }
    }

    private void adicionarItem() {
        Produto p = (Produto) cbProduto.getSelectedItem();
        if (p == null) {
            Mensagem.aviso(this, "Produto", "Selecione um produto.");
            return;
        }
        BigDecimal q;
        BigDecimal custo;
        try {
            q = Formatador.lerDecimal(tfQtd.getText(), "Quantidade");
            custo = Formatador.lerDecimal(tfCusto.getText(), "Custo unitário");
        } catch (ValidacaoException e) {
            Mensagem.erro(this, e.getMessage());
            return;
        }
        if (q.signum() <= 0 || custo.signum() <= 0) {
            Mensagem.erro(this, "Quantidade e custo devem ser maiores que zero.");
            return;
        }
        if (!p.getUnidade().isFracionavel() && q.stripTrailingZeros().scale() > 0) {
            Mensagem.erro(this, "O produto \"" + p.getNome() + "\" só aceita quantidades inteiras.");
            return;
        }
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getProdutoId().equals(p.getId())) {
                itens.set(i, new ItemCompra(p, itens.get(i).getQuantidade().add(q), custo));
                tfQtd.setText("1");
                atualizarTabela();
                return;
            }
        }
        itens.add(new ItemCompra(p, q, custo));
        tfQtd.setText("1");
        atualizarTabela();
    }

    private void removerItem() {
        int v = tabItens.getSelectedRow();
        if (v < 0) {
            Mensagem.aviso(this, "Remover item", "Selecione na tabela o item que deseja remover.");
            return;
        }
        itens.remove(tabItens.convertRowIndexToModel(v));
        atualizarTabela();
    }

    private void atualizarTabela() {
        modeloItens.setItens(itens);
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCompra i : itens) {
            total = total.add(i.getTotal());
        }
        lblTotal.setText(Formatador.moeda(total));
    }

    @Override
    protected void salvar() throws NegocioException {
        Compra c = editando != null ? editando : new Compra();
        Fornecedor f = (Fornecedor) cbFornecedor.getSelectedItem();
        c.setFornecedorId(f == null ? null : f.getId());
        c.setNumeroNotaFiscal(tfNota.getText());
        c.setObservacao(tfObs.getText());
        c.setItens(itens);
        if (editando != null) {
            sistema.compras.atualizar(c);
        } else {
            sistema.compras.registrar(c);
        }
    }
}
