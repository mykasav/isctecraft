package jogo.gameobject.character;

import jogo.framework.math.Vec3;
import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;

/**
 * Segundo inimigo: rápida, frágil e cobarde. Em vez de ficar a bater como o
 * {@link Zombie}, morde e foge ("bate e foge"):
 * <pre>
 *   PARADO --> PERSEGUIR --(alvo ao alcance)--> ATACAR --(mordeu)--> RECUAR
 *                 ^                                                   |
 *                 +------------------(passou o tempo de recuar)-------+
 * </pre>
 * Enquanto persegue de longe anda aos ziguezagues, o que a torna mais difícil de
 * apanhar na mira. Aparece a partir da wave {@link jogo.gameobject.wave.PlanoWaves#PRIMEIRA_WAVE_ARANHAS}.
 */
public class Aranha extends Inimigo {

    public static final int VIDA_BASE = 18;
    public static final int DANO_BASE = 6;
    public static final float VELOCIDADE_BASE = 4.5f;
    public static final int PONTOS = 15;

    private static final float ALCANCE_ATAQUE = 1.4f;
    private static final float INTERVALO_ATAQUE = 0.6f;
    private static final float TEMPO_ACORDAR = 0.5f;
    private static final float DISTANCIA_PERDER = 40f;
    /** Segundos a fugir depois de cada mordida. */
    private static final float TEMPO_RECUAR = 1.2f;
    /** Foge um pouco mais depressa do que persegue. */
    private static final float FATOR_RECUAR = 1.2f;
    /** Só anda aos ziguezagues enquanto o alvo está mais longe do que isto. */
    private static final float DISTANCIA_ZIGUEZAGUE = 4f;
    /** Quão à frente aponta no ziguezague, em blocos. */
    private static final float PASSO_ZIGUEZAGUE = 3f;
    /** Quanto se desvia para o lado no ziguezague, em blocos. */
    private static final float AMPLITUDE_ZIGUEZAGUE = 2f;
    /** Rapidez do ziguezague (radianos por segundo). */
    private static final float RAPIDEZ_ZIGUEZAGUE = 4f;

    private static final Aparencia APARENCIA = new Aparencia(0x2a1d1a, 0xff2a2a, 1.1f, 0.6f, 1.2f);

    /**
     * @param dificuldade dificuldade da wave (aumenta vida, dano e velocidade)
     * @param alvo        quem vai perseguir
     * @param terreno     chão onde anda
     */
    public Aranha(Dificuldade dificuldade, Character alvo, Terreno terreno) {
        super("Aranha",
                dificuldade.escalarVida(VIDA_BASE),
                dificuldade.escalarDano(DANO_BASE),
                dificuldade.escalarVelocidade(VELOCIDADE_BASE),
                PONTOS, alvo, terreno);
    }

    @Override
    protected void atualizarIA(float tpf) {
        Vec3 posAlvo = getAlvo().getPosition();
        switch (getEstado()) {
            case PARADO -> {
                if (getTempoNoEstado() >= TEMPO_ACORDAR && alvoAoAlcance(DISTANCIA_PERDER)) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case PERSEGUIR -> {
                if (!alvoAoAlcance(DISTANCIA_PERDER)) {
                    mudarEstado(EstadoInimigo.PARADO);
                } else if (alvoAoAlcance()) {
                    mudarEstado(EstadoInimigo.ATACAR);
                } else {
                    andarAte(destinoEmZiguezague(posAlvo), tpf);
                }
            }
            case ATACAR -> {
                virarPara(posAlvo);
                if (atacarAlvo()) {
                    mudarEstado(EstadoInimigo.RECUAR);
                } else if (!alvoAoAlcance()) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case RECUAR -> {
                afastarDe(posAlvo, tpf, FATOR_RECUAR);
                if (getTempoNoEstado() >= TEMPO_RECUAR) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            default -> mudarEstado(EstadoInimigo.PERSEGUIR); // estados que a aranha não usa
        }
    }

    /**
     * Ao longe, um ponto um pouco à frente da aranha (no caminho para o alvo) que vai
     * de um lado para o outro; ao perto, o próprio alvo.
     */
    private Vec3 destinoEmZiguezague(Vec3 posAlvo) {
        float dx = posAlvo.x - position.x;
        float dz = posAlvo.z - position.z;
        float distancia = (float) Math.sqrt(dx * dx + dz * dz);
        if (distancia < DISTANCIA_ZIGUEZAGUE) {
            return posAlvo;
        }
        float fx = dx / distancia; // direção até ao alvo
        float fz = dz / distancia;
        // (-fz, fx) é a direção perpendicular a esse caminho
        float desvio = (float) Math.sin(getTempoNoEstado() * RAPIDEZ_ZIGUEZAGUE) * AMPLITUDE_ZIGUEZAGUE;
        return new Vec3(position.x + fx * PASSO_ZIGUEZAGUE - fz * desvio, posAlvo.y,
                position.z + fz * PASSO_ZIGUEZAGUE + fx * desvio);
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
