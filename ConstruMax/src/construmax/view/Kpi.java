package construmax.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Cartão de indicador (KPI): título pequeno, valor grande e uma observação embaixo. */
public class Kpi extends Cartao {

    private static final long serialVersionUID = 1L;

    private final JLabel lblValor = new JLabel("-");
    private final JLabel lblRodape = new JLabel(" ");
    private final Color cor;

    public Kpi(String titulo, Color cor) {
        this.cor = cor;
        setLayout(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 16));

        JLabel lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(Tema.FONTE_PEQUENA_NEGRITO);
        lblTitulo.setForeground(Tema.TEXTO_SUAVE);

        lblValor.setFont(Tema.FONTE_KPI);
        lblValor.setForeground(Tema.TEXTO);
        lblRodape.setFont(Tema.FONTE_PEQUENA);
        lblRodape.setForeground(Tema.TEXTO_SUAVE);

        JPanel miolo = new JPanel(new BorderLayout(0, 2));
        miolo.setOpaque(false);
        miolo.add(lblValor, BorderLayout.CENTER);
        miolo.add(lblRodape, BorderLayout.SOUTH);

        add(lblTitulo, BorderLayout.NORTH);
        add(miolo, BorderLayout.CENTER);
    }

    public void setValor(String valor, String rodape) {
        lblValor.setText(valor);
        lblRodape.setText(rodape == null || rodape.isEmpty() ? " " : rodape);
    }

    public void setCorValor(Color c) {
        lblValor.setForeground(c);
    }

    /** Faixa colorida na esquerda do cartão. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.fillRoundRect(0, 14, 5, getHeight() - 31, 5, 5);
        g2.dispose();
    }
}
