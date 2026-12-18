package jogo.gameobject.wave;

import jogo.engine.GameRegistry;
import jogo.gameobject.Terreno;
import jogo.gameobject.Updatable;
import jogo.gameobject.character.Boss;
import jogo.gameobject.character.Inimigo;
import jogo.gameobject.character.Player;
import jogo.gameobject.ciclo.OuvinteFases;
import jogo.gameobject.item.Item;
import jogo.loot.LootTable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Sistema de waves: a noite N traz a wave N.
 * <p>
 * Quando a noite começa cria a wave e vai fazendo aparecer os inimigos à volta
 * do jogador, um de cada vez (numa wave de boss, o boss primeiro). Que inimigos
 * aparecem decide-o o {@link PlanoWaves}. Os lacaios que os bosses invocam juntam-se
 * à wave. Os inimigos mortos saem do mundo e dão points ao jogador. A wave acaba
 * quando morrem todos (bónus de points) ou quando amanhece (os que sobram fogem,
 * sem bónus).
 * <p>
 * Ouve o {@link jogo.gameobject.ciclo.GestorFases} ({@link OuvinteFases}) e é
 * atualizado a cada frame pelo motor ({@link Updatable}).
 */
public class GestorWaves implements OuvinteFases, Updatable {

    /** Número de waves do jogo; a última é a do boss final. */
    public static final int TOTAL_WAVES = 25;

    private static final float DISTANCIA_SPAWN_MIN = 14f;
    private static final float DISTANCIA_SPAWN_MAX = 22f;
    private static final int TENTATIVAS_SPAWN = 10;

    private final GameRegistry registry;
    private final Player jogador;
    private final Terreno terreno;
    private final PlanoWaves plano;
    private final Random random;
    private final LootTable lootTable;
    private final List<Inimigo> inimigosVivos = new ArrayList<>();
    private final List<OuvinteWaves> ouvintes = new ArrayList<>();

    private Wave waveAtual;            // null entre waves (de dia)
    private Boss bossAtual;            // null se não há um boss vivo
    private float tempoAteSpawn = 0f;

    /**
     * Cria o gestor com a mistura de inimigos e bosses do {@link PlanoWaves}.
     *
     * @param registry onde os inimigos são registados para serem atualizados e desenhados
     * @param jogador  alvo dos inimigos e quem recebe os points
     * @param terreno  chão onde os inimigos aparecem e andam
     */
    public GestorWaves(GameRegistry registry, Player jogador, Terreno terreno) {
        this(registry, jogador, terreno, new PlanoWaves(), new Random());
    }

    /**
     * @param registry onde os inimigos são registados
     * @param jogador  alvo dos inimigos e quem recebe os points
     * @param terreno  chão onde os inimigos aparecem e andam
     * @param plano    que inimigos criar em cada wave
     * @param random   gerador para as posições de spawn e a escolha dos inimigos
     * @throws IllegalArgumentException se algum argumento for null
     */
    public GestorWaves(GameRegistry registry, Player jogador, Terreno terreno,
                       PlanoWaves plano, Random random) {
        this(registry, jogador, terreno, plano, random, new LootTable(random));
    }

    /**
     * @param registry  onde os inimigos e drops são registados
     * @param jogador   alvo dos inimigos e quem recebe os points
     * @param terreno   chão onde os inimigos aparecem e andam
     * @param plano     que inimigos criar em cada wave
     * @param random    gerador para as posições de spawn e a escolha dos inimigos
     * @param lootTable tabela de loot usada quando um inimigo morre
     * @throws IllegalArgumentException se algum argumento for null
     */
    public GestorWaves(GameRegistry registry, Player jogador, Terreno terreno,
                       PlanoWaves plano, Random random, LootTable lootTable) {
        if (registry == null || jogador == null || terreno == null
                || plano == null || random == null || lootTable == null) {
            throw new IllegalArgumentException("Nenhum argumento do GestorWaves pode ser null");
        }
        this.registry = registry;
        this.jogador = jogador;
        this.terreno = terreno;
        this.plano = plano;
        this.random = random;
        this.lootTable = lootTable;
    }

    @Override
    public void aoComecarNoite(int noite) {
        if (noite > TOTAL_WAVES) {
            return;
        }
        waveAtual = new Wave(noite);
        tempoAteSpawn = 0f; // o primeiro aparece logo
        for (OuvinteWaves o : new ArrayList<>(ouvintes)) {
            o.aoComecarWave(waveAtual);
        }
    }

    @Override
    public void aoComecarDia(int dia) {
        if (waveAtual != null) {
            terminarWave(false);
        }
    }

    /**
     * Remove os inimigos mortos, cria o próximo quando for a altura, junta os
     * lacaios invocados pelos bosses e acaba a wave se já estiver limpa.
     *
     * @param tpf segundos desde o último frame
     */
    @Override
    public void update(float tpf) {
        if (waveAtual == null) {
            return;
        }
        removerMortos();

        if (waveAtual.faltaCriar()) {
            tempoAteSpawn -= tpf;
            if (tempoAteSpawn <= 0f && criarInimigo()) {
                tempoAteSpawn = waveAtual.getIntervaloSpawn();
            }
        }
        juntarInvocados();

        if (waveAtual.estaLimpa()) {
            terminarWave(true);
        }
    }

