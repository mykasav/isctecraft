package jogo.gameobject.wave;

import jogo.gameobject.Terreno;
import jogo.gameobject.character.Aranha;
import jogo.gameobject.character.Boss;
import jogo.gameobject.character.Brutamontes;
import jogo.gameobject.character.Character;
import jogo.gameobject.character.Inimigo;
import jogo.gameobject.character.RainhaAranha;
import jogo.gameobject.character.SenhorDaFloresta;
import jogo.gameobject.character.Zombie;

import java.util.Random;

/**
 * Que inimigos aparecem em cada wave.
 * <ul>
 *   <li>Inimigos normais: só {@link Zombie zombies} nas primeiras waves; a partir da
 *       wave {@value #PRIMEIRA_WAVE_ARANHAS} também {@link Aranha aranhas}, cada vez
 *       mais (até {@value #PROPORCAO_MAXIMA_ARANHAS} do total).</li>
 *   <li>Bosses (nas waves de boss, ver {@link Wave#temBoss()}): o {@link Brutamontes}
 *       nas waves 5 e 15, a {@link RainhaAranha} nas 10 e 20 e o
 *       {@link SenhorDaFloresta} na última.</li>
 * </ul>
 * O {@link GestorWaves} pede-lhe os inimigos e não sabe que tipos existem; para
 * mudar a mistura de inimigos basta mudar (ou estender) esta classe.
 */
public class PlanoWaves {

    /** Primeira wave em que aparecem aranhas. */
    public static final int PRIMEIRA_WAVE_ARANHAS = 3;
    /** Parte das aranhas no total de inimigos normais, na primeira wave com aranhas. */
    private static final float PROPORCAO_INICIAL_ARANHAS = 0.15f;
    /** Quanto sobe a parte das aranhas em cada wave seguinte. */
    private static final float AUMENTO_ARANHAS = 0.03f;
    /** Nunca há mais do que esta parte de aranhas. */
    public static final float PROPORCAO_MAXIMA_ARANHAS = 0.4f;

    /**
     * @param numeroWave número da wave
     * @return a probabilidade (0 a 1) de um inimigo normal dessa wave ser uma aranha
     */
    public float proporcaoAranhas(int numeroWave) {
        if (numeroWave < PRIMEIRA_WAVE_ARANHAS) {
            return 0f;
        }
        return Math.min(PROPORCAO_MAXIMA_ARANHAS,
                PROPORCAO_INICIAL_ARANHAS + AUMENTO_ARANHAS * (numeroWave - PRIMEIRA_WAVE_ARANHAS));
    }

    /**
     * Cria um inimigo normal (não boss) para a wave, escolhido ao acaso.
     *
     * @param wave    a wave em que vai aparecer
     * @param alvo    quem vai perseguir
     * @param terreno chão onde anda
     * @param random  gerador para a escolha
     * @return um inimigo novo (sem posição definida)
     */
    public Inimigo criarNormal(Wave wave, Character alvo, Terreno terreno, Random random) {
        FabricaInimigos fabrica = random.nextFloat() < proporcaoAranhas(wave.getNumero())
                ? Aranha::new : Zombie::new;
        return fabrica.criar(wave.getDificuldade(), alvo, terreno);
    }

    /**
     * Cria o boss da wave.
     *
     * @param wave    uma wave de boss
     * @param alvo    quem vai perseguir
     * @param terreno chão onde anda
     * @return o boss novo (sem posição definida)
     * @throws IllegalArgumentException se a wave não tiver boss
     */
    public Boss criarBoss(Wave wave, Character alvo, Terreno terreno) {
        if (!wave.temBoss()) {
            throw new IllegalArgumentException("A wave " + wave.getNumero() + " não tem boss");
        }
        Dificuldade dificuldade = wave.getDificuldade();
        if (wave.getNumero() >= GestorWaves.TOTAL_WAVES) {
            return new SenhorDaFloresta(dificuldade, alvo, terreno);
        }
        // alternam: 5 e 15 o Brutamontes, 10 e 20 a Rainha Aranha
        int boss = wave.getNumero() / Wave.INTERVALO_BOSSES;
        return boss % 2 == 1
                ? new Brutamontes(dificuldade, alvo, terreno)
                : new RainhaAranha(dificuldade, alvo, terreno);
    }
}
