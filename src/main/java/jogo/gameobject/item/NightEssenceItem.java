package jogo.gameobject.item;

/**
 * Drop raro deixado por inimigos noturnos, utilizado como ingrediente alquimico
 * para fabricar pocoes de vida e equipamento avancado.
 */
public class NightEssenceItem extends Item implements Stackable {

    /** Quantidade de essencias noturnas nesta pilha. */
    private int quantity;

    /**
     * Constroi uma pilha de essencias noturnas com a quantidade indicada.
     *
     * @param quantity quantidade inicial (>= 0)
     */
    public NightEssenceItem(int quantity) {
        super("Essencia Noturna");
        this.quantity = Math.max(0, quantity);
    }

    /**
     * Constroi uma unidade de essencia noturna por omissao.
     */
    public NightEssenceItem() {
        this(1);
    }

    /**
     * Devolve a quantidade de essencias noturnas nesta pilha.
     *
     * @return numero de unidades (>= 0)
     */
    @Override
    public int getQuantity() {
        return quantity;
    }

    /**
     * Define a quantidade de essencias noturnas, impedindo valores negativos.
     *
     * @param quantity nova quantidade de essencias
     */
    @Override
    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    /**
     * Soma unidades de essencia noturna a esta pilha.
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
     * Acao executada quando o jogador interage com a essencia noturna no mundo (tecla E).
     */
    @Override
    public void onInteract() {
        System.out.println("[Interacao] Recolheste " + quantity + " unidade(s) de " + getName() + ".");
    }

    /**
     * Devolve uma representacao textual da pilha de essencias noturnas.
     *
     * @return texto com o nome e a quantidade do item
     */
    @Override
    public String toString() {
        return getName() + " (Quantidade: " + quantity + ")";
    }
}
