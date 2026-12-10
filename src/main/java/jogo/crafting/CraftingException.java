package jogo.crafting;

/**
 * Excecao base para erros ocorridos durante operacoes de crafting.
 * <p>
 * Serve como classe-mae para excecoes especificas como
 * {@link InvalidRecipeException} e {@link InsufficientResourcesException}.
 * </p>
 */
public class CraftingException extends Exception {

    /**
     * Constroi uma nova excecao de crafting com a mensagem de detalhe indicada.
     *
     * @param message descricao do erro ocorrido
     */
    public CraftingException(String message) {
        super(message);
    }
}
