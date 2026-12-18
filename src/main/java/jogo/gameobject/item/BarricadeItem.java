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

    /** Pode ser colocado no mundo como bloco (tecla E). */
    @Override
    public TipoBloco getTipoBloco() {
        return TipoBloco.BARRICADA;
    }

    @Override
    public String toString() {
        return getName() + " (Quantidade: " + quantity + ")";
    }
}
