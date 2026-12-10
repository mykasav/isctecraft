package jogo.shop;

/**
 * Excecao base para erros ocorridos em operacoes da loja ({@link Shop}).
 */
public class ShopException extends Exception {

    /**
     * Constroi uma excecao de loja com a mensagem de detalhe indicada.
     *
     * @param message descricao do erro ocorrido
     */
    public ShopException(String message) {
        super(message);
    }
}
