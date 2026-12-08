package jogo.gameobject.item;

/**
 * Machado de pedra obtido por crafting, mais resistente e com maior dano que a espada de madeira.
 */
public class StoneAxe extends MeleeWeapon {

    /** Dano padrao do machado de pedra. */
    public static final int DEFAULT_DAMAGE = 20;

    /** Durabilidade padrao do machado de pedra. */
    public static final int DEFAULT_DURABILITY = 45;

    /**
     * Constroi um machado de pedra com os valores padrao.
     */
    public StoneAxe() {
        super("Machado de Pedra", DEFAULT_DAMAGE, DEFAULT_DURABILITY);
    }
}
