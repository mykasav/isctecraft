package jogo.gameobject.character;

import jogo.gameobject.GameObject;

/**
 * Base de todas as personagens (jogador, aliados, inimigos): tudo o que tem vida.
 * <p>
 * A vida fica sempre entre 0 e {@link #getMaxHealth()}; com 0 a personagem está morta.
 */
public abstract class Character extends GameObject {

    /** Vida máxima por omissão. */
    public static final int DEFAULT_MAX_HEALTH = 100;

    private final int maxHealth;
    private int health;

    protected Character(String name) {
        this(name, DEFAULT_MAX_HEALTH);
    }

    /**
     * @param name      nome da personagem
     * @param maxHealth vida máxima (e inicial), > 0
     * @throws IllegalArgumentException se a vida máxima não for positiva
     */
    protected Character(String name, int maxHealth) {
        super(name);
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("A vida máxima tem de ser positiva: " + maxHealth);
        }
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    /** @return a vida atual, entre 0 e {@link #getMaxHealth()} */
    public int getHealth() { return health; }

    /** Muda a vida, limitada a 0..{@link #getMaxHealth()}. */
    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(maxHealth, health));
    }

    /** @return a vida máxima (e inicial) */
    public int getMaxHealth() { return maxHealth; }

    /**
     * Tira vida à personagem (nunca abaixo de 0). Num morto não faz nada.
     *
     * @param dano vida a tirar (> 0)
     * @throws IllegalArgumentException se o dano não for positivo
     */
    public void receberDano(int dano) {
        if (dano <= 0) {
            throw new IllegalArgumentException("O dano tem de ser positivo: " + dano);
        }
        if (estaVivo()) {
            setHealth(health - dano);
        }
    }

    /** @return true enquanto a vida for maior que 0 */
    public boolean estaVivo() {
        return health > 0;
    }
}
