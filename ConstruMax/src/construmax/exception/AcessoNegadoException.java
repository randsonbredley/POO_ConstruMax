package construmax.exception;

/**
 * Lançada quando o usuário logado não tem permissão para a operação
 * (ex.: um vendedor tentando cadastrar funcionários) ou quando não há ninguém logado.
 */
public class AcessoNegadoException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