    private void removerMortos() {
        Iterator<Inimigo> it = inimigosVivos.iterator();
        while (it.hasNext()) {
            Inimigo inimigo = it.next();
            if (!inimigo.estaVivo()) {
                it.remove();
                registry.remove(inimigo);
                waveAtual.registarMorto();
                jogador.addPoints(inimigo.getPontos());
                largarLoot(inimigo);
                if (inimigo == bossAtual) {
                    Boss derrotado = bossAtual;
                    bossAtual = null;
                    for (OuvinteWaves o : new ArrayList<>(ouvintes)) {
                        o.aoDerrotarBoss(derrotado);
                    }
                }
            }
        }
    }

    private void largarLoot(Inimigo inimigo) {
        lootTable.rollDrop().ifPresent(resultado -> {
            Item drop = resultado.getItem();
            drop.setPosition(
                    inimigo.getPosition().x,
                    inimigo.getPosition().y + 0.35f,
                    inimigo.getPosition().z
            );
            registry.add(drop);
            System.out.println("[Loot][" + resultado.getRarity().getDisplayName() + "] "
                    + inimigo.getName() + " deixou cair: " + drop);
        });
    }

    /** @return true se criou um inimigo (false se não encontrou sítio para ele; tenta no frame seguinte) */
    private boolean criarInimigo() {
        float[] xz = escolherPosicaoSpawn();
        if (xz == null) {
            return false;
        }
        boolean eBoss = waveAtual.proximoEBoss();
        Inimigo inimigo;
        if (eBoss) {
            bossAtual = plano.criarBoss(waveAtual, jogador, terreno);
            inimigo = bossAtual;
        } else {
            inimigo = plano.criarNormal(waveAtual, jogador, terreno, random);
        }
        inimigo.setPosition(xz[0], terreno.getAlturaChao(xz[0], xz[1]), xz[1]);
        inimigosVivos.add(inimigo);
        registry.add(inimigo);
        waveAtual.registarCriado();
        if (eBoss) {
            for (OuvinteWaves o : new ArrayList<>(ouvintes)) {
                o.aoAparecerBoss(bossAtual);
            }
        }
        return true;
    }

    /** Põe no mundo os lacaios que os inimigos (os bosses) invocaram neste frame. */
    private void juntarInvocados() {
        for (Inimigo inimigo : new ArrayList<>(inimigosVivos)) {
            for (Inimigo lacaio : inimigo.recolherInvocados()) {
                inimigosVivos.add(lacaio);
                registry.add(lacaio);
                waveAtual.registarInvocado();
            }
        }
    }

    /** Um ponto ao acaso num anel à volta do jogador, dentro do mundo; null se não encontrar. */
    private float[] escolherPosicaoSpawn() {
        float jx = jogador.getPosition().x;
        float jz = jogador.getPosition().z;
        for (int i = 0; i < TENTATIVAS_SPAWN; i++) {
            double angulo = random.nextDouble() * 2 * Math.PI;
            float distancia = DISTANCIA_SPAWN_MIN + random.nextFloat() * (DISTANCIA_SPAWN_MAX - DISTANCIA_SPAWN_MIN);
            float x = jx + (float) Math.cos(angulo) * distancia;
            float z = jz + (float) Math.sin(angulo) * distancia;
            if (terreno.dentroDosLimites(x, z)) {
                return new float[]{x, z};
            }
        }
        return null;
    }

    private void terminarWave(boolean limpa) {
        for (Inimigo inimigo : inimigosVivos) {
            registry.remove(inimigo); // ao amanhecer os que sobram fogem
        }
        inimigosVivos.clear();
        bossAtual = null;

        Wave acabada = waveAtual;
        waveAtual = null;
        int bonus = limpa ? acabada.getBonus() : 0;
        if (bonus > 0) {
            jogador.addPoints(bonus);
        }
        for (OuvinteWaves o : new ArrayList<>(ouvintes)) {
            o.aoTerminarWave(acabada, limpa, bonus);
        }
    }

    /** @param ouvinte quem vai ser avisado do início e fim das waves */
    public void adicionarOuvinte(OuvinteWaves ouvinte) {
        if (ouvinte != null && !ouvintes.contains(ouvinte)) {
            ouvintes.add(ouvinte);
        }
    }

    /** @param ouvinte quem deixa de ser avisado */
    public void removerOuvinte(OuvinteWaves ouvinte) {
        ouvintes.remove(ouvinte);
    }

    /** @return true se há uma wave a decorrer */
    public boolean isWaveAtiva() {
        return waveAtual != null;
    }

    /** @return a wave a decorrer, ou null entre waves */
    public Wave getWaveAtual() {
        return waveAtual;
    }

    /** @return o boss vivo da wave atual, ou null se não há */
    public Boss getBossAtual() {
        return bossAtual;
    }
}
