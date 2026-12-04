package construmax.exception;

/**
 * Lançada quando uma operação (venda, edição de venda, exclusão de compra...)
 * deixaria o estoque de um produto negativo.
 */
public class EstoqueInsuficienteException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
