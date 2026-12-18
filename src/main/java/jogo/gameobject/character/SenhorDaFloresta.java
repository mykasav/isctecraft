package jogo.gameobject.character;

import jogo.framework.math.Vec3;
import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;

/**
 * Boss final (wave 25): o Senhor da Floresta. Junta o que os outros bosses fazem,
 * numa fase de cada vez:
 * <ol>
 *   <li>(vida acima de 2/3) persegue e dá pancadas no chão, como o {@link Brutamontes};</li>
 *   <li>(acima de 1/3) passa também a invocar {@link Zombie zombies};</li>
 *   <li>(enfurecido) prepara pancadas mais depressa e faz investidas: carrega,
 *       corre em linha reta para onde o jogador estava e, se bater numa parede,
 *       fica atordoado durante mais tempo.</li>
 * </ol>
 * <pre>
 *   PARADO --> PERSEGUIR --(alvo perto)--> PREPARAR --(pancada)--> DESCANSAR --> PERSEGUIR
 *                 |   \--(fase 2+)--> INVOCAR --> PERSEGUIR
 *                 \--(fase 3, alvo longe)--> PREPARAR --> INVESTIDA --(acertou/parede)--> DESCANSAR
 * </pre>
 * Derrotá-lo é ganhar o jogo.
 */
public class SenhorDaFloresta extends Boss {

    public static final int VIDA_BASE = 320;
    public static final int DANO_BASE = 18;
    public static final float VELOCIDADE_BASE = 2.4f;
    public static final int PONTOS = 1000;

    private static final float TEMPO_RUGIDO = 2.5f;

    // pancada
    private static final float DISTANCIA_PREPARAR = 3.5f;
    private static final float ALCANCE_PANCADA = 4.5f;
    private static final float TEMPO_PREPARAR = 1f;
    private static final float TEMPO_PREPARAR_FURIA = 0.7f;
    private static final float TEMPO_DESCANSAR = 1.2f;

    // invocação (fase 2 em diante)
    private static final float TEMPO_INVOCAR = 1.5f;
    private static final float INTERVALO_INVOCACOES = 15f;
    private static final int ZOMBIES_POR_INVOCACAO = 3;
    private static final int MAXIMO_LACAIOS = 6;

    // investida (fase 3)
    private static final float INTERVALO_INVESTIDAS = 6f;
    private static final float DISTANCIA_MINIMA_INVESTIDA = 6f;
    private static final float DISTANCIA_MAXIMA_INVESTIDA = 20f;
    private static final float TEMPO_PREPARAR_INVESTIDA = 0.8f;
    private static final float DURACAO_INVESTIDA = 1.5f;
    private static final float FATOR_INVESTIDA = 3f;
    /** Até onde aponta a corrida: mais longe do que consegue chegar, para não parar antes do tempo. */
    private static final float COMPRIMENTO_INVESTIDA = 30f;
    private static final float ALCANCE_INVESTIDA = 1.8f;
    private static final float TEMPO_ATORDOADO = 2.5f;

    private static final Aparencia APARENCIA = new Aparencia(0x2f4a24, 0x7dff6a, 2f, 4f, 1.4f);

    // começam "prontos": a 1.ª invocação e a 1.ª investida vêm logo que a fase o permite
    private float tempoDesdeInvocacao = INTERVALO_INVOCACOES;
    private float tempoDesdeInvestida = INTERVALO_INVESTIDAS;
    private boolean aPrepararInvestida = false; // o PREPARAR é para uma investida (e não uma pancada)
    private Vec3 destinoInvestida;
    private float duracaoDescanso = TEMPO_DESCANSAR;

    /**
     * @param dificuldade dificuldade da wave (também a dos zombies que invocar)
     * @param alvo        quem vai perseguir
     * @param terreno     chão onde anda
     */
    public SenhorDaFloresta(Dificuldade dificuldade, Character alvo, Terreno terreno) {
        super("Senhor da Floresta", VIDA_BASE, DANO_BASE, VELOCIDADE_BASE, PONTOS, dificuldade, alvo, terreno);
    }

