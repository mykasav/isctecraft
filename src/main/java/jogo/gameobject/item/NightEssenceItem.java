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

    @Override
    public int getQuantity() {
        return quantity;
    }

    @Override
    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    @Override
    public void add(int amount) {
        if (amount > 0) {
            this.quantity += amount;
        }
    }

    @Override
    public void onInteract() {
        System.out.println("[Interacao] Recolheste " + quantity + " unidade(s) de " + getName() + ".");
    }

    @Override
    public String toString() {
        return getName() + " (Quantidade: " + quantity + ")";
    }
}
