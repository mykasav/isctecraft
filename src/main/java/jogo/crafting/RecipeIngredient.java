package jogo.crafting;

/**
 * Representa um ingrediente necessario numa receita de crafting
 * (nome do material e quantidade exigida).
 */
public class RecipeIngredient {

    /** Nome identificador do item necessario (ex.: "Madeira", "Pedra"). */
    private final String itemName;

    /** Quantidade minima necessaria do item (> 0). */
    private final int quantity;

    /**
     * Constroi um ingrediente de receita.
     *
     * @param itemName nome do item necessario (nao pode ser nulo ou vazio)
     * @param quantity quantidade exigida (> 0)
     * @throws IllegalArgumentException se o nome for invalido ou a quantidade nao for positiva
     */
    public RecipeIngredient(String itemName, int quantity) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("O nome do ingrediente nao pode ser vazio.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade do ingrediente deve ser positiva: " + quantity);
        }
        this.itemName = itemName;
        this.quantity = quantity;
    }

    /**
     * Devolve o nome do item necessario.
     *
     * @return nome do ingrediente
     */
    public String getItemName() {
        return itemName;
    }

    /**
     * Devolve a quantidade necessaria do ingrediente.
     *
     * @return quantidade exigida
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Devolve uma representacao textual do ingrediente no formato {@code Nx Nome}.
     *
     * @return texto com a quantidade e o nome do ingrediente
     */
    @Override
    public String toString() {
        return quantity + "x " + itemName;
    }
}