    @Override
    protected void atualizarIA(float tpf) {
        tempoDesdeInvocacao += tpf;
        tempoDesdeInvestida += tpf;
        Vec3 posAlvo = getAlvo().getPosition();
        switch (getEstado()) {
            case PARADO -> {
                if (getTempoNoEstado() >= TEMPO_RUGIDO) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case PERSEGUIR -> perseguir(posAlvo, tpf);
            case PREPARAR -> {
                virarPara(posAlvo);
                if (aPrepararInvestida && getTempoNoEstado() >= TEMPO_PREPARAR_INVESTIDA) {
                    comecarInvestida(posAlvo);
                } else if (!aPrepararInvestida
                        && getTempoNoEstado() >= (isEnfurecido() ? TEMPO_PREPARAR_FURIA : TEMPO_PREPARAR)) {
                    golpeEmArea(ALCANCE_PANCADA, getDano());
                    descansar(TEMPO_DESCANSAR);
                }
            }
            case INVESTIDA -> {
                if (alvoAoAlcance(ALCANCE_INVESTIDA)) {
                    getAlvo().receberDano(getDano() * 3 / 2);
                    descansar(TEMPO_DESCANSAR);
                } else if (!andarAte(destinoInvestida, tpf, FATOR_INVESTIDA)) {
                    descansar(TEMPO_ATORDOADO); // bateu numa parede
                } else if (getTempoNoEstado() >= DURACAO_INVESTIDA) {
                    descansar(TEMPO_DESCANSAR);
                }
            }
            case INVOCAR -> {
                virarPara(posAlvo);
                if (getTempoNoEstado() >= TEMPO_INVOCAR) {
                    invocar(Zombie::new, ZOMBIES_POR_INVOCACAO);
                    tempoDesdeInvocacao = 0f;
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case DESCANSAR -> {
                if (getTempoNoEstado() >= duracaoDescanso) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            default -> mudarEstado(EstadoInimigo.PERSEGUIR);
        }
    }

    /** Decide o próximo golpe (o mais forte que a fase permite) ou continua a andar. */
    private void perseguir(Vec3 posAlvo, float tpf) {
        float distancia = distanciaAoAlvo();
        if (getFase() >= 2 && tempoDesdeInvocacao >= INTERVALO_INVOCACOES
                && contarLacaiosVivos() < MAXIMO_LACAIOS) {
            mudarEstado(EstadoInimigo.INVOCAR);
        } else if (getFase() >= 3 && tempoDesdeInvestida >= INTERVALO_INVESTIDAS
                && distancia >= DISTANCIA_MINIMA_INVESTIDA && distancia <= DISTANCIA_MAXIMA_INVESTIDA) {
            aPrepararInvestida = true;
            mudarEstado(EstadoInimigo.PREPARAR);
        } else if (distancia <= DISTANCIA_PREPARAR) {
            aPrepararInvestida = false;
            mudarEstado(EstadoInimigo.PREPARAR);
        } else {
            andarAte(posAlvo, tpf, getFatorFuria());
        }
    }

    /** Fixa o ponto para onde corre (na direção do alvo, mas para lá dele): o alvo pode desviar-se. */
    private void comecarInvestida(Vec3 posAlvo) {
        float dx = posAlvo.x - position.x;
        float dz = posAlvo.z - position.z;
        float distancia = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
        destinoInvestida = new Vec3(position.x + dx / distancia * COMPRIMENTO_INVESTIDA, position.y,
                position.z + dz / distancia * COMPRIMENTO_INVESTIDA);
        tempoDesdeInvestida = 0f;
        mudarEstado(EstadoInimigo.INVESTIDA);
    }

    private void descansar(float segundos) {
        duracaoDescanso = segundos;
        mudarEstado(EstadoInimigo.DESCANSAR);
    }

    /** Três fases, uma por cada terço da vida. */
    @Override
    public int getFase() {
        if (getHealth() * 3 > getMaxHealth() * 2) {
            return 1;
        }
        return getHealth() * 3 > getMaxHealth() ? 2 : 3;
    }

    @Override
    public int getNumeroFases() {
        return 3;
    }

    @Override
    public String getDica() {
        return "Derrota-o para salvar a floresta!";
    }

    @Override
    protected float getAlcanceAtaque() {
        return ALCANCE_PANCADA;
    }

    @Override
    protected float getIntervaloAtaque() {
        return TEMPO_PREPARAR + TEMPO_DESCANSAR;
    }

    @Override
    public Aparencia getAparencia() {
        return APARENCIA;
    }
}
