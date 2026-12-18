package jogo.gameobject.character;

import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;

/**
 * Boss das waves 5 e 15: enorme, lento e com uma pancada no chão que acerta em
 * tudo à volta. A pancada tem aviso: antes de bater fica parado a prepará-la
 * (o jogador tem tempo para se afastar) e depois fica cansado (a altura para lhe bater).
 * <pre>
 *   PARADO (ruge) --> PERSEGUIR --(alvo perto)--> PREPARAR --(pancada)--> DESCANSAR
 *                        ^                                                  |
 *                        +--------------------------------------------------+
 * </pre>
 * Enfurecido (menos de metade da vida) anda mais depressa e prepara e descansa menos.
 */
public class Brutamontes extends Boss {

    public static final int VIDA_BASE = 200;
    public static final int DANO_BASE = 20;
    public static final float VELOCIDADE_BASE = 2f;
    public static final int PONTOS = 150;

    private static final float TEMPO_RUGIDO = 1.5f;
    /** Começa a preparar a pancada quando o alvo está a esta distância. */
    private static final float DISTANCIA_PREPARAR = 3f;
    /** Até onde chega a pancada (um pouco mais do que a distância a que a começa a preparar). */
    private static final float ALCANCE_PANCADA = 4f;
    private static final float TEMPO_PREPARAR = 1.1f;
    private static final float TEMPO_PREPARAR_FURIA = 0.7f;
    private static final float TEMPO_DESCANSAR = 1.4f;
    private static final float TEMPO_DESCANSAR_FURIA = 0.8f;

    private static final Aparencia APARENCIA = new Aparencia(0x6b5a4e, 0xffb020, 1.6f, 3.2f, 1.2f);

    /**
     * @param dificuldade dificuldade da wave
     * @param alvo        quem vai perseguir
     * @param terreno     chão onde anda
     */
    public Brutamontes(Dificuldade dificuldade, Character alvo, Terreno terreno) {
        super("Brutamontes", VIDA_BASE, DANO_BASE, VELOCIDADE_BASE, PONTOS, dificuldade, alvo, terreno);
    }

    @Override
    protected void atualizarIA(float tpf) {
        switch (getEstado()) {
            case PARADO -> {
                if (getTempoNoEstado() >= TEMPO_RUGIDO) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case PERSEGUIR -> {
                if (alvoAoAlcance(DISTANCIA_PREPARAR)) {
                    mudarEstado(EstadoInimigo.PREPARAR);
                } else {
                    andarAte(getAlvo().getPosition(), tpf, getFatorFuria());
                }
            }
            case PREPARAR -> {
                virarPara(getAlvo().getPosition());
                if (getTempoNoEstado() >= (isEnfurecido() ? TEMPO_PREPARAR_FURIA : TEMPO_PREPARAR)) {
                    golpeEmArea(ALCANCE_PANCADA, getDano());
                    mudarEstado(EstadoInimigo.DESCANSAR);
                }
            }
            case DESCANSAR -> {
                if (getTempoNoEstado() >= (isEnfurecido() ? TEMPO_DESCANSAR_FURIA : TEMPO_DESCANSAR)) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            default -> mudarEstado(EstadoInimigo.PERSEGUIR);
        }
    }

    @Override
    public String getDica() {
        return "Afasta-te quando ele parar para bater no chao!";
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
