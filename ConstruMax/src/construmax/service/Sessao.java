package construmax.service;

import construmax.exception.AcessoNegadoException;
import construmax.model.Funcionario;

/**
 * "Quem está usando o sistema agora". Existe UMA sessão por execução do programa.
 *
 * Os serviços de venda e compra perguntam à sessão quem é o usuário para gravar o
 * VENDEDOR / RESPONSÁVEL. Assim a tela não precisa (nem consegue) informar um vendedor
 * falso: o nome vem sempre de quem fez login.
 */
public class Sessao {

    private Funcionario usuario;

    public void entrar(Funcionario f) {
        this.usuario = f;
    }

    public void sair() {
        this.usuario = null;
    }

    public Funcionario getUsuario() {
        return usuario;
    }

    public boolean temUsuario() {
        return usuario != null;
    }

    /** Devolve o usuário logado ou lança exceção se ninguém fez login. */
    public Funcionario exigirUsuario() throws AcessoNegadoException {
        if (usuario == null) {
            throw new AcessoNegadoException("Faça login para continuar.");
        }
        return usuario;
    }

    /** Exige um usuário logado com perfil de administrador. */
    public Funcionario exigirAdministrador() throws AcessoNegadoException {
        Funcionario u = exigirUsuario();
        if (!u.isAdministrador()) {
            throw new AcessoNegadoException("Acesso restrito: apenas administradores podem executar esta ação.");
        }
        return u;
    }
}
