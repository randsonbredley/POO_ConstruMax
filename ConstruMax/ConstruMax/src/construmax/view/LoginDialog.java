package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Funcionario;
import construmax.service.FuncionarioService;
import construmax.service.Sistema;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Tela de LOGIN (modal). Esquerda: marca da loja; direita: login + senha.
 * Use {@link #pedir(Window, Sistema)}: devolve o funcionário autenticado ou null se a pessoa fechar a tela.
 *
 * Por segurança, a mensagem de erro é a mesma para "login inexistente" e "senha errada".
 */
public class LoginDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JTextField tfLogin = Ui.campo();
    private final JPasswordField pfSenha = Ui.senha();
    private final JLabel lblErro = new JLabel(" ");
    private transient Funcionario autenticado;

    private LoginDialog(Window dono, Sistema sistema) {
        super(dono, "ConstruMax - Entrar", JDialog.DEFAULT_MODALITY_TYPE);
        this.sistema = sistema;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setIconImage(Icone.logo(64));

        // ----- lado esquerdo: marca -----
        JPanel marca = new JPanel(new GridBagLayout());
        marca.setBackground(Tema.SIDEBAR);
        marca.setPreferredSize(new Dimension(260, 0));
        JPanel pilha = new JPanel();
        pilha.setOpaque(false);
        pilha.setLayout(new javax.swing.BoxLayout(pilha, javax.swing.BoxLayout.Y_AXIS));
        JLabel logo = new JLabel(new ImageIcon(Icone.logo(84)));
        logo.setAlignmentX(0.5f);
        JLabel nome = new JLabel("ConstruMax");
        nome.setFont(Tema.FONTE_TITULO.deriveFont(java.awt.Font.BOLD, 26f));
        nome.setForeground(Color.WHITE);
        nome.setAlignmentX(0.5f);
        JLabel sub = new JLabel("Materiais de Construção");
        sub.setFont(Tema.FONTE_PEQUENA);
        sub.setForeground(new Color(0x9AA6B8));
        sub.setAlignmentX(0.5f);
        pilha.add(logo);
        pilha.add(javax.swing.Box.createVerticalStrut(14));
        pilha.add(nome);
        pilha.add(javax.swing.Box.createVerticalStrut(4));
        pilha.add(sub);
        marca.add(pilha);

        // ----- lado direito: formulário -----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Tema.BRANCO);
        form.setBorder(BorderFactory.createEmptyBorder(30, 34, 26, 34));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        JLabel t = new JLabel("Bem-vindo(a)");
        t.setFont(Tema.FONTE_TITULO.deriveFont(java.awt.Font.BOLD, 22f));
        t.setForeground(Tema.TEXTO);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 2, 0);
        form.add(t, g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 18, 0);
        form.add(Ui.subtitulo("Entre com o seu login e senha."), g);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 12, 0);
        form.add(Ui.comRotulo("Login", tfLogin), g);
        g.gridy = 3;
        form.add(Ui.comRotulo("Senha", pfSenha), g);

        lblErro.setFont(Tema.FONTE_PEQUENA_NEGRITO);
        lblErro.setForeground(Tema.PERIGO);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 8, 0);
        form.add(lblErro, g);

        Botao entrar = new Botao("Entrar", Botao.Estilo.PRIMARIO);
        entrar.setPreferredSize(new Dimension(100, 40));
        g.gridy = 5;
        g.insets = new Insets(0, 0, 10, 0);
        form.add(entrar, g);

        // dica das credenciais iniciais: só aparece enquanto o admin ainda usa a senha de fábrica
        if (sistema.funcionarios.administradorComSenhaInicial()) {
            JLabel dica = new JLabel("<html>Primeiro acesso: login <b>" + FuncionarioService.LOGIN_PADRAO
                    + "</b> e senha <b>" + FuncionarioService.SENHA_PADRAO + "</b>.</html>");
            dica.setFont(Tema.FONTE_PEQUENA);
            dica.setForeground(Tema.TEXTO_SUAVE);
            g.gridy = 6;
            g.insets = new Insets(0, 0, 0, 0);
            form.add(dica, g);
        }

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(marca, BorderLayout.WEST);
        raiz.add(form, BorderLayout.CENTER);
        setContentPane(raiz);

        entrar.addActionListener(e -> tentar());
        pfSenha.addActionListener(e -> tentar());
        tfLogin.addActionListener(e -> pfSenha.requestFocusInWindow());
        getRootPane().setDefaultButton(entrar);

        pack();
        setSize(Math.max(getWidth(), 700), Math.max(getHeight(), 400));
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private void tentar() {
        char[] senha = pfSenha.getPassword();
        try {
            autenticado = sistema.funcionarios.autenticar(tfLogin.getText(), new String(senha));
            dispose();
        } catch (NegocioException ex) {
            lblErro.setText(ex.getMessage());
            pfSenha.setText("");
            pfSenha.requestFocusInWindow();
        } finally {
            java.util.Arrays.fill(senha, '\0'); // não deixa a senha na memória
        }
    }

    /** Mostra a tela e devolve o funcionário autenticado (ou null se fechou sem entrar). */
    public static Funcionario pedir(Window dono, Sistema sistema) {
        LoginDialog d = new LoginDialog(dono, sistema);
        d.setVisible(true);
        return d.autenticado;
    }
}
