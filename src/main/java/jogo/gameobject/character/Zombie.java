package jogo.gameobject.character;

import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;

/**
 * Primeiro inimigo: lento e simples. Persegue o jogador e, quando chega perto,
 * ataca-o a intervalos regulares.
 * <p>
 * Os atributos base sobem com a {@link Dificuldade} da wave em que aparece.
 */
public class Zombie extends Inimigo {

    public static final int VIDA_BASE = 30;
    public static final int DANO_BASE = 8;
    public static final float VELOCIDADE_BASE = 2.5f;
    public static final int PONTOS = 10;

    private static final float ALCANCE_ATAQUE = 1.6f;
    private static final float INTERVALO_ATAQUE = 1.2f;

    /**
     * @param dificuldade dificuldade da wave (aumenta vida, dano e velocidade)
     * @param alvo        quem vai perseguir
     * @param terreno     chão onde anda
     */
    public Zombie(Dificuldade dificuldade, Character alvo, Terreno terreno) {
        super("Zombie",
                dificuldade.escalarVida(VIDA_BASE),
                dificuldade.escalarDano(DANO_BASE),
                dificuldade.escalarVelocidade(VELOCIDADE_BASE),
                PONTOS, alvo, terreno);
    }

    /** Se o alvo está ao alcance ataca-o, senão anda até ele. Com o alvo morto fica parado. */
    @Override
    protected void atualizarIA(float tpf) {
        if (!getAlvo().estaVivo()) {
            return;
        }
        if (alvoAoAlcance()) {
            atacarAlvo();
        } else {
            andarAte(getAlvo().getPosition(), tpf);
        }
    }

    @Override
    protected float getAlcanceAtaque() {
        return ALCANCE_ATAQUE;
    }

    @Override
    protected float getIntervaloAtaque() {
        return INTERVALO_ATAQUE;
    }
}
