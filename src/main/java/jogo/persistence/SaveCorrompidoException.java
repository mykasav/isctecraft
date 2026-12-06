package jogo.persistence;

/**
 * Excecao lancada quando um ficheiro de save apresenta formato invalido,
 * campos obrigatorios em falta ou valores corrompidos durante o carregamento.
 */
public class SaveCorrompidoException extends SaveException {

    /**
     * Constroi uma nova excecao indicando corrupcao ou formato invalido no ficheiro.
     *
     * @param message descricao detalhada do problema encontrado no ficheiro
     */
    public SaveCorrompidoException(String message) {
        super(message);
    }

    /**
     * Constroi uma nova excecao com mensagem e excecao de conversao associada.
     *
     * @param message descricao detalhada do problema encontrado no ficheiro
     * @param cause   excecao original (ex.: NumberFormatException)
     */
    public SaveCorrompidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
