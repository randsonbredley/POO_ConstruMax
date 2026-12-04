package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Formatador;
import construmax.util.Validador;

/**
 * Superclasse ABSTRATA de Cliente e Fornecedor: reúne o que toda "pessoa"
 * (física ou jurídica) tem em comum -> HERANÇA evita código repetido.
 */
public abstract class Pessoa extends Entidade {

    private static final long serialVersionUID = 1L;

    private String nome = "";
    private String telefone = "";
    private String email = "";
    private String endereco = "";

    /** Cada subclasse sabe formatar o seu documento (CPF ou CNPJ) -> POLIMORFISMO. */
    public abstract String getDocumentoFormatado();

    /** Validações que valem para qualquer pessoa. */
    protected void validarDadosComuns() throws ValidacaoException {
        if (Validador.vazio(nome) || nome.trim().length() < 3) {
            throw new ValidacaoException("Informe o nome (mínimo de 3 letras).");
        }
        if (!Validador.vazio(email) && !Validador.emailValido(email)) {
            throw new ValidacaoException("E-mail inválido.");
        }
        if (!Validador.vazio(telefone)) {
            int n = Formatador.apenasDigitos(telefone).length();
            if (n != 10 && n != 11) {
                throw new ValidacaoException("Telefone inválido. Informe o DDD + número (10 ou 11 dígitos).");
            }
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? "" : nome.trim();
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone == null ? "" : telefone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? "" : email.trim();
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco == null ? "" : endereco.trim();
    }

    @Override
    public String toString() {
        return nome;
    }
}
