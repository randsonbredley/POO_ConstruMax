package construmax.exception;

/**
 * Lançada quando os dados informados pelo usuário são inválidos
 * (campo vazio, CPF inválido, preço negativo, data mal formatada...).
 */
public class ValidacaoException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
