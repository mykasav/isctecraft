package jogo.gameobject.combate;

/**
 * Contrato para o que o jogador consegue atingir com um ataque corpo a corpo
 * (ex.: inimigos).
 * <p>
 * O sistema de combate só conhece esta interface, por isso um tipo novo de alvo
 * (outro inimigo, um boss) não obriga a mudar o combate. Os aliados não a
 * implementam, por isso o jogador não lhes consegue bater.
 */
public interface Danificavel {

    /**
     * Tira vida ao alvo.
     *
     * @param dano vida a tirar (> 0)
     */
    void receberDano(int dano);

    /** @return true se o alvo ainda pode ser atingido */
    boolean estaVivo();
}
