package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Formatador;
import construmax.util.Validador;

/**
 * Fornecedor (de quem a loja COMPRA mercadoria). Sempre pessoa jurídica (CNPJ).
 */
public class Fornecedor extends Pessoa {

    private static final long serialVersionUID = 1L;

    private String cnpj = "";
    private String contato = ""; // nome do representante comercial

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = Formatador.apenasDigitos(cnpj);
    }

    public String getContato() {
        return contato;
    }

    public void setContato(String contato) {
        this.contato = contato == null ? "" : contato.trim();
    }

    @Override
    public String getDocumentoFormatado() {
        return Formatador.cnpj(cnpj);
    }

    public void validar() throws ValidacaoException {
        validarDadosComuns();
        if (!Validador.cnpjValido(cnpj)) {
            throw new ValidacaoException("CNPJ inválido.");
        }
    }
}
