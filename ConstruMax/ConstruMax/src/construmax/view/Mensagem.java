package construmax.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * Caixas de mensagem no visual do sistema (substituem o JOptionPane, que é feio no Metal).
 * São MODAIS: o código só continua depois que o usuário fecha a caixa.
 */
public final class Mensagem {

    private enum Tipo { INFO, SUCESSO, AVISO, ERRO, PERGUNTA }

    private Mensagem() {
    }

    public static void info(Component pai, String titulo, String texto) {
        exibir(pai, Tipo.INFO, titulo, texto, "OK", null);
    }

    public static void sucesso(Component pai, String titulo, String texto) {
        exibir(pai, Tipo.SUCESSO, titulo, texto, "OK", null);
    }

    public static void aviso(Component pai, String titulo, String texto) {
        exibir(pai, Tipo.AVISO, titulo, texto, "Entendi", null);
    }

    public static void erro(Component pai, String texto) {
        exibir(pai, Tipo.ERRO, "Não foi possível concluir", texto, "OK", null);
    }

    /** Pergunta Sim/Não. Retorna true se o usuário confirmou. */
    public static boolean confirmar(Component pai, String titulo, String texto, String textoConfirmar) {
        return exibir(pai, Tipo.PERGUNTA, titulo, texto, textoConfirmar, "Cancelar");
    }

    /** Igual ao anterior, mas permite escolher o texto do botão de recusa. */
    public static boolean confirmar(Component pai, String titulo, String texto, String textoConfirmar, String textoRecusar) {
        return exibir(pai, Tipo.PERGUNTA, titulo, texto, textoConfirmar, textoRecusar);
    }

    private static boolean exibir(Component pai, Tipo tipo, String titulo, String texto, String sim, String nao) {
        Window janela = pai == null ? null : (pai instanceof Window ? (Window) pai : SwingUtilities.getWindowAncestor(pai));
        JDialog d = new JDialog(janela, titulo, JDialog.DEFAULT_MODALITY_TYPE);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        final boolean[] resposta = {false};

        JPanel raiz = new JPanel(new BorderLayout(18, 0));
        raiz.setBackground(Tema.BRANCO);
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 24, 18, 24));

        raiz.add(new Selo(tipo), BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.setFont(Tema.FONTE_SECAO);
        t.setForeground(Tema.TEXTO);
        // HTML dentro do JLabel faz a quebra automática de linha com largura fixa
        JLabel m = new JLabel("<html><body style='width:340px'>" + escapar(texto) + "</body></html>");
        m.setFont(Tema.FONTE);
        m.setForeground(Tema.TEXTO_SUAVE);
        m.setVerticalAlignment(JLabel.TOP);
        centro.add(t, BorderLayout.NORTH);
        centro.add(m, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        if (nao != null) {
            Botao bNao = new Botao(nao, Botao.Estilo.SECUNDARIO);
            bNao.addActionListener(e -> d.dispose());
            botoes.add(bNao);
        }
        Botao bSim = new Botao(sim, tipo == Tipo.ERRO ? Botao.Estilo.PERIGO : Botao.Estilo.PRIMARIO);
        bSim.addActionListener(e -> {
            resposta[0] = true;
            d.dispose();
        });
        botoes.add(bSim);
        raiz.add(botoes, BorderLayout.SOUTH);

        d.setContentPane(raiz);
        d.getRootPane().setDefaultButton(bSim);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.pack();
        d.setMinimumSize(new Dimension(470, 0));
        d.setLocationRelativeTo(janela);
        d.setVisible(true); // bloqueia até fechar
        return resposta[0];
    }

    /** Evita que &, < e > do texto sejam interpretados como HTML; \n vira <br>. */
    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    /** Círculo colorido com o símbolo do tipo da mensagem. */
    private static class Selo extends JComponent {
        private static final long serialVersionUID = 1L;
        private final Tipo tipo;

        Selo(Tipo tipo) {
            this.tipo = tipo;
            setPreferredSize(new Dimension(48, 48));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color cor;
            switch (tipo) {
                case SUCESSO:
                    cor = Tema.SUCESSO;
                    break;
                case AVISO:
                    cor = Tema.AVISO;
                    break;
                case ERRO:
                    cor = Tema.PERIGO;
                    break;
                case PERGUNTA:
                    cor = Tema.PRIMARIA_ESCURA;
                    break;
                default:
                    cor = Tema.INFO;
                    break;
            }
            g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 28));
            g2.fillOval(0, 0, 47, 47);
            g2.setColor(cor);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (tipo) {
                case SUCESSO:
                    g2.drawPolyline(new int[]{14, 21, 34}, new int[]{25, 32, 16}, 3);
                    break;
                case ERRO:
                    g2.drawLine(16, 16, 31, 31);
                    g2.drawLine(31, 16, 16, 31);
                    break;
                case AVISO:
                    g2.drawLine(24, 12, 24, 28);
                    g2.fillOval(22, 33, 4, 4);
                    break;
                case PERGUNTA:
                    g2.setFont(Tema.FONTE_TITULO);
                    g2.drawString("?", 18, 34);
                    break;
                default:
                    g2.drawLine(24, 21, 24, 35);
                    g2.fillOval(22, 12, 4, 4);
                    break;
            }
            g2.dispose();
        }
    }

    // Ação usada para fechar com ESC (mantida para clareza de leitura)
    @SuppressWarnings("unused")
    private static final class FecharAcao extends AbstractAction {
        private static final long serialVersionUID = 1L;
        private final JDialog d;

        FecharAcao(JDialog d) {
            this.d = d;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            d.dispose();
        }
    }
}
