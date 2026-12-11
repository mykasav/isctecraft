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
    private final int pontosTotal;
    private final int pontosSaldo;
    private final List<String> itensInventario;

    /**
     * Constroi um contentor imutavel com os dados da sessao de jogo.
     *
     * @param seed            semente de geracao do terreno
     * @param wave            numero da noite/wave atual
     * @param fase            nome da fase do ciclo dia/noite (ex.: DIA, NOITE)
     * @param tempoFase       tempo decorrido na fase atual
     * @param playerX         coordenada X do jogador
     * @param playerY         coordenada Y do jogador
     * @param playerZ         coordenada Z do jogador
     * @param vida            pontos de vida atuais do jogador
     * @param pontosTotal     pontuacao total acumulada (highscore)
     * @param pontosSaldo     saldo de points disponivel para a loja
     * @param itensInventario itens do inventario no formato {@code Tipo} ou {@code Tipo:valor}
     */
    public SaveData(long seed, int wave, String fase, float tempoFase,
                    float playerX, float playerY, float playerZ,
                    int vida, int pontosTotal, int pontosSaldo, List<String> itensInventario) {
        this.seed = seed;
        this.wave = wave;
        this.fase = fase;
        this.tempoFase = tempoFase;
        this.playerX = playerX;
        this.playerY = playerY;
        this.playerZ = playerZ;
        this.vida = vida;
        this.pontosTotal = pontosTotal;
        this.pontosSaldo = pontosSaldo;
        this.itensInventario = itensInventario != null
                ? new ArrayList<>(itensInventario)
                : new ArrayList<>();
    }

    /** @return semente de geracao do terreno */
    public long getSeed() { return seed; }

    /** @return numero da noite/wave atual */
    public int getWave() { return wave; }

    /** @return nome da fase do ciclo dia/noite */
    public String getFase() { return fase; }

    /** @return tempo decorrido na fase atual, em segundos */
    public float getTempoFase() { return tempoFase; }

    /** @return coordenada X do jogador */
    public float getPlayerX() { return playerX; }

    /** @return coordenada Y do jogador */
    public float getPlayerY() { return playerY; }

    /** @return coordenada Z do jogador */
    public float getPlayerZ() { return playerZ; }

    /** @return pontos de vida do jogador */
    public int getVida() { return vida; }

    /** @return pontuacao total acumulada (highscore) */
    public int getPontosTotal() { return pontosTotal; }

    /** @return saldo de points disponivel para a loja */
    public int getPontosSaldo() { return pontosSaldo; }

    /**
     * Devolve a lista nao modificavel dos itens guardados ({@code Tipo} ou {@code Tipo:valor}).
     *
     * @return lista com os itens do inventario
     */
    public List<String> getItensInventario() {
        return Collections.unmodifiableList(itensInventario);
    }
}
