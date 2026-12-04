package construmax.exception;

/**
 * Lançada quando um registro procurado por código (id) não existe mais
 * (ex.: foi excluído por outra operação).
 */
public class RegistroNaoEncontradoException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public RegistroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
