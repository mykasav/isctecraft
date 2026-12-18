package jogo.voxel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Decide onde nascem as árvores do mundo a partir de uma seed.
 * <p>
 * O mapa é dividido em células quadradas de {@link #CELULA} blocos. Cada célula tem no
 * máximo uma árvore: sorteia-se se tem árvore, onde fica dentro da célula e a altura do tronco.
 * <p>
 * <b>Determinismo:</b> cada célula usa um {@link Random} próprio, criado a partir da seed do
 * mundo e das coordenadas da célula. Assim o resultado de uma célula não depende da ordem
 * em que as células são percorridas nem de quantas foram sorteadas antes, e a mesma seed
 * dá sempre as mesmas árvores. Também não partilha o {@code Random} do {@link GeradorTerreno},
 * por isso mexer no relevo não baralha as árvores (e vice-versa).
 * <p>
 * A árvore fica sempre a pelo menos {@link #RAIO_COPA} blocos da borda da célula, por isso
 * as copas de duas árvores vizinhas nunca se tocam.
 * <p>
 * <b>Geração v2:</b> a probabilidade de uma célula ter árvore pode variar pelo mapa
 * ({@link ProbabilidadeArvore}), o que dá zonas de mata cerrada e clareiras. O sorteio
 * de cada célula continua a ser o mesmo; só muda o limite com que é comparado.
 * <p>
 * Tal como o {@link GeradorTerreno}, esta classe só faz contas: não sabe nada de blocos.
 */
public class GeradorArvores {

    /** Lado (em blocos) de cada célula; no máximo uma árvore por célula. */
    public static final int CELULA = 8;
    /** Probabilidade de uma célula ter árvore (0 a 1) quando é igual em todo o mapa. */
    public static final double PROBABILIDADE = 0.45;
    /** Probabilidade nas clareiras (densidade 0), na geração v2. */
    public static final double PROBABILIDADE_MINIMA = 0.08;
    /** Probabilidade nas matas mais cerradas (densidade 1), na geração v2. */
    public static final double PROBABILIDADE_MAXIMA = 0.85;
    /** Altura mínima do tronco (em blocos). */
    public static final int TRONCO_MIN = 4;
    /** Altura máxima do tronco (em blocos). */
    public static final int TRONCO_MAX = 6;
    /** Quantos blocos a copa se estende para cada lado do tronco. */
    public static final int RAIO_COPA = 2;

    private final long seed;

    /**
     * @param seed seed do mundo (a mesma seed dá sempre as mesmas árvores)
     */
    public GeradorArvores(long seed) {
        this.seed = seed;
    }

    /** @return a seed usada por este gerador */
    public long getSeed() {
        return seed;
    }

    /**
     * Árvores de uma zona quadrada do mundo. Só devolve árvores cuja copa cabe toda na zona.
     *
     * @param inicioX primeira coordenada X da zona
     * @param inicioZ primeira coordenada Z da zona
     * @param tamanho lado da zona (em blocos)
     * @return lista de árvores, sempre pela mesma ordem para a mesma seed
     */
    public List<Arvore> arvoresNaZona(int inicioX, int inicioZ, int tamanho) {
        return arvoresNaZona(inicioX, inicioZ, tamanho, (x, z) -> PROBABILIDADE);
    }

    /**
     * Como {@link #arvoresNaZona(int, int, int)}, mas com a probabilidade a variar pelo mapa.
     *
     * @param inicioX       primeira coordenada X da zona
     * @param inicioZ       primeira coordenada Z da zona
     * @param tamanho       lado da zona (em blocos)
     * @param probabilidade probabilidade de árvore em cada sítio (vista no centro da célula)
     * @return lista de árvores, sempre pela mesma ordem para a mesma seed
     */
    public List<Arvore> arvoresNaZona(int inicioX, int inicioZ, int tamanho, ProbabilidadeArvore probabilidade) {
        List<Arvore> arvores = new ArrayList<>();
        int fimX = inicioX + tamanho; // exclusivo
        int fimZ = inicioZ + tamanho;

        for (int celulaX = inicioX / CELULA; celulaX * CELULA < fimX; celulaX++) {
            for (int celulaZ = inicioZ / CELULA; celulaZ * CELULA < fimZ; celulaZ++) {
                double p = probabilidade.em(celulaX * CELULA + CELULA / 2, celulaZ * CELULA + CELULA / 2);
                Arvore arvore = arvoreDaCelula(celulaX, celulaZ, p);
                if (arvore == null) {
                    continue;
                }
                boolean cabe = arvore.x() - RAIO_COPA >= inicioX && arvore.x() + RAIO_COPA < fimX
                        && arvore.z() - RAIO_COPA >= inicioZ && arvore.z() + RAIO_COPA < fimZ;
                if (cabe) {
                    arvores.add(arvore);
                }
            }
        }
        return arvores;
    }

    /**
     * Passa a densidade da floresta (0 a 1) para a probabilidade de árvore, entre
     * {@link #PROBABILIDADE_MINIMA} e {@link #PROBABILIDADE_MAXIMA}. A densidade do ruído
     * fica quase sempre perto de 0,5, por isso estica-se o meio para haver clareiras
     * e matas a sério.
     *
     * @param densidade de 0 (clareira) a 1 (mata cerrada)
     * @return a probabilidade de uma célula ter árvore
     */
    public static double probabilidadeParaDensidade(double densidade) {
        double t = Math.max(0, Math.min(1, (densidade - 0.3) / 0.4));
        return PROBABILIDADE_MINIMA + (PROBABILIDADE_MAXIMA - PROBABILIDADE_MINIMA) * t;
    }

    /** A árvore da célula (celulaX, celulaZ), ou null se a célula não tiver árvore. */
    private Arvore arvoreDaCelula(int celulaX, int celulaZ, double probabilidade) {
        Random random = new Random(seedDaCelula(celulaX, celulaZ));
        if (random.nextDouble() >= probabilidade) {
            return null;
        }
        // posição dentro da célula, longe da borda para a copa não tocar na da célula ao lado
        int espaco = CELULA - 2 * RAIO_COPA;
        int x = celulaX * CELULA + RAIO_COPA + random.nextInt(espaco);
        int z = celulaZ * CELULA + RAIO_COPA + random.nextInt(espaco);
        int alturaTronco = TRONCO_MIN + random.nextInt(TRONCO_MAX - TRONCO_MIN + 1);
        return new Arvore(x, z, alturaTronco);
    }

    /**
     * Mistura a seed do mundo com as coordenadas da célula. Os números grandes (primos)
     * espalham bem as seeds, para células vizinhas não terem sorteios parecidos.
     */
    private long seedDaCelula(int celulaX, int celulaZ) {
        return seed ^ (celulaX * 341873128712L) ^ (celulaZ * 132897987541L);
    }

    /**
     * Uma árvore a plantar.
     *
     * @param x            coordenada X do tronco
     * @param z            coordenada Z do tronco
     * @param alturaTronco quantos blocos de tronco tem (entre {@link #TRONCO_MIN} e {@link #TRONCO_MAX})
     */
    public record Arvore(int x, int z, int alturaTronco) {
    }

    /** Probabilidade (0 a 1) de haver uma árvore num sítio do mapa. */
    @FunctionalInterface
    public interface ProbabilidadeArvore {
        /**
         * @param x coordenada X do mundo
         * @param z coordenada Z do mundo
         * @return a probabilidade nesse sítio
         */
        double em(int x, int z);
    }
}
