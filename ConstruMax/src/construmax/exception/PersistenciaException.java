package construmax.exception;

/**
 * Lançada pela camada DAO quando não é possível LER ou GRAVAR os arquivos de
 * dados (disco cheio, arquivo corrompido, falta de permissão...).
 * Encapsula as exceções de baixo nível de java.io (IOException etc.).
 */
public class PersistenciaException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
