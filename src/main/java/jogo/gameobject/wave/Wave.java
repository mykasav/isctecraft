package jogo.gameobject.wave;

/**
 * Uma wave de inimigos: quantos tem, quão fortes são e quantos já foram criados e mortos.
 * <p>
 * Cada wave tem mais inimigos, mais fortes ({@link Dificuldade}) e a aparecer
 * mais depressa do que a anterior. A wave está limpa quando morrem todos.
 * <p>
 * De {@value #INTERVALO_BOSSES} em {@value #INTERVALO_BOSSES} waves há um boss:
 * é o primeiro a aparecer e a wave traz só metade dos inimigos normais.
 * Os lacaios que um boss invoca juntam-se à wave ({@link #registarInvocado()}).
 */
public class Wave {

    /** Há um boss nas waves múltiplas deste número (5, 10, 15...). */
    public static final int INTERVALO_BOSSES = 5;

    private static final int INIMIGOS_INICIAIS = 3;
    private static final int INIMIGOS_POR_WAVE = 2;
    private static final int BONUS_POR_WAVE = 25;
    private static final float INTERVALO_SPAWN_INICIAL = 3f;
    private static final float REDUCAO_INTERVALO = 0.1f;
    private static final float INTERVALO_SPAWN_MINIMO = 0.8f;

    private final int numero;
    private int totalInimigos;
    private final Dificuldade dificuldade;
    private int criados = 0;
    private int mortos = 0;

    /**
     * @param numero número da wave (a primeira é a 1)
     * @throws IllegalArgumentException se o número for menor que 1
     */
    public Wave(int numero) {
        this.dificuldade = Dificuldade.daWave(numero); // valida o número
        this.numero = numero;
        int normais = INIMIGOS_INICIAIS + INIMIGOS_POR_WAVE * (numero - 1);
        // numa wave de boss: o boss mais metade dos inimigos normais
        this.totalInimigos = temBoss() ? normais / 2 + 1 : normais;
    }

    /** @return true se esta wave tem um boss */
    public boolean temBoss() {
        return numero % INTERVALO_BOSSES == 0;
    }

    /** @return true se o próximo inimigo a criar é o boss (o boss aparece antes de todos) */
    public boolean proximoEBoss() {
        return temBoss() && criados == 0;
    }

    /** @return true se ainda há inimigos desta wave por criar */
    public boolean faltaCriar() {
        return criados < totalInimigos;
    }

    /** Conta mais um inimigo criado. */
    public void registarCriado() {
        if (!faltaCriar()) {
            throw new IllegalStateException("A wave " + numero + " já criou todos os inimigos");
        }
        criados++;
    }

    /** Conta um inimigo que se juntou à wave já criado (um lacaio invocado por um boss). */
    public void registarInvocado() {
        totalInimigos++;
        criados++;
    }

    /** Conta mais um inimigo morto. */
    public void registarMorto() {
        if (mortos >= criados) {
            throw new IllegalStateException("Não pode morrer um inimigo que não foi criado");
        }
        mortos++;
    }

    /** @return true quando todos os inimigos da wave foram criados e mortos */
    public boolean estaLimpa() {
        return mortos == totalInimigos;
    }

    /** @return número da wave */
    public int getNumero() {
        return numero;
    }

    /** @return quantos inimigos a wave tem ao todo */
    public int getTotalInimigos() {
        return totalInimigos;
    }

    /** @return quantos inimigos falta matar (vivos + por criar) */
    public int getRestantes() {
        return totalInimigos - mortos;
    }

    /** @return a dificuldade dos inimigos desta wave */
    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    /** @return segundos entre o aparecimento de dois inimigos seguidos */
    public float getIntervaloSpawn() {
        return Math.max(INTERVALO_SPAWN_MINIMO, INTERVALO_SPAWN_INICIAL - REDUCAO_INTERVALO * (numero - 1));
    }

    /** @return points extra por limpar a wave antes de amanhecer (a dobrar numa wave de boss) */
    public int getBonus() {
        return BONUS_POR_WAVE * numero * (temBoss() ? 2 : 1);
    }
}
