package jogo.crafting;

/**
 * Excecao lancada quando o jogador nao possui materiais suficientes
 * no inventario para fabricar uma receita.
 */
public class InsufficientResourcesException extends CraftingException {

    /**
     * Constroi a excecao com os detalhes dos recursos em falta.
     *
     * @param message descricao dos materiais em falta
     */
    public InsufficientResourcesException(String message) {
        super(message);
    }
}
