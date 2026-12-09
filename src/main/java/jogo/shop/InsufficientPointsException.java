package jogo.shop;

/**
 * Excecao lancada quando o jogador tenta comprar um item na loja mas
 * o seu saldo atual de points e insuficiente.
 */
public class InsufficientPointsException extends ShopException {

    /**
     * Constroi a excecao com os detalhes de saldo em falta.
     *
     * @param message descricao do saldo insuficiente
     */
    public InsufficientPointsException(String message) {
        super(message);
    }
}
