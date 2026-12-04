package jogo.gameobject.item;

/**
 * Arma corpo a corpo superior, nao craftavel, adquirida exclusivamente
 * na loja do vendedor aliado em troca de points.
 */
public class ReinforcedSword extends MeleeWeapon {

    /** Dano padrao da espada reforcada. */
    public static final int DEFAULT_DAMAGE = 35;

    /** Durabilidade padrao da espada reforcada. */
    public static final int DEFAULT_DURABILITY = 80;

    /**
     * Constroi uma espada reforcada com os valores padrao.
     */
    public ReinforcedSword() {
        super("Espada Reforcada", DEFAULT_DAMAGE, DEFAULT_DURABILITY);
    }
}
