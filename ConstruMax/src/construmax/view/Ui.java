package construmax.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.JTextComponent;

/**
 * Fábrica de componentes já estilizados (campos, combos, tabelas, rótulos, rolagem).
 * Centralizar aqui evita repetir código de estilo em cada tela.
 */
public final class Ui {

    private Ui() {
    }

    // ------------------------------------------------------------------
    // Rótulos
    // ------------------------------------------------------------------

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_TITULO);
        l.setForeground(Tema.TEXTO);
        return l;
    }

    public static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE);
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    public static JLabel secao(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_SECAO);
        l.setForeground(Tema.TEXTO);
        return l;
    }

    // ------------------------------------------------------------------
    // Campos de texto
    // ------------------------------------------------------------------

    public static Border bordaCampo(boolean foco) {
        return BorderFactory.createCompoundBorder(
                new LineBorder(foco ? Tema.PRIMARIA : Tema.BORDA_CAMPO, 1, true),
                new EmptyBorder(7, 10, 7, 10));
    }

    public static JTextField campo() {
        return campo(16);
    }

    /** Campo de senha (os caracteres aparecem como bolinhas), com o mesmo estilo dos demais campos. */
    public static javax.swing.JPasswordField senha() {
        javax.swing.JPasswordField p = new javax.swing.JPasswordField(16);
        estilizar(p);
        return p;
    }

    public static JTextField campo(int colunas) {
        JTextField t = new JTextField(colunas);
        estilizar(t);
        return t;
    }

    /** Aplica o estilo (fonte, borda arredondada que fica laranja ao focar). */
    public static void estilizar(JTextComponent t) {
        t.setFont(Tema.FONTE);
        t.setForeground(Tema.TEXTO);
        t.setBackground(Tema.BRANCO);
        t.setCaretColor(Tema.PRIMARIA_ESCURA);
        t.setSelectionColor(Tema.SELECAO);
        t.setSelectedTextColor(Tema.TEXTO);
        t.setBorder(bordaCampo(false));
        t.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                t.setBorder(bordaCampo(true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                t.setBorder(bordaCampo(false));
            }
        });
    }

    /** Campo de busca com lupa desenhada e texto-dica quando vazio. */
    public static class CampoBusca extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String dica;

        public CampoBusca(String dica) {
            super(20);
            this.dica = dica;
            estilizar(this);
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(Tema.BORDA_CAMPO, 1, true), new EmptyBorder(8, 34, 8, 10)));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(Tema.PRIMARIA, 1, true), new EmptyBorder(8, 34, 8, 10)));
                }

                @Override
                public void focusLost(FocusEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(Tema.BORDA_CAMPO, 1, true), new EmptyBorder(8, 34, 8, 10)));
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            new Icone(Icone.Tipo.BUSCA, 16, Tema.TEXTO_SUAVE).paintIcon(this, g2, 11, (getHeight() - 16) / 2);
            if (getText().isEmpty()) {
                g2.setColor(new Color(0x9CA3AF));
                g2.setFont(getFont());
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString(dica, 34, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // ComboBox
    // ------------------------------------------------------------------

    public static <T> JComboBox<T> combo(T[] itens) {
        JComboBox<T> c = new JComboBox<>(itens);
        estilizarCombo(c);
        return c;
    }

    public static <T> JComboBox<T> combo(List<T> itens) {
        JComboBox<T> c = new JComboBox<>(new Vector<>(itens));
        estilizarCombo(c);
        return c;
    }

    public static void estilizarCombo(JComboBox<?> c) {
        c.setUI(new EstiloCombo());
        c.setFont(Tema.FONTE);
        c.setBackground(Tema.BRANCO);
        c.setForeground(Tema.TEXTO);
        c.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Tema.BORDA_CAMPO, 1, true), new EmptyBorder(4, 4, 4, 0)));
        c.setRenderer(new RenderizadorLista());
        c.setMaximumRowCount(10);
    }

    /** Renderizador padrão das listas do combo: espaçamento + destaque laranja-claro. */
    public static class RenderizadorLista extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean selecionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, selecionado, false);
            setBorder(new EmptyBorder(6, 8, 6, 8));
            setBackground(selecionado ? Tema.SELECAO : Tema.BRANCO);
            setForeground(Tema.TEXTO);
            return this;
        }
    }

    /** Visual do combo: seta (chevron) desenhada e fundo branco liso. */
    private static class EstiloCombo extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Tema.TEXTO_SUAVE);
                    g2.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(26, 20));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            g.setColor(Tema.BRANCO);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    // ------------------------------------------------------------------
    // Rolagem
    // ------------------------------------------------------------------

    /** JScrollPane com barras finas e arredondadas e borda sutil. */
    public static JScrollPane rolagem(Component conteudo) {
        JScrollPane sp = new JScrollPane(conteudo);
        sp.setBorder(new LineBorder(Tema.BORDA, 1));
        sp.getViewport().setBackground(Tema.BRANCO);
        sp.setBackground(Tema.BRANCO);
        estilizarBarras(sp);
        return sp;
    }

    /** Rolagem sem borda nem fundo (para páginas inteiras). */
    public static JScrollPane rolagemLivre(Component conteudo) {
        JScrollPane sp = new JScrollPane(conteudo);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        estilizarBarras(sp);
        return sp;
    }

    private static void estilizarBarras(JScrollPane sp) {
        sp.getVerticalScrollBar().setUI(new BarraFina());
        sp.getHorizontalScrollBar().setUI(new BarraFina());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(11, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 11));
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getHorizontalScrollBar().setOpaque(false);
    }

    private static class BarraFina extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xC3CAD3);
            trackColor = new Color(0, 0, 0, 0);
        }

        private JButton vazio() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setBorder(null);
            return b;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return vazio();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return vazio();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            // sem trilho visível
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() || isDragging ? new Color(0x9AA3AF) : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Tabela
    // ------------------------------------------------------------------

    /**
     * Cria uma tabela estilizada: linhas zebradas, cabeçalho discreto, seleção laranja-clara,
     * ordenação por clique no cabeçalho.
     *
     * @param colunasStatus índices (do MODELO) das colunas cujo texto é colorido conforme o status
     *                      ("Baixo", "Vencido" = vermelho; "Vence..." = âmbar; "Normal" = verde).
     */
    public static JTable tabela(ModeloLista<?> modelo, int... colunasStatus) {
        JTable t = new JTable(modelo);
        t.setRowHeight(36);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xEEF0F4));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(Tema.SELECAO);
        t.setSelectionForeground(Tema.TEXTO);
        t.setAutoCreateRowSorter(true);
        t.setFocusable(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        Set<Integer> status = new HashSet<>();
        for (int c : colunasStatus) {
            status.add(c);
        }
        t.setDefaultRenderer(Object.class, new Celula(status));
        t.setDefaultRenderer(Valor.class, new Celula(status));
        t.setDefaultRenderer(String.class, new Celula(status));

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 38));
        h.setDefaultRenderer(new Cabecalho());
        h.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return t;
    }

    /** Define a largura preferida das primeiras colunas (as demais dividem o espaço que sobra). */
    public static void larguras(JTable t, int... larguras) {
        for (int i = 0; i < larguras.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }

    private static class Celula extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final Set<Integer> status;

        Celula(Set<Integer> status) {
            this.status = status;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
                                                       boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionado, false, linha, coluna);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(valor instanceof Valor && ((Valor) valor).isDireita() ? RIGHT : LEFT);
            setFont(Tema.FONTE);
            Color cor = Tema.TEXTO;
            if (status.contains(tabela.convertColumnIndexToModel(coluna))) {
                String s = String.valueOf(valor);
                if (s.startsWith("Baixo") || s.startsWith("Vencido")) {
                    cor = Tema.PERIGO;
                    setFont(Tema.FONTE_NEGRITO);
                } else if (s.startsWith("Vence")) {
                    cor = Tema.AVISO;
                    setFont(Tema.FONTE_NEGRITO);
                } else if (s.equals("Inativo")) {
                    cor = Tema.PERIGO;
                    setFont(Tema.FONTE_NEGRITO);
                } else if (s.equals("Ativo")) {
                    cor = Tema.SUCESSO;
                } else if (s.startsWith("Normal")) {
                    cor = Tema.SUCESSO;
                }
            }
            setForeground(cor);
            setBackground(selecionado ? Tema.SELECAO : (linha % 2 == 0 ? Tema.BRANCO : Tema.ZEBRA));
            return this;
        }
    }

    private static class Cabecalho implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean sel, boolean foco,
                                                       int linha, int coluna) {
            JLabel l = new JLabel(String.valueOf(valor).toUpperCase());
            l.setOpaque(true);
            l.setBackground(new Color(0xF6F7F9));
            l.setForeground(Tema.TEXTO_SUAVE);
            l.setFont(new Font(Tema.FONTE.getFamily(), Font.BOLD, 11));
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA), new EmptyBorder(0, 12, 0, 12)));
            // alinha à direita o cabeçalho de colunas numéricas (olha a 1ª linha)
            if (tabela.getRowCount() > 0) {
                Object amostra = tabela.getValueAt(0, coluna);
                if (amostra instanceof Valor && ((Valor) amostra).isDireita()) {
                    l.setHorizontalAlignment(JLabel.RIGHT);
                }
            }
            return l;
        }
    }

    // ------------------------------------------------------------------
    // Formulários
    // ------------------------------------------------------------------

    /** Rótulo pequeno e cinza em cima do componente. */
    public static JPanel comRotulo(String rotulo, JComponent componente) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel l = new JLabel(rotulo);
        l.setFont(Tema.FONTE_PEQUENA_NEGRITO);
        l.setForeground(Tema.TEXTO_SUAVE);
        p.add(l, BorderLayout.NORTH);
        p.add(componente, BorderLayout.CENTER);
        return p;
    }

    /** Grade para montar formulários: cada componente ocupa (coluna, linha, largura em colunas). */
    public static class Grade extends JPanel {
        private static final long serialVersionUID = 1L;

        public Grade() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        public Grade adicionar(String rotulo, JComponent c, int coluna, int linha, int largura) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = coluna;
            g.gridy = linha;
            g.gridwidth = largura;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.anchor = GridBagConstraints.NORTHWEST;
            g.insets = new Insets(6, 6, 6, 6);
            add(rotulo == null ? c : comRotulo(rotulo, c), g);
            return this;
        }
    }
}
