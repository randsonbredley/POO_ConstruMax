package construmax.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Painel "cartão": fundo branco, cantos arredondados, borda fina e sombra suave. */
public class Cartao extends JPanel {

    private static final long serialVersionUID = 1L;

    public Cartao() {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 3;
        // sombra: 2 retângulos translúcidos deslocados para baixo
        g2.setColor(new java.awt.Color(16, 24, 40, 10));
        g2.fillRoundRect(0, 2, w, h, 16, 16);
        g2.setColor(new java.awt.Color(16, 24, 40, 8));
        g2.fillRoundRect(0, 3, w, h, 16, 16);
        // corpo do cartão
        g2.setColor(Tema.BRANCO);
        g2.fillRoundRect(0, 0, w, h, 16, 16);
        g2.setColor(Tema.BORDA);
        g2.drawRoundRect(0, 0, w, h, 16, 16);
        g2.dispose();
    }
}
