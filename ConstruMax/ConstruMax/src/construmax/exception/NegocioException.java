package construmax.exception;

/**
 * Exceção base de TODOS os erros "esperados" da aplicação (regras de negócio,
 * validações, falhas de arquivo).
 *
 * Por que criar exceções próprias?
 *  - A camada de visão (Swing) captura apenas {@link NegocioException} e mostra
 *    a mensagem ao usuário, sem precisar conhecer detalhes de cada erro.
 *  - Separa erros "do usuário" (ex.: estoque insuficiente) de bugs reais
 *    (NullPointerException etc.).
 *
 * É uma exceção CHECKED (extends Exception): o compilador obriga quem chama
 * a tratar ou declarar o erro, o que evita esquecer de avisar o usuário.
 */
public class NegocioException extends Exception {

    // Necessário para a serialização de exceções (boa prática do Java).
    private static final long serialVersionUID = 1L;

    public NegocioException(String mensagem) {
        super(mensagem);
    }

    public NegocioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
