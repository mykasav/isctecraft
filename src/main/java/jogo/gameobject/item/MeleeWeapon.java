package jogo.gameobject.item;

/**
 * Classe abstrata base para armas de combate corpo a corpo.
 * <p>
 * De acordo com o conceito do jogo, todo o combate contra as waves noturnas
 * e feito exclusivamente corpo a corpo. Esta classe encapsula o dano base e a
 * durabilidade partilhados por todas as armas brancas.
 * </p>
 */
public abstract class MeleeWeapon extends Item {

    /** Dano causado por cada golpe desta arma. */
    private final int damage;

    /** Durabilidade restante da arma (numero de usos). */
    private int durability;

    /**
     * Constroi uma arma corpo a corpo com nome, dano e durabilidade inicial.
     *
     * @param name       nome da arma
     * @param damage     dano por ataque (minimo 1)
     * @param durability durabilidade inicial (minimo 1)
     */
    protected MeleeWeapon(String name, int damage, int durability) {
        super(name);
        this.damage = Math.max(1, damage);
        this.durability = Math.max(1, durability);
    }

    /**
     * Devolve o dano de ataque desta arma.
     *
     * @return valor de dano corpo a corpo
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Devolve a durabilidade restante da arma.
     *
     * @return usos restantes
     */
    public int getDurability() {
        return durability;
    }

    /**
     * Reduz a durabilidade em uma unidade quando a arma e usada em combate.
     *
     * @return true se a arma ainda tiver durabilidade, false se partiu
     */
    public boolean consumeDurability() {
        if (durability > 0) {
            durability--;
        }
        return durability > 0;
    }

    /**
     * Indica se a arma ja partiu (durabilidade a zero).
     *
     * @return true se estiver partida
     */
    public boolean isBroken() {
        return durability <= 0;
    }

    /**
     * Acao executada quando o jogador interage com esta arma no mundo (tecla E).
     */
    @Override
    public void onInteract() {
        System.out.println("[Interacao] Equipaste/inspecionaste " + getName()
                + " (Dano: " + damage + ", Durabilidade: " + durability + ").");
    }

    /**
     * Devolve uma representacao textual da arma com dano e durabilidade restante.
     *
     * @return texto descritivo da arma
     */
    @Override
    public String toString() {
        return getName() + " (Dano: " + damage + ", Durabilidade: " + durability + ")";
    }
}
