package jogo.gameobject.item;

/**
 * Areia recolhida nas praias dos lagos.
 * <p>
 * Colocada no mundo serve de defesa: um caminho de areia abranda os inimigos.
 */
public class SandItem extends Item implements Colocavel {

    /** Quantidade de blocos de areia nesta pilha. */
    private int quantity;

    /**
     * @param quantity quantidade inicial (valores negativos passam a 0)
     */
    public SandItem(int quantity) {
        super("Areia");
        this.quantity = Math.max(0, quantity);
    }

    /** Cria uma pilha com um bloco de areia. */
    public SandItem() {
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
    public TipoBloco getTipoBloco() {
        return TipoBloco.AREIA;
    }

    @Override
    public String toString() {
        return getName() + " (Quantidade: " + quantity + ")";
    }
}
