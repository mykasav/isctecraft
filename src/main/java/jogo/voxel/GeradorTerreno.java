package jogo.voxel;

import java.util.Random;

/**
 * Gera o relevo do mundo a partir de uma seed (heightmap).
 * <p>
 * Para cada coluna (x, z) devolve a altura do chão. A altura vem de "value noise":
 * espalha-se uma grelha de valores aleatórios pelo mapa e, entre os pontos da grelha,
 * os valores são interpolados de forma suave. Assim o terreno tem colinas em vez de
 * blocos ao calhas.
 * <p>
 * Usam-se duas grelhas: uma larga (colinas grandes) e uma estreita (pequenas
 * irregularidades). A mesma seed gera sempre o mesmo terreno.
 * <p>
 * <b>Geração v2:</b> mais duas grelhas, com o mesmo método, dão o "clima"
 * ({@link #frioEm(int, int)}: onde os lagos gelam) e a densidade da floresta
 * ({@link #densidadeFlorestaEm(int, int)}: clareiras e matas cerradas). São sorteadas
 * depois das do relevo, por isso o relevo de uma seed é o mesmo da v1.
 * <p>
 * Esta classe só faz contas: não sabe nada de blocos nem do motor.
 */
public class GeradorTerreno {

    /** Altura média do chão (em blocos). */
    public static final int ALTURA_BASE = 10;
    /** Quanto o chão pode subir ou descer em relação à altura base. */
    public static final int AMPLITUDE = 6;
    /** Distância entre pontos da grelha larga (maior = colinas mais largas). */
    public static final int CELULA_GRANDE = 32;
    /** Distância entre pontos da grelha estreita. */
    public static final int CELULA_PEQUENA = 8;
    /** Peso da grelha larga na altura final (o resto vem da estreita). */
    public static final double PESO_GRANDE = 0.75;
    /** Distância entre pontos da grelha do clima (zonas frias têm dezenas de blocos). */
    public static final int CELULA_CLIMA = 48;
    /** Distância entre pontos da grelha da densidade da floresta. */
    public static final int CELULA_FLORESTA = 24;

    private final long seed;
    private final double[][] grelhaGrande;
    private final double[][] grelhaPequena;
    private final double[][] grelhaClima;
    private final double[][] grelhaFloresta;

    /**
     * Cria o gerador e sorteia as grelhas de valores aleatórios.
     *
     * @param seed         seed do mundo (a mesma seed dá sempre o mesmo relevo)
     * @param largura      tamanho do mundo no eixo X
     * @param profundidade tamanho do mundo no eixo Z
     */
    public GeradorTerreno(long seed, int largura, int profundidade) {
        this.seed = seed;
        Random random = new Random(seed);
        this.grelhaGrande = criarGrelha(random, largura, profundidade, CELULA_GRANDE);
        this.grelhaPequena = criarGrelha(random, largura, profundidade, CELULA_PEQUENA);
        // v2: sorteadas a seguir, para não mudarem as grelhas do relevo
        this.grelhaClima = criarGrelha(random, largura, profundidade, CELULA_CLIMA);
        this.grelhaFloresta = criarGrelha(random, largura, profundidade, CELULA_FLORESTA);
    }

    /** @return a seed usada por este gerador */
    public long getSeed() {
        return seed;
    }

    /**
     * Altura do chão na coluna (x, z).
     *
     * @param x coordenada X do mundo
     * @param z coordenada Z do mundo
     * @return y do bloco do topo, entre {@code ALTURA_BASE - AMPLITUDE} e {@code ALTURA_BASE + AMPLITUDE}
     */
    public int alturaEm(int x, int z) {
        double grande = ruido(grelhaGrande, x, z, CELULA_GRANDE);
        double pequeno = ruido(grelhaPequena, x, z, CELULA_PEQUENA);
        double valor = grande * PESO_GRANDE + pequeno * (1 - PESO_GRANDE); // entre 0 e 1

        // passa de [0, 1] para [-AMPLITUDE, +AMPLITUDE] à volta da altura base
        return ALTURA_BASE + (int) Math.round((valor * 2 - 1) * AMPLITUDE);
    }

    /**
     * Quão frio é o sítio (v2). Nas zonas mais frias os lagos ficam gelados.
     *
     * @param x coordenada X do mundo
     * @param z coordenada Z do mundo
     * @return de 0 (quente) a 1 (gelado), a variar devagar pelo mapa
     */
    public double frioEm(int x, int z) {
        return ruido(grelhaClima, x, z, CELULA_CLIMA);
    }

    /**
     * Quão cerrada é a floresta no sítio (v2).
     *
     * @param x coordenada X do mundo
     * @param z coordenada Z do mundo
     * @return de 0 (clareira) a 1 (mata cerrada)
     */
    public double densidadeFlorestaEm(int x, int z) {
        return ruido(grelhaFloresta, x, z, CELULA_FLORESTA);
    }

    /** Uma grelha com um valor aleatório (0 a 1) em cada ponto, a cobrir o mundo todo. */
    private double[][] criarGrelha(Random random, int largura, int profundidade, int celula) {
        int pontosX = largura / celula + 2;      // +2 para a última célula ter os 4 cantos
        int pontosZ = profundidade / celula + 2;
        double[][] grelha = new double[pontosX][pontosZ];
        for (int i = 0; i < pontosX; i++) {
            for (int j = 0; j < pontosZ; j++) {
                grelha[i][j] = random.nextDouble();
            }
        }
        return grelha;
    }

    /**
     * Valor da grelha no ponto (x, z), interpolado entre os 4 cantos da célula onde ele cai.
     */
    private double ruido(double[][] grelha, int x, int z, int celula) {
        int i = x / celula;
        int j = z / celula;

        // posição dentro da célula, de 0 a 1
        double fx = suavizar((x % celula) / (double) celula);
        double fz = suavizar((z % celula) / (double) celula);

        double cantoA = grelha[i][j];
        double cantoB = grelha[i + 1][j];
        double cantoC = grelha[i][j + 1];
        double cantoD = grelha[i + 1][j + 1];

        double cima = interpolar(cantoA, cantoB, fx);
        double baixo = interpolar(cantoC, cantoD, fx);
        return interpolar(cima, baixo, fz);
    }

    /** Mistura a com b: t = 0 dá a, t = 1 dá b. */
    private double interpolar(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** Curva em S (smoothstep): evita "bicos" na passagem de uma célula para a outra. */
    private double suavizar(double t) {
        return t * t * (3 - 2 * t);
    }
}
