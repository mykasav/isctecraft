package jogo.gameobject.character;

import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;

/**
 * Primeiro inimigo: lento e teimoso. Máquina de estados:
 * <pre>
 *   PARADO --(acordou e vê o alvo)--> PERSEGUIR --(alvo ao alcance)--> ATACAR
 *     ^                                 |   ^                            |
 *     +-------(alvo fugiu para longe)---+   +----(alvo saiu do alcance)--+
 * </pre>
 * Quando aparece fica um pouco {@link EstadoInimigo#PARADO PARADO} (a "acordar").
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
    /** Segundos parado depois de aparecer. */
    private static final float TEMPO_ACORDAR = 1f;
    /** A que distância vê o alvo (maior do que a distância a que as waves os criam). */
    private static final float DISTANCIA_VISTA = 24f;
    /** A partir desta distância perde o alvo de vista e para. */
    private static final float DISTANCIA_PERDER = 36f;
    /** Só deixa de atacar quando o alvo se afasta um pouco mais do que o alcance (não fica a hesitar). */
    private static final float MARGEM_ALCANCE = 1.25f;

    private static final Aparencia APARENCIA = new Aparencia(0x4a7a32, 0xd8ff5a, 0.8f, 1.8f, 0.8f);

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

    @Override
    protected void atualizarIA(float tpf) {
        switch (getEstado()) {
            case PARADO -> {
                if (getTempoNoEstado() >= TEMPO_ACORDAR && alvoAoAlcance(DISTANCIA_VISTA)) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case PERSEGUIR -> {
                if (!alvoAoAlcance(DISTANCIA_PERDER)) {
                    mudarEstado(EstadoInimigo.PARADO);
                } else if (alvoAoAlcance()) {
                    mudarEstado(EstadoInimigo.ATACAR);
                } else {
                    andarAte(getAlvo().getPosition(), tpf);
                }
            }
            case ATACAR -> {
                if (!alvoAoAlcance(ALCANCE_ATAQUE * MARGEM_ALCANCE)) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                } else {
                    virarPara(getAlvo().getPosition());
                    atacarAlvo();
                }
            }
            default -> mudarEstado(EstadoInimigo.PERSEGUIR); // estados que o zombie não usa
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

    @Override
    public Aparencia getAparencia() {
        return APARENCIA;
    }
}
