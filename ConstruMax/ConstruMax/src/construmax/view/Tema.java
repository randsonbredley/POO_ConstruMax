package construmax.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Identidade visual do sistema: cores, fontes e ajustes globais do Swing.
 * Paleta inspirada em obra: azul-petróleo escuro (concreto/aço) + laranja (capacete de obra).
 * Mudando as cores aqui, a aplicação inteira muda.
 */
public final class Tema {

    // ---- Cores ----
    public static final Color FUNDO = new Color(0xF3F5F9);
    public static final Color BRANCO = Color.WHITE;
    public static final Color SIDEBAR = new Color(0x18212F);
    public static final Color SIDEBAR_HOVER = new Color(0x233146);
    public static final Color SIDEBAR_ATIVO = new Color(0x2C3B52);
    public static final Color PRIMARIA = new Color(0xF28C28);
    public static final Color PRIMARIA_ESCURA = new Color(0xD9741A);
    public static final Color PRIMARIA_CLARA = new Color(0xFFF1E0);
    public static final Color TEXTO = new Color(0x1F2937);
    public static final Color TEXTO_SUAVE = new Color(0x6B7280);
    public static final Color BORDA = new Color(0xE2E6EC);
    public static final Color BORDA_CAMPO = new Color(0xCDD3DB);
    public static final Color ZEBRA = new Color(0xFAFBFC);
    public static final Color SELECAO = new Color(0xFFEBD3);
    public static final Color SUCESSO = new Color(0x15803D);
    public static final Color PERIGO = new Color(0xDC2626);
    public static final Color AVISO = new Color(0xB45309);
    public static final Color INFO = new Color(0x2563EB);

    // ---- Fontes (a primeira família instalada na máquina é usada) ----
    private static final String FAMILIA = escolherFamilia();
    public static final Font FONTE = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font FONTE_NEGRITO = new Font(FAMILIA, Font.BOLD, 13);
    public static final Font FONTE_PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font FONTE_PEQUENA_NEGRITO = new Font(FAMILIA, Font.BOLD, 12);
    public static final Font FONTE_TITULO = new Font(FAMILIA, Font.BOLD, 24);
    public static final Font FONTE_SECAO = new Font(FAMILIA, Font.BOLD, 15);
    public static final Font FONTE_KPI = new Font(FAMILIA, Font.BOLD, 24);
    public static final Font FONTE_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private Tema() {
    }

    private static String escolherFamilia() {
        Set<String> instaladas = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        String[] preferidas = {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Noto Sans", "DejaVu Sans", "Arial"};
        for (String f : preferidas) {
            if (instaladas.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Deve ser chamado UMA vez, antes de criar qualquer janela. */
    public static void aplicar() {
        try {
            // Look and Feel "cross-platform" (Metal): igual em Windows, Linux e Mac.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // se falhar, segue com o padrão
        }
        // Troca a fonte de TODOS os componentes de uma vez.
        Enumeration<Object> chaves = UIManager.getDefaults().keys();
        while (chaves.hasMoreElements()) {
            Object chave = chaves.nextElement();
            if (UIManager.get(chave) instanceof FontUIResource) {
                UIManager.put(chave, new FontUIResource(FONTE));
            }
        }
        UIManager.put("ToolTip.background", new Color(0x1F2937));
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", javax.swing.BorderFactory.createEmptyBorder(5, 9, 5, 9));
        UIManager.put("Panel.background", FUNDO);
        UIManager.put("SplitPane.background", FUNDO);
    }
}
