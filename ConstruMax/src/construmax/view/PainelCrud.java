package construmax.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Tela-modelo de CRUD: título, busca, tabela e botões Novo / Editar / Excluir / Consultar.
 * Produtos, Clientes, Fornecedores, Vendas e Compras reaproveitam esta classe e só
 * informam o que é específico (colunas, como montar a linha, quais janelas abrir).
 *
 * @param <T> tipo da entidade listada
 */
public abstract class PainelCrud<T> extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    protected ModeloLista<T> modelo;
    protected JTable tabela;
    protected final Ui.CampoBusca campoBusca;
    protected final JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    protected final Botao btnNovo;
    protected final Botao btnEditar = new Botao("Editar", Botao.Estilo.SECUNDARIO, new Icone(Icone.Tipo.EDITAR, 16, Tema.TEXTO));
    protected final Botao btnExcluir = new Botao("Excluir", Botao.Estilo.SECUNDARIO, new Icone(Icone.Tipo.LIXEIRA, 16, Tema.PERIGO));
    protected final Botao btnConsultar = new Botao("Consultar", Botao.Estilo.SECUNDARIO, new Icone(Icone.Tipo.OLHO, 16, Tema.TEXTO));
    private final JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final JLabel lblRodape = new JLabel(" ");
    private final String titulo;
    private final String subtitulo;

    protected PainelCrud(String titulo, String subtitulo, String textoNovo, String dicaBusca) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.btnNovo = new Botao(textoNovo, Botao.Estilo.PRIMARIO, new Icone(Icone.Tipo.MAIS, 16, Tema.BRANCO));
        this.campoBusca = new Ui.CampoBusca(dicaBusca);
    }

    // ---------------- o que cada tela concreta informa ----------------

    protected abstract String[] colunas();

    protected abstract Object[] linha(T item);

    protected abstract List<T> carregar(String termoBusca);

    protected abstract void novo();

    protected abstract void editar(T item);

    protected abstract void excluir(T item);

    protected abstract void consultar(T item);

    /** Ajustes opcionais da tabela (larguras, colunas de status...). */
    protected void configurarTabela(JTable t) {
    }

    /** Colunas (índices do modelo) que usam cor de status. */
    protected int[] colunasStatus() {
        return new int[0];
    }

    // ---------------- montagem (chamada no fim do construtor da subclasse) ----------------

    protected final void montar() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        // cabeçalho da página
        JPanel cab = new JPanel(new BorderLayout(0, 3));
        cab.setOpaque(false);
        cab.add(Ui.titulo(titulo), BorderLayout.NORTH);
        cab.add(Ui.subtitulo(subtitulo), BorderLayout.CENTER);
        add(cab, BorderLayout.NORTH);

        // tabela
        modelo = new ModeloLista<>(colunas(), this::linha);
        tabela = Ui.tabela(modelo, colunasStatus());
        configurarTabela(tabela);

        // barra de ferramentas: busca + filtros à esquerda, ações à direita
        barraFiltros.setOpaque(false);
        barraFiltros.add(campoBusca);
        barraAcoes.setOpaque(false);
        barraAcoes.add(btnConsultar);
        barraAcoes.add(btnEditar);
        barraAcoes.add(btnExcluir);
        barraAcoes.add(btnNovo);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        barra.add(barraFiltros, BorderLayout.WEST);
        barra.add(barraAcoes, BorderLayout.EAST);

        lblRodape.setFont(Tema.FONTE_PEQUENA);
        lblRodape.setForeground(Tema.TEXTO_SUAVE);
        lblRodape.setBorder(BorderFactory.createEmptyBorder(10, 2, 0, 0));

        Cartao cartao = new Cartao();
        cartao.setLayout(new BorderLayout());
        cartao.add(barra, BorderLayout.NORTH);
        cartao.add(Ui.rolagem(tabela), BorderLayout.CENTER);
        cartao.add(lblRodape, BorderLayout.SOUTH);
        add(cartao, BorderLayout.CENTER);

        // eventos
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizar();
            }
        });
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarBotoes());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selecionado() != null) {
                    editar(selecionado()); // duplo clique = editar
                }
            }
        });
        btnNovo.addActionListener(e -> novo());
        btnEditar.addActionListener(e -> {
            if (selecionado() != null) {
                editar(selecionado());
            }
        });
        btnExcluir.addActionListener(e -> {
            if (selecionado() != null) {
                excluir(selecionado());
            }
        });
        btnConsultar.addActionListener(e -> {
            if (selecionado() != null) {
                consultar(selecionado());
            }
        });

        atualizar();
    }

    // ---------------- comportamento comum ----------------

    /** Objeto da linha selecionada (ou null). Converte o índice da VISTA (ordenada) para o do MODELO. */
    protected T selecionado() {
        int v = tabela.getSelectedRow();
        if (v < 0) {
            return null;
        }
        return modelo.getItem(tabela.convertRowIndexToModel(v));
    }

    private void atualizarBotoes() {
        boolean tem = selecionado() != null;
        btnEditar.setEnabled(tem);
        btnExcluir.setEnabled(tem);
        btnConsultar.setEnabled(tem);
    }

    @Override
    public void atualizar() {
        if (modelo == null) {
            return;
        }
        // guarda a seleção para restaurar depois de recarregar
        T anterior = selecionado();
        List<T> itens = carregar(campoBusca.getText());
        modelo.setItens(itens);
        if (anterior != null) {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                if (modelo.getItem(i).equals(anterior)) {
                    int v = tabela.convertRowIndexToView(i);
                    tabela.setRowSelectionInterval(v, v);
                    break;
                }
            }
        }
        lblRodape.setText(itens.size() + (itens.size() == 1 ? " registro" : " registros")
                + (campoBusca.getText().trim().isEmpty() ? "" : "  •  filtrado pela busca")
                + "  •  dica: clique no cabeçalho para ordenar, duplo clique para editar");
        atualizarBotoes();
    }

    protected Window janela() {
        return SwingUtilities.getWindowAncestor(this);
    }

    /** Insere um componente (ex.: filtro de categoria) ao lado da busca. */
    protected void adicionarFiltro(JComponent c) {
        barraFiltros.add(c);
    }

    /** Insere um botão extra na barra de ações (antes dos botões padrão). */
    protected void adicionarAcao(Botao b) {
        barraAcoes.add(b, 0);
    }
}
