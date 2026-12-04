package construmax.model;

import construmax.exception.ValidacaoException;
import construmax.util.Formatador;
import construmax.util.Validador;

import java.math.BigDecimal;

/**
 * Cliente da loja. Herda nome/telefone/e-mail/endereço de {@link Pessoa}
 * e acrescenta o tipo de cliente e o documento (CPF ou CNPJ).
 */
public class Cliente extends Pessoa {

    private static final long serialVersionUID = 1L;

    private TipoCliente tipo = TipoCliente.PESSOA_FISICA;
    private String documento = ""; // guardado SÓ com dígitos

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente tipo) {
        this.tipo = tipo == null ? TipoCliente.PESSOA_FISICA : tipo;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = Formatador.apenasDigitos(documento);
    }

    /** Desconto sugerido automaticamente na venda para este tipo de cliente. */
    public BigDecimal getDescontoPadrao() {
        return tipo.getDescontoPadrao();
    }

    @Override
    public String getDocumentoFormatado() {
        return tipo.isPessoaJuridica() ? Formatador.cnpj(documento) : Formatador.cpf(documento);
    }

    /** Regras de validação do cliente (chamada pelo ClienteService antes de salvar). */
    public void validar() throws ValidacaoException {
        validarDadosComuns();
        if (tipo.isPessoaJuridica()) {
            if (!Validador.cnpjValido(documento)) {
                throw new ValidacaoException("CNPJ inválido.");
            }
        } else if (!Validador.cpfValido(documento)) {
            throw new ValidacaoException("CPF inválido.");
        }
    }
}
