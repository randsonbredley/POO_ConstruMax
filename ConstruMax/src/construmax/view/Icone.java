package construmax.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.Icon;

/**
 * Ícones desenhados em código (Java2D). Vantagem: não dependem de arquivos de imagem
 * nem de fontes especiais, ficam nítidos em qualquer tamanho e podem mudar de cor.
 * Todos são desenhados numa grade imaginária de 20x20 e depois escalados.
 */
public class Icone implements Icon {

    public enum Tipo { PAINEL, PRODUTO, CLIENTE, FORNECEDOR, VENDA, COMPRA, RELATORIO, MAIS, EDITAR, LIXEIRA, OLHO, FATURA, BUSCA, EQUIPE, CHAVE, SAIR }

    private final Tipo tipo;
    private final int tamanho;
    private Color cor;

    public Icone(Tipo tipo, int tamanho, Color cor) {
        this.tipo = tipo;
        this.tamanho = tamanho;
        this.cor = cor;
    }

    public void setCor(Color cor) {
        this.cor = cor;
    }

    @Override
    public int getIconWidth() {
        return tamanho;
    }

    @Override
    public int getIconHeight() {
        return tamanho;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double escala = tamanho / 20.0;
        g2.scale(escala, escala);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (tipo) {
            case PAINEL:
                g2.drawRoundRect(2, 2, 7, 7, 2, 2);
                g2.drawRoundRect(11, 2, 7, 7, 2, 2);
                g2.drawRoundRect(2, 11, 7, 7, 2, 2);
                g2.drawRoundRect(11, 11, 7, 7, 2, 2);
                break;
            case PRODUTO: // caixa aberta
                g2.drawRoundRect(2, 3, 16, 4, 2, 2);
                g2.drawRoundRect(3, 7, 14, 10, 2, 2);
                g2.drawLine(8, 11, 12, 11);
                break;
            case CLIENTE: // pessoa
                g2.drawOval(6, 2, 8, 8);
                g2.drawArc(3, 12, 14, 12, 0, 180);
                break;
            case FORNECEDOR: // caminhão
                g2.drawRect(1, 5, 10, 9);
                g2.drawPolyline(new int[]{11, 15, 18, 18, 11}, new int[]{8, 8, 11, 14, 14}, 5);
                g2.fillOval(3, 13, 5, 5);
                g2.fillOval(13, 13, 5, 5);
                break;
            case VENDA: // carrinho
                g2.drawPolyline(new int[]{1, 4, 6, 16, 18, 5}, new int[]{3, 3, 12, 12, 6, 6}, 6);
                g2.fillOval(6, 14, 4, 4);
                g2.fillOval(13, 14, 4, 4);
                break;
            case COMPRA: // seta entrando na bandeja
                g2.drawLine(10, 2, 10, 12);
                g2.drawPolyline(new int[]{6, 10, 14}, new int[]{8, 12, 8}, 3);
                g2.drawPolyline(new int[]{3, 3, 17, 17}, new int[]{12, 17, 17, 12}, 4);
                break;
            case RELATORIO: // barras
                g2.fillRoundRect(3, 10, 4, 8, 2, 2);
                g2.fillRoundRect(8, 4, 4, 14, 2, 2);
                g2.fillRoundRect(13, 8, 4, 10, 2, 2);
                break;
            case MAIS:
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(10, 4, 10, 16);
                g2.drawLine(4, 10, 16, 10);
                break;
            case EDITAR: // lápis
                g2.drawPolyline(new int[]{3, 3, 7, 17, 14, 3}, new int[]{17, 13, 13, 3, 3, 17}, 3);
                g2.drawLine(3, 17, 7, 16);
                g2.drawLine(3, 17, 4, 13);
                g2.drawLine(4, 13, 14, 3);
                g2.drawLine(7, 16, 17, 6);
                g2.drawLine(14, 3, 17, 6);
                break;
            case LIXEIRA:
                g2.drawLine(3, 5, 17, 5);
                g2.drawLine(8, 3, 12, 3);
                g2.drawPolyline(new int[]{5, 6, 7, 13, 14, 15}, new int[]{5, 17, 18, 18, 17, 5}, 6);
                g2.drawLine(8, 8, 8, 15);
                g2.drawLine(12, 8, 12, 15);
                break;
            case OLHO:
                g2.drawArc(2, 4, 16, 12, 0, 180);
                g2.drawArc(2, 4, 16, 12, 180, 180);
                g2.fillOval(8, 8, 4, 4);
                break;
            case FATURA: // folha com linhas
                g2.drawRoundRect(4, 2, 12, 16, 2, 2);
                g2.drawLine(7, 7, 13, 7);
                g2.drawLine(7, 10, 13, 10);
                g2.drawLine(7, 13, 11, 13);
                break;
            case BUSCA:
                g2.drawOval(3, 3, 10, 10);
                g2.drawLine(12, 12, 17, 17);
                break;
            case EQUIPE: // duas pessoas
                g2.drawOval(3, 3, 6, 6);
                g2.drawArc(0, 11, 12, 10, 0, 180);
                g2.drawOval(11, 4, 5, 5);
                g2.drawArc(10, 12, 9, 8, 0, 180);
                break;
            case CHAVE:
                g2.drawOval(2, 2, 8, 8);
                g2.drawLine(9, 9, 18, 18);
                g2.drawLine(14, 14, 17, 11);
                g2.drawLine(16, 16, 18, 14);
                break;
            case SAIR: // porta com seta
                g2.drawPolyline(new int[]{9, 3, 3, 9}, new int[]{3, 3, 17, 17}, 4);
                g2.drawLine(8, 10, 17, 10);
                g2.drawPolyline(new int[]{13, 17, 13}, new int[]{6, 10, 14}, 3);
                break;
            default:
                break;
        }
        g2.dispose();
    }

    /** Logo da loja (quadrado laranja com tijolos), usado na barra lateral e no ícone da janela. */
    public static BufferedImage logo(int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double e = tamanho / 40.0;
        g2.scale(e, e);
        g2.setColor(Tema.PRIMARIA);
        g2.fillRoundRect(0, 0, 40, 40, 11, 11);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // 3 fileiras de tijolos
        g2.drawRoundRect(8, 9, 24, 22, 3, 3);
        g2.drawLine(8, 16, 32, 16);
        g2.drawLine(8, 24, 32, 24);
        g2.drawLine(20, 9, 20, 16);
        g2.drawLine(14, 16, 14, 24);
        g2.drawLine(26, 16, 26, 24);
        g2.drawLine(20, 24, 20, 31);
        g2.dispose();
        return img;
    }
}
