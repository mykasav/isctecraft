package jogo.gameobject.wave;

/**
 * Uma wave de inimigos: quantos tem, quão fortes são e quantos já foram criados e mortos.
 * <p>
 * Cada wave tem mais inimigos, mais fortes ({@link Dificuldade}) e a aparecer
 * mais depressa do que a anterior. A wave está limpa quando morrem todos.
 */
public class Wave {

    private static final int INIMIGOS_INICIAIS = 3;
    private static final int INIMIGOS_POR_WAVE = 2;
    private static final int BONUS_POR_WAVE = 25;
    private static final float INTERVALO_SPAWN_INICIAL = 3f;
    private static final float REDUCAO_INTERVALO = 0.1f;
    private static final float INTERVALO_SPAWN_MINIMO = 0.8f;

    private final int numero;
    private final int totalInimigos;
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
        this.totalInimigos = INIMIGOS_INICIAIS + INIMIGOS_POR_WAVE * (numero - 1);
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

    /** @return points extra por limpar a wave antes de amanhecer */
    public int getBonus() {
        return BONUS_POR_WAVE * numero;
    }
}
