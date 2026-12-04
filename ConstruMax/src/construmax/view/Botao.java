package construmax.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Icon;
import javax.swing.JButton;

/**
 * Botão arredondado com 4 estilos e efeito de passar o mouse / clicar.
 * Todo o desenho é feito em paintComponent (Java2D), por isso fica igual em qualquer sistema.
 */
public class Botao extends JButton {

    private static final long serialVersionUID = 1L;

    public enum Estilo { PRIMARIO, SECUNDARIO, PERIGO, FANTASMA }

    private final Estilo estilo;
    private boolean sobre;
    private boolean pressionado;

    public Botao(String texto, Estilo estilo) {
        this(texto, estilo, null);
    }

    public Botao(String texto, Estilo estilo, Icon icone) {
        super(texto, icone);
        this.estilo = estilo;
        setFont(Tema.FONTE_NEGRITO);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setIconTextGap(8);
        setMargin(new java.awt.Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 16, 9, 16));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sobre = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sobre = false;
                pressionado = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressionado = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressionado = false;
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int largura = fm.stringWidth(getText()) + 32;
        if (getIcon() != null) {
            largura += getIcon().getIconWidth() + (getText().isEmpty() ? 0 : getIconTextGap());
        }
        return new Dimension(largura, Math.max(38, fm.getHeight() + 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color fundo;
        Color texto;
        Color borda = null;
        boolean ativo = isEnabled();

        switch (estilo) {
            case PRIMARIO:
                fundo = !ativo ? new Color(0xF6C99A) : pressionado ? new Color(0xB85F10) : sobre ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
                texto = Color.WHITE;
                break;
            case PERIGO:
                fundo = !ativo ? new Color(0xF3D0D0) : pressionado ? new Color(0x991B1B) : sobre ? new Color(0xB91C1C) : Tema.PERIGO;
                texto = Color.WHITE;
                break;
            case FANTASMA:
                fundo = pressionado ? new Color(0xE5E7EB) : sobre && ativo ? new Color(0xEEF0F3) : new Color(0, 0, 0, 0);
                texto = ativo ? Tema.TEXTO : new Color(0xA0A7B1);
                break;
            default: // SECUNDARIO
                fundo = pressionado ? new Color(0xE5E7EB) : sobre && ativo ? new Color(0xF3F4F6) : Tema.BRANCO;
                texto = ativo ? Tema.TEXTO : new Color(0xA0A7B1);
                borda = Tema.BORDA_CAMPO;
                break;
        }

        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (borda != null) {
            g2.setColor(borda);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }

        // Conteúdo (ícone + texto) centralizado
        FontMetrics fm = g2.getFontMetrics(getFont());
        g2.setFont(getFont());
        Icon icone = getIcon();
        int larguraTexto = fm.stringWidth(getText());
        int larguraIcone = icone == null ? 0 : icone.getIconWidth();
        int espaco = (icone != null && !getText().isEmpty()) ? getIconTextGap() : 0;
        int x = (getWidth() - (larguraIcone + espaco + larguraTexto)) / 2;
        if (icone != null) {
            if (icone instanceof Icone) {
                ((Icone) icone).setCor(texto);
            }
            icone.paintIcon(this, g2, x, (getHeight() - icone.getIconHeight()) / 2);
            x += larguraIcone + espaco;
        }
        g2.setColor(texto);
        g2.drawString(getText(), x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
