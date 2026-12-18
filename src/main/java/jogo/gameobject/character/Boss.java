package jogo.gameobject.character;

import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;
import jogo.gameobject.wave.FabricaInimigos;

import java.util.ArrayList;
import java.util.List;

/**
 * Base dos bosses: os inimigos únicos que aparecem nas waves 5, 10, 15 e 20, e o
 * boss final da wave 25.
 * <p>
 * Um boss é um {@link Inimigo} com muito mais vida e golpes próprios, e com
 * <b>fases</b>: à medida que perde vida passa para fases mais perigosas
 * ({@link #getFase()}); na última fica {@link #isEnfurecido() enfurecido}.
 * Dá às subclasses duas ações que os inimigos normais não têm: um golpe em área
 * ({@link #golpeEmArea(float, int)}) e invocar lacaios ({@link #invocar(FabricaInimigos, int)}).
 */
public abstract class Boss extends Inimigo {

    /** Quanto mais depressa anda um boss enfurecido. */
    private static final float FATOR_FURIA = 1.35f;
    /** A que distância do boss aparecem os lacaios, em blocos. */
    private static final float DISTANCIA_LACAIOS = 2.5f;
    /** Os lacaios não podem aparecer num sítio muito mais alto ou baixo que o boss (ex.: em cima de uma árvore). */
    private static final float DESNIVEL_MAXIMO_LACAIOS = 1f;

    private final Dificuldade dificuldade;
    private final List<Inimigo> invocadosPorEntregar = new ArrayList<>();
    private final List<Inimigo> lacaios = new ArrayList<>();

    /**
     * Os valores base são ajustados à dificuldade da wave, como nos outros inimigos.
     *
     * @param nome           nome do boss (aparece no HUD)
     * @param vidaBase       vida antes da dificuldade
     * @param danoBase       dano antes da dificuldade
     * @param velocidadeBase velocidade antes da dificuldade
     * @param pontos         points por o derrotar
     * @param dificuldade    dificuldade da wave (também a dos lacaios que invocar)
     * @param alvo           quem persegue
     * @param terreno        chão onde anda
     */
    protected Boss(String nome, int vidaBase, int danoBase, float velocidadeBase, int pontos,
                   Dificuldade dificuldade, Character alvo, Terreno terreno) {
        super(nome,
                dificuldade.escalarVida(vidaBase),
                dificuldade.escalarDano(danoBase),
                dificuldade.escalarVelocidade(velocidadeBase),
                pontos, alvo, terreno);
        this.dificuldade = dificuldade;
    }

    /** @return uma frase curta a avisar o jogador do que este boss faz (aparece no HUD) */
    public abstract String getDica();

    // ---------------------------------------------------------------- fases

    /**
     * Por omissão um boss tem 2 fases: a 1.ª até metade da vida e a 2.ª (enfurecido) depois.
     *
     * @return a fase atual, de 1 a {@link #getNumeroFases()}
     */
    public int getFase() {
        return getHealth() * 2 > getMaxHealth() ? 1 : 2;
    }

    /** @return quantas fases tem este boss */
    public int getNumeroFases() {
        return 2;
    }

    /** @return true na última fase, em que o boss é mais rápido e perigoso */
    public boolean isEnfurecido() {
        return getFase() == getNumeroFases();
    }

    /** @return o fator de velocidade a usar ao andar: maior quando está enfurecido */
    protected float getFatorFuria() {
        return isEnfurecido() ? FATOR_FURIA : 1f;
    }

    // ---------------------------------------------------------------- golpes

    /**
     * Golpe à volta do boss (ex.: uma pancada no chão): acerta no alvo se ele estiver perto.
     *
     * @param raio distância até onde o golpe chega, em blocos
     * @param dano vida que tira ao alvo
     * @return true se acertou
     */
    protected boolean golpeEmArea(float raio, int dano) {
        if (!alvoAoAlcance(raio)) {
            return false;
        }
        getAlvo().receberDano(dano);
        return true;
    }

    /**
     * Chama lacaios, à volta do boss. Ficam à espera até o {@code GestorWaves} os
     * pôr no mundo ({@link #recolherInvocados()}).
     *
     * @param fabrica que tipo de inimigo chamar (ex.: {@code Aranha::new})
     * @param quantos quantos chamar
     */
    protected void invocar(FabricaInimigos fabrica, int quantos) {
        for (int i = 0; i < quantos; i++) {
            Inimigo lacaio = fabrica.criar(dificuldade, getAlvo(), getTerreno());
            // em círculo à volta do boss, a começar à frente dele
            double angulo = getDirecao() + 2 * Math.PI * i / quantos;
            float x = position.x + (float) Math.sin(angulo) * DISTANCIA_LACAIOS;
            float z = position.z + (float) Math.cos(angulo) * DISTANCIA_LACAIOS;
            if (!getTerreno().dentroDosLimites(x, z)
                    || Math.abs(getTerreno().getAlturaChao(x, z) - position.y) > DESNIVEL_MAXIMO_LACAIOS) {
                x = position.x; // sítio mau: aparece onde está o boss
                z = position.z;
            }
            lacaio.setPosition(x, getTerreno().getAlturaChao(x, z), z);
            invocadosPorEntregar.add(lacaio);
            lacaios.add(lacaio);
        }
    }

    /** @return quantos dos lacaios que este boss invocou ainda estão vivos */
    protected int contarLacaiosVivos() {
        lacaios.removeIf(lacaio -> !lacaio.estaVivo());
        return lacaios.size();
    }

    /** Entrega os lacaios invocados desde a última vez (e esquece-os, para não os entregar duas vezes). */
    @Override
    public List<Inimigo> recolherInvocados() {
        List<Inimigo> novos = new ArrayList<>(invocadosPorEntregar);
        invocadosPorEntregar.clear();
        return novos;
    }
}
