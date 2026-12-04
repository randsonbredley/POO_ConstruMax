package construmax.view;

import construmax.exception.NegocioException;
import construmax.exception.ValidacaoException;
import construmax.model.Funcionario;
import construmax.model.PerfilUsuario;
import construmax.service.Sistema;
import construmax.util.Copia;

import java.awt.Window;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Cadastro/edição de funcionário (somente o administrador chega aqui).
 * Ao EDITAR, deixar a senha em branco mantém a senha atual.
 * O administrador não pode se desativar nem rebaixar o próprio perfil (a tela já bloqueia os campos).
 */
public class FuncionarioDialog extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Funcionario editando;

    private final JTextField tfNome = Ui.campo();
    private final JTextField tfCpf = Ui.campo();
    private final JTextField tfLogin = Ui.campo();
    private final JComboBox<PerfilUsuario> cbPerfil = Ui.combo(PerfilUsuario.values());
    private final JPasswordField pfSenha = Ui.senha();
    private final JPasswordField pfConfirma = Ui.senha();
    private final JTextField tfTelefone = Ui.campo();
    private final JTextField tfEmail = Ui.campo();
    private final JCheckBox ckAtivo = new JCheckBox("Funcionário ativo (pode entrar no sistema)", true);

    public FuncionarioDialog(Window dono, Sistema sistema, Funcionario existente) {
        super(dono, existente == null ? "Novo funcionário" : "Editar funcionário");
        this.sistema = sistema;
        this.editando = existente == null ? null : Copia.profunda(existente);

        ckAtivo.setOpaque(false);
        ckAtivo.setFont(Tema.FONTE);

        String dicaSenha = editando == null ? "Senha provisória * (mín. 6)" : "Nova senha (vazio = manter)";
        Ui.Grade g = new Ui.Grade();
        g.adicionar("Nome completo *", tfNome, 0, 0, 2);
        g.adicionar("CPF *", tfCpf, 0, 1, 1);
        g.adicionar("Perfil de acesso", cbPerfil, 1, 1, 1);
        g.adicionar("Login * (3-20: letras, números, . ou _)", tfLogin, 0, 2, 2);
        g.adicionar(dicaSenha, pfSenha, 0, 3, 1);
        g.adicionar("Repita a senha", pfConfirma, 1, 3, 1);
        g.adicionar("Telefone (com DDD)", tfTelefone, 0, 4, 1);
        g.adicionar("E-mail", tfEmail, 1, 4, 1);
        g.adicionar(null, ckAtivo, 0, 5, 2);

        cbPerfil.setSelectedItem(PerfilUsuario.VENDEDOR); // padrão mais seguro para um novo cadastro
        if (editando != null) {
            tfNome.setText(editando.getNome());
            tfCpf.setText(editando.getDocumentoFormatado());
            tfLogin.setText(editando.getLogin());
            cbPerfil.setSelectedItem(editando.getPerfil());
            tfTelefone.setText(editando.getTelefone());
            tfEmail.setText(editando.getEmail());
            ckAtivo.setSelected(editando.isAtivo());
            // o próprio administrador logado não pode se rebaixar nem se desativar
            Funcionario eu = sistema.sessao.getUsuario();
            if (eu != null && eu.getId().equals(editando.getId())) {
                cbPerfil.setEnabled(false);
                ckAtivo.setEnabled(false);
            }
        }

        montar(editando == null ? "Novo funcionário" : "Editar funcionário",
                editando == null
                        ? "O funcionário deverá trocar a senha provisória no primeiro acesso."
                        : "Funcionários com vendas/compras não podem ser excluídos: desative-os.",
                g, editando == null ? "Cadastrar funcionário" : "Salvar funcionário");
    }

    @Override
    protected void salvar() throws NegocioException {
        String senha = new String(pfSenha.getPassword());
        if (!senha.equals(new String(pfConfirma.getPassword()))) {
            throw new ValidacaoException("A confirmação da senha não confere.");
        }
        Funcionario f = editando != null ? editando : new Funcionario();
        f.setNome(tfNome.getText());
        f.setCpf(tfCpf.getText());
        f.setLogin(tfLogin.getText());
        f.setPerfil((PerfilUsuario) cbPerfil.getSelectedItem());
        f.setTelefone(tfTelefone.getText());
        f.setEmail(tfEmail.getText());
        f.setAtivo(ckAtivo.isSelected());
        sistema.funcionarios.salvar(f, senha);
    }
}
