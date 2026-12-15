package jogo.gameobject.item;

/**
 * Drop incomum/raro deixado por inimigos derrotados durante as waves noturnas.
 * <p>
 * A presa de monstro serve como ingrediente especial para fabricar armas
 * de caca mais fortes atraves do sistema de crafting.
 * </p>
 */
public class MonsterFangItem extends Item implements Stackable {

    /** Quantidade de presas de monstro nesta pilha. */
    private int quantity;

    /**
     * Constroi uma pilha de presas de monstro com a quantidade indicada.
     *
     * @param quantity quantidade inicial (>= 0)
     */
    public MonsterFangItem(int quantity) {
        super("Presa de Monstro");
        this.quantity = Math.max(0, quantity);
    }

    /**
     * Constroi uma unidade de presa de monstro por omissao.
     */
    public MonsterFangItem() {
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
        System.out.println("[Interacao] Apanhaste " + quantity + " unidade(s) de " + getName() + ".");
    }

    @Override
    public String toString() {
        return getName() + " (Quantidade: " + quantity + ")";
    }
}
