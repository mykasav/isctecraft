package jogo.gameobject.character;

import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;

/**
 * Boss das waves 10 e 20: uma aranha gigante que de tempos a tempos para e chama
 * {@link Aranha aranhas} para a ajudar. Entre invocações luta como uma aranha:
 * morde e recua.
 * <pre>
 *   PARADO --> INVOCAR --> PERSEGUIR --> ATACAR --(mordeu)--> RECUAR --> PERSEGUIR
 *                 ^            |            |
 *                 +------------+------------+  (passou o intervalo entre invocações)
 * </pre>
 * Enfurecida (menos de metade da vida) invoca mais vezes e mais aranhas de cada vez.
 */
public class RainhaAranha extends Boss {

    public static final int VIDA_BASE = 170;
    public static final int DANO_BASE = 14;
    public static final float VELOCIDADE_BASE = 3.2f;
    public static final int PONTOS = 250;

    private static final float ALCANCE_ATAQUE = 2.2f;
    private static final float INTERVALO_ATAQUE = 1f;
    private static final float TEMPO_RUGIDO = 1.5f;
    private static final float TEMPO_RECUAR = 1f;
    /** Segundos parada a chamar as aranhas. */
    private static final float TEMPO_INVOCAR = 1.2f;
    private static final float INTERVALO_INVOCACOES = 14f;
    private static final float INTERVALO_INVOCACOES_FURIA = 8f;
    private static final int ARANHAS_POR_INVOCACAO = 2;
    private static final int ARANHAS_POR_INVOCACAO_FURIA = 3;
    /** Com tantas aranhas suas vivas não chama mais. */
    private static final int MAXIMO_LACAIOS = 5;

    private static final Aparencia APARENCIA = new Aparencia(0x3b1f4a, 0xff3a3a, 2.4f, 1.4f, 2.6f);

    private float tempoDesdeInvocacao = 0f;

    /**
     * @param dificuldade dificuldade da wave (também a das aranhas que invocar)
     * @param alvo        quem vai perseguir
     * @param terreno     chão onde anda
     */
    public RainhaAranha(Dificuldade dificuldade, Character alvo, Terreno terreno) {
        super("Rainha Aranha", VIDA_BASE, DANO_BASE, VELOCIDADE_BASE, PONTOS, dificuldade, alvo, terreno);
    }

    @Override
    protected void atualizarIA(float tpf) {
        tempoDesdeInvocacao += tpf;
        switch (getEstado()) {
            case PARADO -> {
                if (getTempoNoEstado() >= TEMPO_RUGIDO) {
                    mudarEstado(EstadoInimigo.INVOCAR); // começa logo por chamar ajuda
                }
            }
            case PERSEGUIR -> {
                if (podeInvocar()) {
                    mudarEstado(EstadoInimigo.INVOCAR);
                } else if (alvoAoAlcance()) {
                    mudarEstado(EstadoInimigo.ATACAR);
                } else {
                    andarAte(getAlvo().getPosition(), tpf, getFatorFuria());
                }
            }
            case ATACAR -> {
                virarPara(getAlvo().getPosition());
                if (podeInvocar()) {
                    mudarEstado(EstadoInimigo.INVOCAR);
                } else if (atacarAlvo()) {
                    mudarEstado(EstadoInimigo.RECUAR);
                } else if (!alvoAoAlcance()) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case RECUAR -> {
                afastarDe(getAlvo().getPosition(), tpf, getFatorFuria());
                if (getTempoNoEstado() >= TEMPO_RECUAR) {
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            case INVOCAR -> {
                virarPara(getAlvo().getPosition());
                if (getTempoNoEstado() >= TEMPO_INVOCAR) {
                    invocar(Aranha::new, isEnfurecido() ? ARANHAS_POR_INVOCACAO_FURIA : ARANHAS_POR_INVOCACAO);
                    tempoDesdeInvocacao = 0f;
                    mudarEstado(EstadoInimigo.PERSEGUIR);
                }
            }
            default -> mudarEstado(EstadoInimigo.PERSEGUIR);
        }
    }

    /** @return true se já passou o intervalo desde a última invocação e não tem aranhas a mais */
    private boolean podeInvocar() {
        float intervalo = isEnfurecido() ? INTERVALO_INVOCACOES_FURIA : INTERVALO_INVOCACOES;
        return tempoDesdeInvocacao >= intervalo && contarLacaiosVivos() < MAXIMO_LACAIOS;
    }

    @Override
    public String getDica() {
        return "Mata as aranhas antes que te cerquem!";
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
