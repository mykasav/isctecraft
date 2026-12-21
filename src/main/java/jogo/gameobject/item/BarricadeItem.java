package jogo.gameobject.item;

/**
 * Barricada defensiva obtida por crafting para proteger o acampamento durante as waves.
 */
public class BarricadeItem extends Item implements Colocavel {

    /** Quantidade de barricadas nesta pilha. */
    private int quantity;

    /**
     * Constroi uma pilha de barricadas defensivas.
     *
     * @param quantity quantidade inicial (>= 0)
     */
    public BarricadeItem(int quantity) {
        super("Barricada de Madeira");
        this.quantity = Math.max(0, quantity);
    }

    /**
     * Constroi uma unidade de barricada defensiva.
     */
    public BarricadeItem() {
        this(1);
    }

    /**
     * Devolve a quantidade de barricadas disponiveis nesta pilha.
     *
     * @return numero de unidades (>= 0)
     */
    @Override
    public int getQuantity() {
        return quantity;
    }

    /**
     * Define a quantidade de barricadas, impedindo valores negativos.
     *
     * @param quantity nova quantidade de barricadas
     */
    @Override
    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    /**
     * Soma unidades de barricada a esta pilha.
     *
     * @param amount quantidade positiva a adicionar
     */
    @Override
    public void add(int amount) {
        if (amount > 0) {
            this.quantity += amount;
        }
    }

    /**
     * Acao executada quando o jogador interage com a barricada no mundo (tecla E).
     */
    @Override
    public void onInteract() {
        System.out.println("[Interacao] Apanhaste " + quantity + " unidade(s) de " + getName() + ".");
    }

    /**
     * Indica o tipo de bloco correspondente quando esta barricada e colocada no mundo (tecla E).
     *
     * @return {@link TipoBloco#BARRICADA}
     */
    @Override
    public TipoBloco getTipoBloco() {
        return TipoBloco.BARRICADA;
    }

    /**
     * Devolve uma representacao textual da pilha de barricadas.
     *
     * @return texto com o nome e a quantidade do item
     */
    @Override
    public String toString() {
        return getName() + " (Quantidade: " + quantity + ")";
    }
}
