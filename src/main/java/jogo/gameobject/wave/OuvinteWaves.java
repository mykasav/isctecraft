package jogo.gameobject.wave;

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
}
