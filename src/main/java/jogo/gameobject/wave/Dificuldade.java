package jogo.gameobject.wave;

/**
 * Quanto mais fortes são os inimigos numa wave, em relação aos valores base.
 * <p>
 * Na wave 1 os multiplicadores são 1 (valores base); em cada wave seguinte a vida
 * sobe 15 %, o dano 10 % e a velocidade 3 % (esta com um limite, para os inimigos
 * nunca ficarem mais rápidos do que o jogador consegue fugir).
 * Objeto imutável: cria-se com {@link #daWave(int)}.
 */
public final class Dificuldade {

    private static final float AUMENTO_VIDA = 0.15f;
    private static final float AUMENTO_DANO = 0.10f;
    private static final float AUMENTO_VELOCIDADE = 0.03f;
    private static final float VELOCIDADE_MAXIMA = 1.6f;

    private final float multVida;
    private final float multDano;
    private final float multVelocidade;

    private Dificuldade(float multVida, float multDano, float multVelocidade) {
        this.multVida = multVida;
        this.multDano = multDano;
        this.multVelocidade = multVelocidade;
    }

    /**
     * @param numeroWave número da wave (a primeira é a 1)
     * @return a dificuldade dessa wave
     * @throws IllegalArgumentException se o número for menor que 1
     */
    public static Dificuldade daWave(int numeroWave) {
        if (numeroWave < 1) {
            throw new IllegalArgumentException("As waves começam na 1: " + numeroWave);
        }
        int n = numeroWave - 1;
        return new Dificuldade(
                1f + AUMENTO_VIDA * n,
                1f + AUMENTO_DANO * n,
                Math.min(VELOCIDADE_MAXIMA, 1f + AUMENTO_VELOCIDADE * n));
    }

    /** @return a vida base ajustada a esta dificuldade (arredondada) */
    public int escalarVida(int vidaBase) {
        return Math.round(vidaBase * multVida);
    }

    /** @return o dano base ajustado a esta dificuldade (arredondado) */
    public int escalarDano(int danoBase) {
        return Math.round(danoBase * multDano);
    }

    /** @return a velocidade base ajustada a esta dificuldade */
    public float escalarVelocidade(float velocidadeBase) {
        return velocidadeBase * multVelocidade;
    }
}
