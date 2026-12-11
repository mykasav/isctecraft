package jogo.gameobject.ciclo;

import jogo.gameobject.Updatable;

import java.util.ArrayList;
import java.util.List;

/**
 * Controla o ciclo dia/noite: em que fase estamos, quanto tempo falta
 * e em que dia/noite vamos.
 * <p>
 * O dia N vem antes da noite N; ao fim da noite N começa o dia N+1.
 * O dia acaba quando o tempo chega ao fim ou quando o jogador o salta
 * ({@link #saltarDia()}); a noite dura sempre o mesmo tempo.
 * <p>
 * Não sabe nada do motor: o AppState chama {@link #update(float)} a cada frame
 * e lê o estado para desenhar o céu e as luzes.
 */
public class GestorFases implements Updatable {

    /** Duração do dia, em segundos (3 min). */
    public static final float DURACAO_DIA = 180f;
    /** Duração da noite, em segundos (2 min). */
    public static final float DURACAO_NOITE = 120f;

    private final float duracaoDia;
    private final float duracaoNoite;
    private final List<OuvinteFases> ouvintes = new ArrayList<>();

    private Fase fase = Fase.DIA;
    private float tempoNaFase = 0f;   // segundos desde que a fase atual começou
    private int numero = 1;           // número do dia/noite atual

    /** Cria o gestor com as durações por omissão ({@link #DURACAO_DIA}, {@link #DURACAO_NOITE}). */
    public GestorFases() {
        this(DURACAO_DIA, DURACAO_NOITE);
    }

    /**
     * Cria o gestor com durações à escolha (útil para testar).
     *
     * @param duracaoDia   duração do dia em segundos (> 0)
     * @param duracaoNoite duração da noite em segundos (> 0)
     * @throws IllegalArgumentException se alguma duração não for positiva
     */
    public GestorFases(float duracaoDia, float duracaoNoite) {
        if (duracaoDia <= 0 || duracaoNoite <= 0) {
            throw new IllegalArgumentException("As durações têm de ser positivas");
        }
        this.duracaoDia = duracaoDia;
        this.duracaoNoite = duracaoNoite;
    }

    /**
     * Avança o tempo e muda de fase quando a atual chega ao fim.
     *
     * @param tpf segundos passados desde o último frame
     */
    @Override
    public void update(float tpf) {
        tempoNaFase += tpf;
        if (tempoNaFase >= getDuracaoFase()) {
            if (fase == Fase.DIA) {
                comecarNoite();
            } else {
                comecarDia();
            }
        }
    }

    /**
     * Acaba o dia já e começa a noite. De noite não faz nada.
     *
     * @return true se o dia foi saltado, false se já era noite
     */
    public boolean saltarDia() {
        if (fase != Fase.DIA) {
            return false;
        }
        comecarNoite();
        return true;
    }

    private void comecarNoite() {
        fase = Fase.NOITE;
        tempoNaFase = 0f;
        for (OuvinteFases o : new ArrayList<>(ouvintes)) {
            o.aoComecarNoite(numero);
        }
    }

    private void comecarDia() {
        fase = Fase.DIA;
        tempoNaFase = 0f;
        numero++;
        for (OuvinteFases o : new ArrayList<>(ouvintes)) {
            o.aoComecarDia(numero);
        }
    }

    /** @param ouvinte quem vai ser avisado das mudanças de fase */
    public void adicionarOuvinte(OuvinteFases ouvinte) {
        if (ouvinte != null && !ouvintes.contains(ouvinte)) {
            ouvintes.add(ouvinte);
        }
    }

    /** @param ouvinte quem deixa de ser avisado */
    public void removerOuvinte(OuvinteFases ouvinte) {
        ouvintes.remove(ouvinte);
    }

    /** @return a fase atual */
    public Fase getFase() {
        return fase;
    }

    /** @return o número do dia/noite atual (começa em 1) */
    public int getNumero() {
        return numero;
    }

    /** @return segundos que faltam para a fase atual acabar */
    public float getTempoRestante() {
        return Math.max(0f, getDuracaoFase() - tempoNaFase);
    }

    /** @return quanto da fase atual já passou, de 0 (começou) a 1 (vai acabar) */
    public float getProgresso() {
        return Math.min(1f, tempoNaFase / getDuracaoFase());
    }

    private float getDuracaoFase() {
        return fase == Fase.DIA ? duracaoDia : duracaoNoite;
    }
    /** @return segundos decorridos na fase atual */
    public float getTempoNaFase() {
        return tempoNaFase;
    }

    /**
     * Restaura o estado do ciclo dia/noite a partir de um save e avisa os ouvintes,
     * para que os outros sistemas (waves, HUD) fiquem sincronizados com a fase carregada.
     * <p>
     * Se estava a decorrer uma noite, primeiro avisa que amanheceu (a wave em curso
     * termina sem bónus e os inimigos fogem). Se a fase carregada for NOITE, avisa
     * depois que a noite começou, o que recomeça a wave correspondente desde o início.
     * </p>
     *
     * @param fase        fase a aplicar (DIA ou NOITE); null equivale a DIA
     * @param numero      numero do dia/noite (>= 1)
     * @param tempoNaFase tempo decorrido na fase (>= 0)
     */
    public void restaurarEstado(Fase fase, int numero, float tempoNaFase) {
        if (this.fase == Fase.NOITE) {
            for (OuvinteFases o : new ArrayList<>(ouvintes)) {
                o.aoComecarDia(this.numero);
            }
        }

        this.fase = (fase != null) ? fase : Fase.DIA;
        this.numero = Math.max(1, numero);
        this.tempoNaFase = Math.max(0f, tempoNaFase);

        if (this.fase == Fase.NOITE) {
            for (OuvinteFases o : new ArrayList<>(ouvintes)) {
                o.aoComecarNoite(this.numero);
            }
        }
    }
}