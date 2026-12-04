package construmax.view;

import construmax.exception.PersistenciaException;
import construmax.model.Venda;
import construmax.service.Sistema;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;

/** Mostra a FATURA da venda em texto monoespaçado, com opção de salvar em .txt e imprimir. */
public class FaturaDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public FaturaDialog(Window dono, Sistema sistema, Venda venda) {
        super(dono, "Fatura " + venda.getFatura().getNumero(), DEFAULT_MODALITY_TYPE);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextArea texto = new JTextArea(sistema.faturas.gerarTexto(venda));
        texto.setEditable(false);
        texto.setFont(Tema.FONTE_MONO.deriveFont(12.5f));
        texto.setForeground(Tema.TEXTO);
        texto.setBackground(Tema.BRANCO);
        texto.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        texto.setCaretPosition(0);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Tema.FUNDO);
        centro.setBorder(BorderFactory.createEmptyBorder(16, 18, 8, 18));
        centro.add(Ui.rolagem(texto), BorderLayout.CENTER);

        Botao bSalvar = new Botao("Salvar em arquivo (.txt)", Botao.Estilo.SECUNDARIO, new Icone(Icone.Tipo.FATURA, 16, Tema.TEXTO));
        Botao bImprimir = new Botao("Imprimir", Botao.Estilo.SECUNDARIO);
        Botao bFechar = new Botao("Fechar", Botao.Estilo.PRIMARIO);

        bSalvar.addActionListener(e -> {
            try {
                File f = sistema.faturas.salvarArquivo(venda);
                Mensagem.sucesso(this, "Fatura salva", "Arquivo gravado em:\n" + f.getAbsolutePath());
            } catch (PersistenciaException ex) {
                Mensagem.erro(this, ex.getMessage());
            }
        });
        bImprimir.addActionListener(e -> {
            try {
                texto.print();
            } catch (PrinterException ex) {
                Mensagem.erro(this, "Falha ao imprimir: " + ex.getMessage());
            }
        });
        bFechar.addActionListener(e -> dispose());

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rodape.setBackground(Tema.BRANCO);
        rodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA), BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        rodape.add(bSalvar);
        rodape.add(bImprimir);
        rodape.add(bFechar);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().setDefaultButton(bFechar);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        setSize(new Dimension(720, 640));
        setLocationRelativeTo(dono);
    }
}
