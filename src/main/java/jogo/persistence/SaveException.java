package jogo.persistence;

/**
 * Excecao base para erros relacionados com a persistencia de dados (Save/Load)
 * e gestao de pontuacoes do jogo.
 */
public class SaveException extends Exception {

    /**
     * Constroi uma nova excecao de persistencia com uma mensagem descritiva.
     *
     * @param message descricao do erro ocorrido
     */
    public SaveException(String message) {
        super(message);
    }

    /**
     * Constroi uma nova excecao de persistencia com mensagem e causa original.
     *
     * @param message descricao do erro ocorrido
     * @param cause   excecao original que provocou a falha
     */
    public SaveException(String message, Throwable cause) {
        super(message, cause);
    }
}