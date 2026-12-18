package jogo.gameobject.item;

/**
 * Arma corpo a corpo avancada fabricada por crafting com drops raros de inimigos
 * (presa de monstro) e materiais da floresta.
 */
public class HunterSpear extends MeleeWeapon {

    /** Dano padrao da lanca de cacador. */
    public static final int DEFAULT_DAMAGE = 28;

    /** Durabilidade padrao da lanca de cacador. */
    public static final int DEFAULT_DURABILITY = 60;

    /**
     * Constroi uma lanca de cacador com os valores padrao.
     */
    public HunterSpear() {
        super("Lanca de Cacador", DEFAULT_DAMAGE, DEFAULT_DURABILITY);
    }
}
