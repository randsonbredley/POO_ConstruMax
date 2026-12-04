package construmax.view;

import construmax.model.Funcionario;
import construmax.service.Sistema;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Janela principal: barra lateral de navegação (esquerda) + área de conteúdo (direita)
 * que troca de tela com CardLayout. Cada tela é recarregada toda vez que é aberta,
 * então sempre mostra os dados mais atuais (ex.: estoque depois de uma venda).
 */
public class JanelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);
    private final List<ItemMenu> itens = new ArrayList<>();

    /** Um item do menu: botão + tela associada. */
    private static final class ItemMenu {
        final String nome;
        final NavBotao botao;
        final JComponent tela;

        ItemMenu(String nome, NavBotao botao, JComponent tela) {
            this.nome = nome;
            this.botao = botao;
            this.tela = tela;
        }
    }

    private final Sistema sistema;
    private final Runnable aoSair;

    /**
     * @param aoSair o que fazer quando o usuário clicar em "Sair" (a janela se fecha e este código
     *               normalmente reabre a tela de login).
     */
    public JanelaPrincipal(Sistema sistema, Runnable aoSair) {
        super("ConstruMax - Gestão de Loja de Materiais de Construção");
        this.sistema = sistema;
        this.aoSair = aoSair;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(Icone.logo(64));
        boolean admin = sistema.sessao.getUsuario().isAdministrador();

        conteudo.setBackground(Tema.FUNDO);

        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(Tema.SIDEBAR);
        lateral.setPreferredSize(new Dimension(248, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(20, 14, 14, 14));

        lateral.add(marca());
        lateral.add(Box.createVerticalStrut(22));
        lateral.add(secao("MENU"));

        adicionar(lateral, "Painel", Icone.Tipo.PAINEL, new PainelDashboard(sistema));
        lateral.add(Box.createVerticalStrut(14));
        lateral.add(secao("CADASTROS"));
        adicionar(lateral, "Produtos", Icone.Tipo.PRODUTO, new PainelProdutos(sistema));
        adicionar(lateral, "Clientes", Icone.Tipo.CLIENTE, new PainelClientes(sistema));
        adicionar(lateral, "Fornecedores", Icone.Tipo.FORNECEDOR, new PainelFornecedores(sistema));
        lateral.add(Box.createVerticalStrut(14));
        lateral.add(secao("MOVIMENTAÇÃO"));
        adicionar(lateral, "Vendas", Icone.Tipo.VENDA, new PainelVendas(sistema));
        adicionar(lateral, "Compras", Icone.Tipo.COMPRA, new PainelCompras(sistema));
        if (admin) { // telas gerenciais: só o administrador vê
            lateral.add(Box.createVerticalStrut(14));
            lateral.add(secao("ADMINISTRAÇÃO"));
            adicionar(lateral, "Relatórios", Icone.Tipo.RELATORIO, new PainelRelatorios(sistema));
            adicionar(lateral, "Funcionários", Icone.Tipo.EQUIPE, new PainelFuncionarios(sistema));
        }

        lateral.add(Box.createVerticalGlue());
        lateral.add(cartaoUsuario());

        setLayout(new BorderLayout());
        add(lateral, BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);

        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1360, tela.width - 40), Math.min(820, tela.height - 60));
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);

        mostrar("Painel");
    }

    private void adicionar(JPanel lateral, String nome, Icone.Tipo icone, JComponent tela) {
        NavBotao b = new NavBotao(nome, icone);
        b.setAlignmentX(0f);
        b.addActionListener(e -> mostrar(nome));
        lateral.add(b);
        lateral.add(Box.createVerticalStrut(3));
        conteudo.add(tela, nome);
        itens.add(new ItemMenu(nome, b, tela));
    }

    /** Mostra a tela escolhida, marca o botão ativo e recarrega os dados da tela. */
    public void mostrar(String nome) {
        for (ItemMenu i : itens) {
            boolean ativo = i.nome.equals(nome);
            i.botao.setAtivo(ativo);
            if (ativo) {
                if (i.tela instanceof Atualizavel) {
                    ((Atualizavel) i.tela).atualizar();
                }
                cartas.show(conteudo, nome);
            }
        }
    }

    // ------------------------------------------------------------------
    // Peças da barra lateral
    // ------------------------------------------------------------------

    private JComponent marca() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setAlignmentX(0f);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        p.add(new JLabel(new ImageIcon(Icone.logo(44))), BorderLayout.WEST);

        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        JLabel nome = new JLabel("ConstruMax");
        nome.setFont(Tema.FONTE_TITULO.deriveFont(java.awt.Font.BOLD, 20f));
        nome.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Materiais de Construção");
        sub.setFont(Tema.FONTE_PEQUENA);
        sub.setForeground(new Color(0x9AA6B8));
        textos.add(nome, BorderLayout.CENTER);
        textos.add(sub, BorderLayout.SOUTH);
        p.add(textos, BorderLayout.CENTER);
        return p;
    }

    private JComponent secao(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new java.awt.Font(Tema.FONTE.getFamily(), java.awt.Font.BOLD, 11));
        l.setForeground(new Color(0x6F7D93));
        l.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 0));
        l.setAlignmentX(0f);
        return l;
    }

    /** Cartão do usuário logado (avatar, nome, perfil) com os botões "Alterar senha" e "Sair". */
    private JComponent cartaoUsuario() {
        Funcionario u = sistema.sessao.getUsuario();
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Tema.SIDEBAR_HOVER);
        p.setAlignmentX(0f);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // avatar = círculo laranja com a inicial do nome
        JLabel avatar = new JLabel(String.valueOf(Character.toUpperCase(u.getNome().charAt(0))), JLabel.CENTER) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.PRIMARIA);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(Tema.FONTE_NEGRITO.deriveFont(16f));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(36, 36));

        JLabel nome = new JLabel(u.getNome());
        nome.setFont(Tema.FONTE_NEGRITO);
        nome.setForeground(Color.WHITE);
        nome.setToolTipText(u.getNome());
        JLabel perfil = new JLabel(u.getPerfil().getDescricao() + " • " + u.getLogin());
        perfil.setFont(Tema.FONTE_PEQUENA);
        perfil.setForeground(new Color(0x9AA6B8));
        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(nome, BorderLayout.NORTH);
        textos.add(perfil, BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout(10, 0));
        topo.setOpaque(false);
        topo.add(avatar, BorderLayout.WEST);
        topo.add(textos, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        acoes.setOpaque(false);
        acoes.add(linkAcao("Senha", Icone.Tipo.CHAVE, e -> {
            new TrocarSenhaDialog(this, sistema, false).setVisible(true);
        }));
        acoes.add(linkAcao("Sair", Icone.Tipo.SAIR, e -> {
            if (Mensagem.confirmar(this, "Sair", "Deseja encerrar a sessão de " + u.getNome() + "?", "Sair")) {
                sistema.sessao.sair();
                dispose();
                aoSair.run();
            }
        }));

        p.add(topo, BorderLayout.NORTH);
        p.add(acoes, BorderLayout.CENTER);
        return p;
    }

    private JButton linkAcao(String texto, Icone.Tipo tipo, java.awt.event.ActionListener acao) {
        JButton b = new JButton(texto, new Icone(tipo, 15, new Color(0xB4BDCC)));
        b.setFont(Tema.FONTE_PEQUENA_NEGRITO);
        b.setForeground(new Color(0xD5DBE6));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createLineBorder(new Color(0x3A4A63), 1, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(80, 30));
        b.addActionListener(acao);
        return b;
    }

    /** Botão do menu lateral: ícone + texto, destaque do item ativo com faixa laranja. */
    private static final class NavBotao extends JButton {
        private static final long serialVersionUID = 1L;
        private final Icone icone;
        private boolean ativo;
        private boolean sobre;

        NavBotao(String texto, Icone.Tipo tipo) {
            super(texto);
            this.icone = new Icone(tipo, 20, new Color(0xB4BDCC));
            setFont(Tema.FONTE_NEGRITO);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(220, 40));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sobre = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sobre = false;
                    repaint();
                }
            });
        }

        void setAtivo(boolean ativo) {
            this.ativo = ativo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (ativo || sobre) {
                g2.setColor(ativo ? Tema.SIDEBAR_ATIVO : Tema.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            if (ativo) {
                g2.setColor(Tema.PRIMARIA);
                g2.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4);
            }
            Color cor = ativo ? Color.WHITE : new Color(0xB4BDCC);
            icone.setCor(ativo ? Tema.PRIMARIA : cor);
            icone.paintIcon(this, g2, 16, (getHeight() - 20) / 2);
            g2.setFont(getFont());
            g2.setColor(cor);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 48, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
