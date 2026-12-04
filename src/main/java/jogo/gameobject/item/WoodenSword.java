package jogo.gameobject.item;

/**
 * Espada de madeira basica obtida por crafting para os primeiros combates noturnos.
 */
public class WoodenSword extends MeleeWeapon {

    /** Dano padrao da espada de madeira. */
    public static final int DEFAULT_DAMAGE = 12;

    /** Durabilidade padrao da espada de madeira. */
    public static final int DEFAULT_DURABILITY = 30;

    /**
     * Constroi uma espada de madeira com os valores padrao.
     */
    public WoodenSword() {
        super("Espada de Madeira", DEFAULT_DAMAGE, DEFAULT_DURABILITY);
    }
}
