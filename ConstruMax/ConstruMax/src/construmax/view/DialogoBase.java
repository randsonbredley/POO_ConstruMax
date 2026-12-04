package construmax.view;

import construmax.exception.NegocioException;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Esqueleto de todas as janelas de cadastro (produto, cliente, venda...):
 * cabeçalho com título, área de conteúdo e rodapé com [Cancelar] [Salvar].
 *
 * Padrão "Template Method": a base cuida do layout e do fluxo de salvar
 * (tratando as exceções de negócio com uma mensagem amigável) e as
 * subclasses só implementam {@link #salvar()}.
 */
public abstract class DialogoBase extends JDialog {

    private static final long serialVersionUID = 1L;

    private boolean confirmado;
    protected final Botao btnSalvar;
    protected final Botao btnCancelar = new Botao("Cancelar", Botao.Estilo.SECUNDARIO);

    protected DialogoBase(Window dono, String titulo) {
        super(dono, titulo, JDialog.DEFAULT_MODALITY_TYPE);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        btnSalvar = new Botao("Salvar", Botao.Estilo.PRIMARIO);
    }

    /**
     * Monta a janela. Deve ser chamado no FINAL do construtor da subclasse,
     * quando todos os campos já foram criados.
     */
    protected final void montar(String tituloCabecalho, String subtitulo, JComponent conteudo, String textoSalvar) {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FUNDO);

        // cabeçalho
        JPanel cab = new JPanel(new BorderLayout(0, 2));
        cab.setBackground(Tema.BRANCO);
        cab.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(18, 26, 16, 26)));
        JLabel t = new JLabel(tituloCabecalho);
        t.setFont(Tema.FONTE_TITULO.deriveFont(java.awt.Font.BOLD, 20f));
        t.setForeground(Tema.TEXTO);
        JLabel s = Ui.subtitulo(subtitulo);
        cab.add(t, BorderLayout.NORTH);
        cab.add(s, BorderLayout.CENTER);

        // conteúdo
        JPanel miolo = new JPanel(new BorderLayout());
        miolo.setOpaque(false);
        miolo.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
        miolo.add(conteudo, BorderLayout.CENTER);

        // rodapé
        btnSalvar.setText(textoSalvar);
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rodape.setBackground(Tema.BRANCO);
        rodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        rodape.add(btnCancelar);
        rodape.add(btnSalvar);

        raiz.add(cab, BorderLayout.NORTH);
        raiz.add(miolo, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);

        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> tentarSalvar());
        getRootPane().setDefaultButton(btnSalvar);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        pack();
        Dimension d = getSize();
        setMinimumSize(new Dimension(Math.max(d.width, 600), d.height));
        setLocationRelativeTo(getOwner());
    }

    private void tentarSalvar() {
        try {
            salvar();            // se não lançar exceção, deu certo
            confirmado = true;
            dispose();
        } catch (NegocioException ex) {
            // erros "esperados": campo inválido, regra violada, estoque insuficiente...
            Mensagem.erro(this, ex.getMessage());
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            Mensagem.erro(this, "Erro inesperado: " + ex);
        }
    }

    /** Valida os campos e grava (via Service). Lance NegocioException para recusar. */
    protected abstract void salvar() throws NegocioException;

    public boolean foiConfirmado() {
        return confirmado;
    }

    /** Atalho para as subclasses mostrarem avisos sem repetir código. */
    protected Component janela() {
        return this;
    }
}
