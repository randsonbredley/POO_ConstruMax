package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Formatador;
import construmax.util.Senha;
import construmax.util.Validador;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Funcionário da loja: quem entra no sistema (login) e fica registrado como
 * vendedor/responsável nas vendas e compras.
 *
 * Herda nome, telefone, e-mail e endereço de {@link Pessoa}.
 * A senha NUNCA é guardada em texto: só o sal + hash (veja {@link Senha}).
 */
public class Funcionario extends Pessoa {

    private static final long serialVersionUID = 1L;
    private static final Pattern PADRAO_LOGIN = Pattern.compile("^[a-z0-9._]{3,20}$");

    private String cpf = "";
    private String login = "";
    private String sal = "";
    private String hashSenha = "";
    private PerfilUsuario perfil = PerfilUsuario.VENDEDOR;
    private boolean ativo = true;
    /** Se true, o funcionário é obrigado a trocar a senha no próximo acesso (senha temporária). */
    private boolean trocarSenha;

    // ---------------- senha ----------------

    /** Define uma nova senha (guarda sal + hash). */
    public void definirSenha(String senhaEmTexto) {
        this.sal = Senha.novoSal();
        this.hashSenha = Senha.hash(senhaEmTexto, sal);
    }

    public boolean senhaConfere(String senhaEmTexto) {
        return !hashSenha.isEmpty() && Senha.confere(senhaEmTexto, sal, hashSenha);
    }

    public boolean temSenha() {
        return !hashSenha.isEmpty();
    }

    // ---------------- regras ----------------

    public boolean isAdministrador() {
        return perfil == PerfilUsuario.ADMINISTRADOR;
    }

    @Override
    public String getDocumentoFormatado() {
        return Formatador.cpf(cpf);
    }

    /** Validação dos dados cadastrais (a senha é validada pelo FuncionarioService). */
    public void validar() throws ValidacaoException {
        validarDadosComuns();
        if (!Validador.cpfValido(cpf)) {
            throw new ValidacaoException("CPF inválido.");
        }
        if (!PADRAO_LOGIN.matcher(login).matches()) {
            throw new ValidacaoException("Login inválido: use de 3 a 20 caracteres entre letras minúsculas, "
                    + "números, ponto (.) ou sublinhado (_), sem espaços nem acentos.");
        }
        if (perfil == null) {
            throw new ValidacaoException("Selecione o perfil do funcionário.");
        }
    }

    // ---------------- getters / setters ----------------

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = Formatador.apenasDigitos(cpf);
    }

    public String getLogin() {
        return login;
    }

    /** O login é sempre guardado em minúsculas e sem espaços nas pontas. */
    public void setLogin(String login) {
        this.login = login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public boolean isTrocarSenha() {
        return trocarSenha;
    }

    public void setTrocarSenha(boolean trocarSenha) {
        this.trocarSenha = trocarSenha;
    }
}
