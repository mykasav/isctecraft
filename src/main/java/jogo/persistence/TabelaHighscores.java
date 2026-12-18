package jogo.persistence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Os N melhores resultados (top-N), guardados numa fila de prioridade.
 * <p>
 * A fila ({@link PriorityQueue}) esta ordenada ao contrario do ranking: a cabeca da fila
 * e o <b>pior</b> resultado que ainda la esta. Assim, quando entra um resultado novo e a
 * tabela passa de N, basta tirar a cabeca ({@code poll()}) para deitar fora o pior,
 * sem ordenar a tabela toda. A ordem do ranking vem de {@link EntradaHighscore#compareTo}.
 * </p>
 */
public class TabelaHighscores {

    /** Quantos resultados a tabela guarda por omissao. */
    public static final int CAPACIDADE_OMISSAO = 10;

    private final int capacidade;
    private final PriorityQueue<EntradaHighscore> fila;

    /** Cria uma tabela vazia com {@link #CAPACIDADE_OMISSAO} lugares. */
    public TabelaHighscores() {
        this(CAPACIDADE_OMISSAO);
    }

    /**
     * @param capacidade quantos resultados guarda (>= 1)
     * @throws IllegalArgumentException se a capacidade for menor que 1
     */
    public TabelaHighscores(int capacidade) {
        if (capacidade < 1) {
            throw new IllegalArgumentException("A tabela tem de ter pelo menos 1 lugar: " + capacidade);
        }
        this.capacidade = capacidade;
        this.fila = new PriorityQueue<>(Collections.reverseOrder()); // cabeca = pior resultado
    }

    /**
     * Tenta colocar um resultado na tabela. Se ela ficar com mais de N, sai o pior.
     *
     * @param entrada o resultado novo
     * @return o lugar em que ficou (1 = o melhor), ou -1 se nao entrou no top
     * @throws IllegalArgumentException se a entrada for null
     */
    public int adicionar(EntradaHighscore entrada) {
        if (entrada == null) {
            throw new IllegalArgumentException("A entrada nao pode ser null");
        }
        fila.add(entrada);
        if (fila.size() > capacidade) {
            fila.poll(); // tira o pior (pode ser a propria entrada nova)
        }
        return lugarDe(entrada);
    }

    /**
     * @param entrada um resultado
     * @return true se esse resultado entrava na tabela (ou seja, se e um highscore)
     */
    public boolean entraNoTop(EntradaHighscore entrada) {
        return fila.size() < capacidade || entrada.compareTo(fila.peek()) < 0;
    }

    /** @return os resultados, do melhor para o pior (copia: mexer na lista nao muda a tabela) */
    public List<EntradaHighscore> getTop() {
        List<EntradaHighscore> top = new ArrayList<>(fila);
        Collections.sort(top);
        return top;
    }

    /** @return o melhor resultado, ou null se a tabela esta vazia */
    public EntradaHighscore getMelhor() {
        List<EntradaHighscore> top = getTop();
        return top.isEmpty() ? null : top.get(0);
    }

    /** @return quantos resultados tem */
    public int getTamanho() {
        return fila.size();
    }

    /** @return quantos resultados consegue guardar */
    public int getCapacidade() {
        return capacidade;
    }

    /** @return o lugar (1 = melhor) da propria entrada (mesmo objeto), ou -1 se nao esta na tabela */
    private int lugarDe(EntradaHighscore entrada) {
        List<EntradaHighscore> top = getTop();
        for (int i = 0; i < top.size(); i++) {
            if (top.get(i) == entrada) {
                return i + 1;
            }
        }
        return -1;
    }
}
