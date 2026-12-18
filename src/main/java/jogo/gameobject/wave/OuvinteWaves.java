package jogo.gameobject.wave;

import jogo.gameobject.character.Boss;

/**
 * Contrato para quem quer ser avisado do início e do fim das waves (ex.: o HUD).
 * <p>
 * Regista-se com {@link GestorWaves#adicionarOuvinte(OuvinteWaves)}.
 */
public interface OuvinteWaves {

    /**
     * Chamado quando uma wave começa (no início da noite).
     *
     * @param wave a wave que começou
     */
    void aoComecarWave(Wave wave);

    /**
     * Chamado quando uma wave acaba: ou porque o jogador matou todos os inimigos
     * ({@code limpa}), ou porque amanheceu e os que sobraram fugiram.
     *
     * @param wave  a wave que acabou
     * @param limpa true se todos os inimigos foram mortos
     * @param bonus points de bónus dados ao jogador (0 se não foi limpa)
     */
    void aoTerminarWave(Wave wave, boolean limpa, int bonus);

    /**
     * Chamado quando o boss de uma wave aparece. Por omissão não faz nada:
     * só quem quer saber dos bosses (ex.: o HUD) o redefine.
     *
     * @param boss o boss que apareceu
     */
    default void aoAparecerBoss(Boss boss) { }

    /**
     * Chamado quando o jogador derrota o boss de uma wave (antes de a wave acabar).
     * Por omissão não faz nada.
     *
     * @param boss o boss derrotado
     */
    default void aoDerrotarBoss(Boss boss) { }
}
