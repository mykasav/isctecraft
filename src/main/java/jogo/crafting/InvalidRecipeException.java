package jogo.crafting;

/**
 * Excecao lancada quando se tenta fabricar uma receita nula, vazia
 * ou nao registada no sistema de crafting.
 */
public class InvalidRecipeException extends CraftingException {

    /**
     * Constroi a excecao com a mensagem explicativa da receita invalida.
     *
     * @param message descricao da receita invalida
     */
    public InvalidRecipeException(String message) {
        super(message);
    }
}
