package jogo.shop;

/**
 * Excecao lancada quando se tenta comprar uma oferta ou item que nao existe
 * no catalogo da loja ({@link Shop}).
 */
public class ShopItemNotFoundException extends ShopException {

    /**
     * Constroi a excecao com a descricao do artigo nao encontrado.
     *
     * @param message descricao do artigo inexistente na loja
     */
    public ShopItemNotFoundException(String message) {
        super(message);
    }
}
