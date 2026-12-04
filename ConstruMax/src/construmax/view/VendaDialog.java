package construmax.view;

import construmax.exception.NegocioException;
import construmax.exception.ValidacaoException;
import construmax.model.Cliente;
import construmax.model.FormaPagamento;
import construmax.model.ItemVenda;
import construmax.model.Produto;
import construmax.model.Venda;
import construmax.service.ResultadoVenda;
import construmax.service.Sistema;
import construmax.util.Copia;
import construmax.util.Formatador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Janela de VENDA (nova ou edição): escolhe cliente, adiciona produtos, define pagamento,
 * desconto e frete, e mostra os totais em tempo real.
 *
 * Aqui só há validação "de conforto" (avisar logo ao adicionar um item sem estoque).
 * As regras DEFINITIVAS (estoque, produto vencido, desconto...) ficam no VendaService.
 */
public class VendaDialog extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Venda editando;
    private transient ResultadoVenda resultado;

    private final JComboBox<Cliente> cbCliente;
    private final JComboBox<FormaPagamento> cbPagamento = Ui.combo(FormaPagamento.values());
    private final JTextField tfDesconto = Ui.campo();
    private final JCheckBox ckEntrega = new JCheckBox("Entrega no endereço do cliente");
    private final JTextField tfFrete = Ui.campo();
    private final JTextField tfObs = Ui.campo();

    private final JComboBox<Produto> cbProduto;
    private final JTextField tfQtd = Ui.campo(6);
    private final JLabel lblInfo = Ui.subtitulo(" ");

    private final transient List<ItemVenda> itens = new ArrayList<>();
    private final ModeloLista<ItemVenda> modeloItens;
    private final JTable tabItens;

    private final JLabel lblSubtotal = valorTotal(false);
    private final JLabel lblDesconto = valorTotal(false);
    private final JLabel lblFrete = valorTotal(false);
    private final JLabel lblTotal = valorTotal(true);

    public VendaDialog(Window dono, Sistema sistema, Venda existente) {
        super(dono, existente == null ? "Nova venda" : "Editar venda");
        this.sistema = sistema;
        this.editando = existente == null ? null : Copia.profunda(existente);

        // ---------- combos ----------
        cbCliente = Ui.combo(sistema.clientes.listar());
        cbCliente.setRenderer(new RenderizadorEntidades());
        cbProduto = Ui.combo(sistema.produtos.listar());
        cbProduto.setRenderer(new RenderizadorEntidades());

        // ---------- tabela de itens ----------
        modeloItens = new ModeloLista<>(new String[]{"Produto", "Qtd.", "Preço", "Total"}, i -> new Object[]{
                i.getDescricao(), Valor.quantidade(i.getQuantidade(), i.getUnidade().getSigla()),
                Valor.moeda(i.getPrecoUnitario()), Valor.moeda(i.getTotal())});
        tabItens = Ui.tabela(modeloItens);
        Ui.larguras(tabItens, 260, 90, 90, 100);

        // ---------- cartão da esquerda: itens ----------
        Botao btnAdd = new Botao("Adicionar", Botao.Estilo.PRIMARIO, new Icone(Icone.Tipo.MAIS, 16, Tema.BRANCO));
        Botao btnRemover = new Botao("Remover item selecionado", Botao.Estilo.SECUNDARIO,
                new Icone(Icone.Tipo.LIXEIRA, 16, Tema.PERIGO));
        btnAdd.addActionListener(e -> adicionarItem());
        tfQtd.addActionListener(e -> adicionarItem()); // Enter no campo também adiciona
        btnRemover.addActionListener(e -> removerItem());
        tfQtd.setText("1");

        JPanel linhaAdd = new JPanel(new GridBagLayout());
        linhaAdd.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.insets = new Insets(0, 0, 0, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        linhaAdd.add(Ui.comRotulo("Produto", cbProduto), g);
        g.weightx = 0;
        linhaAdd.add(Ui.comRotulo("Quantidade", tfQtd), g);
        g.insets = new Insets(18, 0, 0, 0);
        g.anchor = GridBagConstraints.SOUTH;
        linhaAdd.add(btnAdd, g);

        JPanel topoItens = new JPanel(new BorderLayout(0, 8));
        topoItens.setOpaque(false);
        topoItens.add(Ui.secao("Itens da venda"), BorderLayout.NORTH);
        JPanel meio = new JPanel(new BorderLayout(0, 6));
        meio.setOpaque(false);
        meio.add(linhaAdd, BorderLayout.NORTH);
        meio.add(lblInfo, BorderLayout.SOUTH);
        topoItens.add(meio, BorderLayout.CENTER);

        JPanel baseItens = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        baseItens.setOpaque(false);
        baseItens.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        baseItens.add(btnRemover);

        Cartao cartaoItens = new Cartao();
        cartaoItens.setLayout(new BorderLayout(0, 10));
        cartaoItens.add(topoItens, BorderLayout.NORTH);
        cartaoItens.add(Ui.rolagem(tabItens), BorderLayout.CENTER);
        cartaoItens.add(baseItens, BorderLayout.SOUTH);

        // ---------- cartão da direita: pagamento + totais ----------
        Ui.Grade dados = new Ui.Grade();
        dados.adicionar("Cliente *", cbCliente, 0, 0, 2);
        dados.adicionar("Forma de pagamento", cbPagamento, 0, 1, 1);
        dados.adicionar("Desconto (%)", tfDesconto, 1, 1, 1);
        ckEntrega.setOpaque(false);
        ckEntrega.setFont(Tema.FONTE);
        ckEntrega.setForeground(Tema.TEXTO);
        dados.adicionar(null, ckEntrega, 0, 2, 2);
        dados.adicionar("Frete (R$)", tfFrete, 0, 3, 1);
        dados.adicionar("Observação", tfObs, 1, 3, 1);

        JPanel totais = new JPanel(new GridLayout(4, 2, 8, 6));
        totais.setBackground(Tema.FUNDO);
        totais.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        totais.add(rotulo("Subtotal"));
        totais.add(lblSubtotal);
        totais.add(rotulo("Desconto"));
        totais.add(lblDesconto);
        totais.add(rotulo("Frete"));
        totais.add(lblFrete);
        JLabel rt = rotulo("TOTAL");
        rt.setFont(Tema.FONTE_SECAO);
        totais.add(rt);
        totais.add(lblTotal);

        Cartao cartaoDados = new Cartao();
        cartaoDados.setLayout(new BorderLayout(0, 10));
        cartaoDados.add(Ui.secao("Pagamento e entrega"), BorderLayout.NORTH);
        cartaoDados.add(dados, BorderLayout.CENTER);
        cartaoDados.add(totais, BorderLayout.SOUTH);

        // ---------- composição ----------
        JPanel conteudo = new JPanel(new GridBagLayout());
        conteudo.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 8, 12);
        c.gridx = 0;
        c.weightx = 1;      // a lista de itens absorve o espaço que sobrar
        conteudo.add(cartaoItens, c);
        c.gridx = 1;
        c.weightx = 0;      // o cartão de pagamento tem largura fixa, sem cortar rótulos
        c.insets = new Insets(0, 0, 8, 0);
        cartaoDados.setPreferredSize(new Dimension(420, 400));
        conteudo.add(cartaoDados, c);
        conteudo.setPreferredSize(new Dimension(1000, 500));

        // ---------- eventos ----------
        ckEntrega.addActionListener(e -> {
            tfFrete.setEnabled(ckEntrega.isSelected());
            atualizarTotais();
        });
        DocumentListener recalcular = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarTotais();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarTotais();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarTotais();
            }
        };
        tfDesconto.getDocument().addDocumentListener(recalcular);
        tfFrete.getDocument().addDocumentListener(recalcular);
        cbProduto.addActionListener(e -> atualizarInfoProduto());

        // ---------- valores iniciais ----------
        if (editando != null) {
            Cliente cli = null;
            try {
                cli = sistema.clientes.buscarPorId(editando.getClienteId());
            } catch (NegocioException ex) {
                // cliente sumiu: mantém o combo sem seleção
            }
            cbCliente.setSelectedItem(cli);
            cbPagamento.setSelectedItem(editando.getFormaPagamento());
            tfDesconto.setText(Formatador.quantidade(editando.getDescontoPercentual()));
            ckEntrega.setSelected(editando.isEntrega());
            tfFrete.setText(editando.getFrete().toPlainString().replace('.', ','));
            tfObs.setText(editando.getObservacao());
            itens.addAll(editando.getItens());
        } else {
            tfDesconto.setText("0");
            tfFrete.setText("0");
            // novo: o desconto acompanha o tipo do cliente escolhido
            cbCliente.addActionListener(e -> aplicarDescontoDoCliente());
            aplicarDescontoDoCliente();
        }
        tfFrete.setEnabled(ckEntrega.isSelected());
        atualizarTabela();
        atualizarInfoProduto();

        montar(editando == null ? "Nova venda" : "Editar venda - " + editando.getFatura().getNumero(),
                (editando == null
                        ? "Vendedor: " + sistema.sessao.getUsuario().getNome()
                        : "Vendedor: " + editando.getVendedorNome())
                        + "  •  Ao salvar, o estoque é baixado e a fatura é emitida.",
                conteudo, editando == null ? "Finalizar venda" : "Salvar alterações");
    }

    // ------------------------------------------------------------------

    private static JLabel rotulo(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Tema.FONTE);
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    private static JLabel valorTotal(boolean destaque) {
        JLabel l = new JLabel("R$ 0,00", JLabel.RIGHT);
        l.setFont(destaque ? Tema.FONTE_KPI.deriveFont(java.awt.Font.BOLD, 20f) : Tema.FONTE_NEGRITO);
        l.setForeground(destaque ? Tema.PRIMARIA_ESCURA : Tema.TEXTO);
        return l;
    }

    private void aplicarDescontoDoCliente() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        if (c != null) {
            tfDesconto.setText(Formatador.quantidade(c.getDescontoPadrao()));
        }
    }

    private void atualizarInfoProduto() {
        Produto p = (Produto) cbProduto.getSelectedItem();
        if (p == null) {
            lblInfo.setText("Nenhum produto cadastrado.");
            return;
        }
        lblInfo.setText("Em estoque: " + Formatador.quantidade(p.getEstoqueAtual()) + " " + p.getUnidade().getSigla()
                + "   •   Preço: " + Formatador.moeda(p.getPrecoVenda()) + " / " + p.getUnidade().getSigla()
                + (p.getValidade() != null ? "   •   Validade: " + Formatador.data(p.getValidade()) : "")
                + (p.getUnidade().isFracionavel() ? "" : "   •   (só quantidades inteiras)"));
        lblInfo.setForeground(p.isVencido() ? Tema.PERIGO : Tema.TEXTO_SUAVE);
    }

    /** Quanto deste produto já estava na venda original (volta ao estoque ao editar). */
    private BigDecimal quantidadeOriginal(Long produtoId) {
        BigDecimal soma = BigDecimal.ZERO;
        if (editando != null) {
            for (ItemVenda i : editando.getItens()) {
                if (i.getProdutoId().equals(produtoId)) {
                    soma = soma.add(i.getQuantidade());
                }
            }
        }
        return soma;
    }

    private void adicionarItem() {
        Produto p = (Produto) cbProduto.getSelectedItem();
        if (p == null) {
            Mensagem.aviso(this, "Produto", "Selecione um produto.");
            return;
        }
        BigDecimal q;
        try {
            q = Formatador.lerDecimal(tfQtd.getText(), "Quantidade");
        } catch (ValidacaoException e) {
            Mensagem.erro(this, e.getMessage());
            return;
        }
        if (q.signum() <= 0) {
            Mensagem.erro(this, "A quantidade deve ser maior que zero.");
            return;
        }
        if (!p.getUnidade().isFracionavel() && q.stripTrailingZeros().scale() > 0) {
            Mensagem.erro(this, "O produto \"" + p.getNome() + "\" é vendido por "
                    + p.getUnidade().getNome().toLowerCase() + ": informe uma quantidade inteira.");
            return;
        }
        if (p.isVencido()) {
            Mensagem.erro(this, "O produto \"" + p.getNome() + "\" está com a validade vencida ("
                    + Formatador.data(p.getValidade()) + ") e não pode ser vendido.");
            return;
        }

        int posicao = -1;
        BigDecimal jaNaLista = BigDecimal.ZERO;
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getProdutoId().equals(p.getId())) {
                posicao = i;
                jaNaLista = itens.get(i).getQuantidade();
            }
        }
        BigDecimal desejado = jaNaLista.add(q);
        BigDecimal disponivel = p.getEstoqueAtual().add(quantidadeOriginal(p.getId()));
        if (desejado.compareTo(disponivel) > 0) {
            Mensagem.aviso(this, "Estoque insuficiente", "Disponível de \"" + p.getNome() + "\": "
                    + Formatador.quantidade(disponivel) + " " + p.getUnidade().getSigla()
                    + ".\nVocê tentou vender " + Formatador.quantidade(desejado) + " " + p.getUnidade().getSigla() + ".");
            return;
        }

        if (posicao >= 0) {
            itens.set(posicao, new ItemVenda(itens.get(posicao), desejado)); // soma na linha existente
        } else {
            itens.add(new ItemVenda(p, q));
        }
        tfQtd.setText("1");
        atualizarTabela();
        tfQtd.requestFocusInWindow();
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
        atualizarTotais();
    }

    /** Recalcula subtotal / desconto / frete / total (usa uma Venda temporária, só para a conta). */
    private void atualizarTotais() {
        Venda temp = new Venda();
        temp.setItens(itens);
        try {
            temp.setDescontoPercentual(Formatador.lerDecimalOuZero(tfDesconto.getText(), "Desconto"));
        } catch (ValidacaoException e) {
            temp.setDescontoPercentual(BigDecimal.ZERO); // enquanto digita, valor inválido = 0
        }
        try {
            temp.setFrete(ckEntrega.isSelected() ? Formatador.lerDecimalOuZero(tfFrete.getText(), "Frete") : BigDecimal.ZERO);
        } catch (ValidacaoException e) {
            temp.setFrete(BigDecimal.ZERO);
        }
        lblSubtotal.setText(Formatador.moeda(temp.getSubtotal()));
        lblDesconto.setText(temp.getValorDesconto().signum() > 0 ? "- " + Formatador.moeda(temp.getValorDesconto()) : Formatador.moeda(BigDecimal.ZERO));
        lblFrete.setText(Formatador.moeda(temp.getFrete()));
        lblTotal.setText(Formatador.moeda(temp.getTotal()));
    }

    @Override
    protected void salvar() throws NegocioException {
        Venda v = editando != null ? editando : new Venda();
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        v.setClienteId(c == null ? null : c.getId());
        v.setFormaPagamento((FormaPagamento) cbPagamento.getSelectedItem());
        v.setDescontoPercentual(Formatador.lerDecimalOuZero(tfDesconto.getText(), "Desconto"));
        v.setEntrega(ckEntrega.isSelected());
        v.setFrete(ckEntrega.isSelected() ? Formatador.lerDecimalOuZero(tfFrete.getText(), "Frete") : BigDecimal.ZERO);
        v.setObservacao(tfObs.getText());
        v.setItens(itens);
        resultado = editando != null ? sistema.vendas.atualizar(v) : sistema.vendas.registrar(v);
    }

    /** Resultado da venda gravada (com os alertas de estoque), disponível após foiConfirmado(). */
    public ResultadoVenda getResultado() {
        return resultado;
    }
}
