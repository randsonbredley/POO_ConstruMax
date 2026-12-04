package construmax.view;

import construmax.util.Formatador;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;

/**
 * Gráfico de barras desenhado à mão com Java2D (sem bibliotecas externas).
 * Mostra grade, valores no eixo Y, a barra de maior valor em laranja-escuro
 * e uma dica (tooltip) com o valor exato ao passar o mouse.
 */
public class GraficoBarras extends JComponent {

    private static final long serialVersionUID = 1L;

    private List<String> rotulos = new ArrayList<>();
    private List<BigDecimal> valores = new ArrayList<>();
    private final List<Rectangle> areas = new ArrayList<>();
    private String textoVazio = "Sem vendas no período";
    private int indiceSobre = -1;

    public GraficoBarras() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 220));
        ToolTipManager.sharedInstance().registerComponent(this);
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int novo = indiceEm(e.getX(), e.getY());
                if (novo != indiceSobre) {
                    indiceSobre = novo;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                indiceSobre = -1;
                repaint();
            }
        });
    }

    public void setDados(List<String> rotulos, List<BigDecimal> valores) {
        this.rotulos = new ArrayList<>(rotulos);
        this.valores = new ArrayList<>(valores);
        repaint();
    }

    public void setTextoVazio(String t) {
        this.textoVazio = t;
    }

    private int indiceEm(int x, int y) {
        for (int i = 0; i < areas.size(); i++) {
            Rectangle r = areas.get(i);
            // a "área sensível" é a coluna inteira, não só a barra (mais fácil de acertar)
            if (x >= r.x - 2 && x <= r.x + r.width + 2 && y >= 6 && y <= getHeight() - 20) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = indiceEm(e.getX(), e.getY());
        if (i < 0 || i >= valores.size()) {
            return null;
        }
        return rotulos.get(i) + "  •  " + Formatador.moeda(valores.get(i));
    }

    /** Arredonda o máximo para um valor "bonito" (1, 2, 2,5, 5 ou 10 x potência de 10). */
    private static double maximoBonito(double max) {
        if (max <= 0) {
            return 1;
        }
        double magnitude = Math.pow(10, Math.floor(Math.log10(max)));
        double[] passos = {1, 2, 2.5, 5, 10};
        for (double p : passos) {
            if (max <= p * magnitude) {
                return p * magnitude;
            }
        }
        return 10 * magnitude;
    }

    private static String abreviar(double v) {
        DecimalFormat df = new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(Formatador.PT_BR));
        if (v >= 1000) {
            return df.format(v / 1000.0) + " mil";
        }
        return df.format(v);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Tema.FONTE_PEQUENA);
        FontMetrics fm = g2.getFontMetrics();
        areas.clear();

        int w = getWidth();
        int h = getHeight();

        if (valores.isEmpty()) {
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.drawString(textoVazio, (w - fm.stringWidth(textoVazio)) / 2, h / 2);
            g2.dispose();
            return;
        }

        double max = 0;
        int indiceMax = 0;
        for (int i = 0; i < valores.size(); i++) {
            if (valores.get(i).doubleValue() > max) {
                max = valores.get(i).doubleValue();
                indiceMax = i;
            }
        }
        double topo = maximoBonito(max);

        int margemEsq = 52;
        int margemDir = 8;
        int margemTopo = 10;
        int margemBase = 26;
        int areaW = w - margemEsq - margemDir;
        int areaH = h - margemTopo - margemBase;
        int base = margemTopo + areaH;

        // grade horizontal + valores do eixo Y
        int divisoes = 4;
        for (int i = 0; i <= divisoes; i++) {
            int y = base - (int) Math.round(areaH * i / (double) divisoes);
            g2.setColor(i == 0 ? new Color(0xCDD3DB) : new Color(0xEEF0F4));
            g2.drawLine(margemEsq, y, margemEsq + areaW, y);
            String r = abreviar(topo * i / divisoes);
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.drawString(r, margemEsq - 8 - fm.stringWidth(r), y + fm.getAscent() / 2 - 1);
        }

        // barras
        int n = valores.size();
        double faixa = areaW / (double) n;
        int larguraBarra = (int) Math.max(3, Math.min(34, faixa * 0.64));
        int cadaQuantos = (int) Math.max(1, Math.ceil(n / Math.max(1.0, areaW / 46.0)));

        for (int i = 0; i < n; i++) {
            double v = valores.get(i).doubleValue();
            int altura = (int) Math.round(areaH * (v / topo));
            if (v > 0 && altura < 3) {
                altura = 3;
            }
            int x = margemEsq + (int) Math.round(faixa * i + (faixa - larguraBarra) / 2.0);
            Rectangle r = new Rectangle(x, base - altura, larguraBarra, altura);
            areas.add(r);

            Color cor = i == indiceMax ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
            if (i == indiceSobre) {
                cor = new Color(0x1F2A3A);
            }
            g2.setColor(cor);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
            if (r.height > 6) {
                g2.fillRect(r.x, r.y + r.height - 5, r.width, 5); // base reta, topo arredondado
            }

            if (i % cadaQuantos == 0) {
                String rot = rotulos.get(i);
                g2.setColor(Tema.TEXTO_SUAVE);
                g2.drawString(rot, x + larguraBarra / 2 - fm.stringWidth(rot) / 2, base + 16);
            }
        }
        g2.dispose();
    }
}
