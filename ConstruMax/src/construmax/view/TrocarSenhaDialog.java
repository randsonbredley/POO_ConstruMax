package construmax.view;

import construmax.exception.NegocioException;
import construmax.exception.ValidacaoException;
import construmax.service.Sistema;
import construmax.util.Senha;

import java.awt.Window;

import javax.swing.JPasswordField;

/**
 * Troca da PRÓPRIA senha (usuário logado). Também é usada no primeiro acesso, quando o
 * administrador definiu uma senha provisória e o funcionário precisa criar a sua.
 */
public class TrocarSenhaDialog extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JPasswordField pfAtual = Ui.senha();
    private final JPasswordField pfNova = Ui.senha();
    private final JPasswordField pfConfirma = Ui.senha();

    public TrocarSenhaDialog(Window dono, Sistema sistema, boolean obrigatoria) {
        super(dono, "Alterar senha");
        this.sistema = sistema;

        Ui.Grade g = new Ui.Grade();
        g.adicionar("Senha atual *", pfAtual, 0, 0, 2);
        g.adicionar("Nova senha * (mínimo " + Senha.TAMANHO_MINIMO + " caracteres)", pfNova, 0, 1, 2);
        g.adicionar("Repita a nova senha *", pfConfirma, 0, 2, 2);

        montar("Alterar senha",
                obrigatoria ? "Primeiro acesso: crie a sua senha pessoal para continuar."
                        : "Escolha uma senha que só você conheça.",
                g, "Salvar senha");
        if (obrigatoria) {
            btnCancelar.setText("Sair");
        }
    }

    @Override
    protected void salvar() throws NegocioException {
        String nova = new String(pfNova.getPassword());
        if (!nova.equals(new String(pfConfirma.getPassword()))) {
            throw new ValidacaoException("A confirmação não confere com a nova senha.");
        }
        sistema.funcionarios.trocarSenha(new String(pfAtual.getPassword()), nova);
    }
}
