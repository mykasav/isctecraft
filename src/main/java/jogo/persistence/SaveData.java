package jogo.persistence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Objeto de transferencia de dados (DTO) que encapsula todo o estado
 * do jogo a ser guardado ou restaurado a partir de disco.
 */
public class SaveData {

    private final long seed;
    private final int wave;
    private final String fase;
    private final float tempoFase;
    private final float playerX;
    private final float playerY;
    private final float playerZ;
    private final int vida;
    private final int pontos;
    private final List<String> itensInventario;

    /**
     * Constroi um contentor imutavel com os dados da sessao de jogo.
     *
     * @param seed            semente de geracao do terreno
     * @param wave            numero da onda atual
     * @param fase            nome da fase do ciclo dia/noite (ex.: DIA, NOITE)
     * @param tempoFase       tempo decorrido na fase atual
     * @param playerX         coordenada X do jogador
     * @param playerY         coordenada Y do jogador
     * @param playerZ         coordenada Z do jogador
     * @param vida            pontos de vida atuais do jogador
     * @param pontos          pontuacao acumulada na sessao
     * @param itensInventario lista com os nomes das classes dos itens no inventario
     */
    public SaveData(long seed, int wave, String fase, float tempoFase,
                    float playerX, float playerY, float playerZ,
                    int vida, int pontos, List<String> itensInventario) {
        this.seed = seed;
        this.wave = wave;
        this.fase = fase;
        this.tempoFase = tempoFase;
        this.playerX = playerX;
        this.playerY = playerY;
        this.playerZ = playerZ;
        this.vida = vida;
        this.pontos = pontos;
        this.itensInventario = itensInventario != null
                ? new ArrayList<>(itensInventario)
                : new ArrayList<>();
    }

    public long getSeed() { return seed; }
    public int getWave() { return wave; }
    public String getFase() { return fase; }
    public float getTempoFase() { return tempoFase; }
    public float getPlayerX() { return playerX; }
    public float getPlayerY() { return playerY; }
    public float getPlayerZ() { return playerZ; }
    public int getVida() { return vida; }
    public int getPontos() { return pontos; }

    /**
     * Devolve a lista nao modificavel dos nomes dos tipos de itens guardados.
     *
     * @return lista com os identificadores dos itens
     */
    public List<String> getItensInventario() {
        return Collections.unmodifiableList(itensInventario);
    }
}
