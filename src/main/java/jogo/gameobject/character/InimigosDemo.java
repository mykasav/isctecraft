package jogo.gameobject.character;

import jogo.engine.GameRegistry;
import jogo.gameobject.GameObject;
import jogo.gameobject.Terreno;
import jogo.gameobject.wave.Dificuldade;
import jogo.gameobject.wave.GestorWaves;
import jogo.gameobject.wave.PlanoWaves;
import jogo.gameobject.wave.Wave;

import java.util.List;
import java.util.Random;

/**
 * Testes (sem o motor) da máquina de estados dos inimigos, do 2.º inimigo e dos bosses.
 * <p>
 * Cada inimigo é posto num terreno plano com um jogador parado e o tempo é
 * simulado aos bocadinhos ({@link #simular(Inimigo, float)}); no fim de cada teste
 * verifica-se o estado em que o inimigo ficou. Mostra também o polimorfismo:
 * a mesma chamada {@code update} numa lista de {@link Inimigo} faz coisas
 * diferentes conforme o tipo.
 * <p>
 * Correr com o método {@code main}: escreve OK/FALHOU em cada verificação e
 * termina com código 1 se alguma falhar.
 */
public class InimigosDemo {

    private static final float TPF = 0.05f;
    private static int falhas = 0;

    /** Chão plano à altura 0, de -100 a 100 em x e z. */
    private static final Terreno PLANO = new Terreno() {
        @Override
        public float getAlturaChao(float x, float z) {
            return 0f;
        }

        @Override
        public boolean dentroDosLimites(float x, float z) {
            return Math.abs(x) <= 100f && Math.abs(z) <= 100f;
        }
    };

    public static void main(String[] args) {
        testarZombie();
        testarAranha();
        testarBrutamontes();
        testarRainhaAranha();
        testarSenhorDaFloresta();
        testarPolimorfismo();
        testarWavesComBoss();

        System.out.println();
        System.out.println(falhas == 0 ? "Todos os testes passaram." : falhas + " verificação(ões) falharam.");
        if (falhas > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- inimigos normais

    private static void testarZombie() {
        System.out.println("== Zombie: PARADO -> PERSEGUIR -> ATACAR -> PARADO ==");
        Player jogador = novoJogador();
        Zombie zombie = new Zombie(Dificuldade.daWave(1), jogador, PLANO);
        zombie.setPosition(10f, 0f, 0f);

        verificar(zombie.getEstado() == EstadoInimigo.PARADO, "começa PARADO");
        simular(zombie, 0.5f);
        verificar(zombie.getEstado() == EstadoInimigo.PARADO, "ainda a acordar ao fim de 0,5 s");
        simular(zombie, 0.6f);
        verificar(zombie.getEstado() == EstadoInimigo.PERSEGUIR, "vê o jogador e PERSEGUE");

        simular(zombie, 4f);
        verificar(zombie.getEstado() == EstadoInimigo.ATACAR, "chegou perto e ATACA");
        verificar(jogador.getHealth() < jogador.getMaxHealth(), "o jogador levou dano (" + jogador.getHealth() + ")");

        jogador.setPosition(60f, 0f, 0f);
        zombie.update(TPF);
        verificar(zombie.getEstado() == EstadoInimigo.PERSEGUIR, "o jogador fugiu do alcance: volta a PERSEGUIR");
        zombie.update(TPF);
        verificar(zombie.getEstado() == EstadoInimigo.PARADO, "o jogador está longe demais: fica PARADO");

        Zombie outro = new Zombie(Dificuldade.daWave(1), jogador, PLANO);
        outro.setPosition(30f, 0f, 30f);
        outro.receberDano(1);
        verificar(outro.getEstado() == EstadoInimigo.PERSEGUIR, "um golpe acorda um zombie PARADO");
    }

    private static void testarAranha() {
        System.out.println("== Aranha: PERSEGUIR -> ATACAR -> RECUAR -> PERSEGUIR ==");
        Player jogador = novoJogador();
        Aranha aranha = new Aranha(Dificuldade.daWave(3), jogador, PLANO);
        aranha.setPosition(12f, 0f, 0f);

        verificar(aranha.getVelocidade() > new Zombie(Dificuldade.daWave(3), jogador, PLANO).getVelocidade(),
                "é mais rápida do que um zombie");
        EstadoInimigo estado = simularAte(aranha, EstadoInimigo.RECUAR, 10f);
        verificar(estado == EstadoInimigo.RECUAR, "mordeu e foi RECUAR");
        verificar(jogador.getHealth() < jogador.getMaxHealth(), "o jogador levou uma mordida");

        float antes = distancia(aranha, jogador);
        simular(aranha, 0.8f);
        verificar(distancia(aranha, jogador) > antes, "a recuar afasta-se do jogador");
        simular(aranha, 0.5f);
        verificar(aranha.getEstado() == EstadoInimigo.PERSEGUIR, "acabou de recuar e volta a PERSEGUIR");
    }

    // ---------------------------------------------------------------- bosses

    private static void testarBrutamontes() {
        System.out.println("== Brutamontes: PREPARAR (aviso) -> pancada -> DESCANSAR ==");
        Player jogador = novoJogador();
        Brutamontes boss = new Brutamontes(Dificuldade.daWave(5), jogador, PLANO);
        boss.setPosition(8f, 0f, 0f);

        verificar(simularAte(boss, EstadoInimigo.PREPARAR, 10f) == EstadoInimigo.PREPARAR,
                "chegou perto e começou a PREPARAR a pancada");
        verificar(jogador.getHealth() == jogador.getMaxHealth(), "a preparar ainda não bateu");
        simularAte(boss, EstadoInimigo.DESCANSAR, 3f);
        verificar(boss.getEstado() == EstadoInimigo.DESCANSAR, "deu a pancada e fica a DESCANSAR");
        verificar(jogador.getHealth() == jogador.getMaxHealth() - boss.getDano(), "a pancada tirou " + boss.getDano());

        // desta vez o jogador foge enquanto ele prepara
        Player esperto = novoJogador();
        Brutamontes outro = new Brutamontes(Dificuldade.daWave(5), esperto, PLANO);
        outro.setPosition(8f, 0f, 0f);
        simularAte(outro, EstadoInimigo.PREPARAR, 10f);
        esperto.setPosition(-10f, 0f, 0f);
        simularAte(outro, EstadoInimigo.DESCANSAR, 3f);
        verificar(esperto.getHealth() == esperto.getMaxHealth(), "fugir durante o aviso evita a pancada");

        verificar(!outro.isEnfurecido() && outro.getFase() == 1, "com a vida toda está na fase 1");
        outro.receberDano(outro.getMaxHealth() / 2 + 1);
        verificar(outro.isEnfurecido() && outro.getFase() == 2, "com menos de metade da vida fica ENFURECIDO");
    }

    private static void testarRainhaAranha() {
        System.out.println("== Rainha Aranha: INVOCAR aranhas ==");
        Player jogador = novoJogador();
        RainhaAranha rainha = new RainhaAranha(Dificuldade.daWave(10), jogador, PLANO);
        rainha.setPosition(15f, 0f, 0f);

        simularAte(rainha, EstadoInimigo.INVOCAR, 3f);
        verificar(rainha.getEstado() == EstadoInimigo.INVOCAR, "começa por INVOCAR");
        simularAte(rainha, EstadoInimigo.PERSEGUIR, 3f);
        List<Inimigo> lacaios = rainha.recolherInvocados();
        verificar(lacaios.size() == 2 && lacaios.stream().allMatch(l -> l instanceof Aranha),
                "invocou 2 aranhas");
        verificar(rainha.recolherInvocados().isEmpty(), "os lacaios só são entregues uma vez");
    }

    private static void testarSenhorDaFloresta() {
        System.out.println("== Senhor da Floresta: 3 fases ==");
        Player jogador = novoJogador();
        SenhorDaFloresta boss = new SenhorDaFloresta(Dificuldade.daWave(25), jogador, PLANO);
        boss.setPosition(15f, 0f, 0f);
        int vida = boss.getMaxHealth();

        verificar(boss.getFase() == 1 && boss.getNumeroFases() == 3, "começa na fase 1 de 3");
        boss.receberDano(vida / 3 + 1);
        verificar(boss.getFase() == 2, "perdeu 1/3 da vida: fase 2");
        boss.receberDano(vida / 3 + 1);
        verificar(boss.getFase() == 3 && boss.isEnfurecido(), "perdeu 2/3 da vida: fase 3, enfurecido");

        // na fase 3, com o jogador longe, invoca zombies, prepara uma investida e corre para ele
        simularAte(boss, EstadoInimigo.INVOCAR, 5f);
        verificar(boss.getEstado() == EstadoInimigo.INVOCAR, "a partir da fase 2 INVOCA");
        simularAte(boss, EstadoInimigo.INVESTIDA, 5f);
        verificar(boss.getEstado() == EstadoInimigo.INVESTIDA, "na fase 3 faz uma INVESTIDA");
        verificar(boss.recolherInvocados().stream().allMatch(l -> l instanceof Zombie), "os lacaios são zombies");
        simularAte(boss, EstadoInimigo.DESCANSAR, 3f);
        verificar(jogador.getHealth() < jogador.getMaxHealth(), "a investida acertou no jogador parado");
    }

    // ---------------------------------------------------------------- polimorfismo e waves

    private static void testarPolimorfismo() {
        System.out.println("== Polimorfismo: o mesmo update, comportamentos diferentes ==");
        Player jogador = novoJogador();
        Dificuldade d = Dificuldade.daWave(5);
        List<Inimigo> inimigos = List.of(
                new Zombie(d, jogador, PLANO), new Aranha(d, jogador, PLANO), new Brutamontes(d, jogador, PLANO));
        for (Inimigo inimigo : inimigos) {
            inimigo.setPosition(3f, 0f, 0f);
        }
        for (int i = 0; i < 60; i++) { // 3 s
            for (Inimigo inimigo : inimigos) {
                inimigo.update(TPF);
            }
        }
        for (Inimigo inimigo : inimigos) {
            System.out.println("   " + inimigo.getName() + " -> " + inimigo.getEstado());
        }
        verificar(inimigos.get(0).getEstado() != inimigos.get(2).getEstado(),
                "o zombie e o brutamontes não estão a fazer o mesmo");
    }

    private static void testarWavesComBoss() {
        System.out.println("== Waves: bosses nas waves 5/10/15/20 e boss final na 25 ==");
        Player jogador = novoJogador();
        PlanoWaves plano = new PlanoWaves();
        for (int n = 1; n <= GestorWaves.TOTAL_WAVES; n++) {
            Wave wave = new Wave(n);
            boolean deveTer = n % 5 == 0;
            if (wave.temBoss() != deveTer) {
                verificar(false, "a wave " + n + (deveTer ? " devia" : " não devia") + " ter boss");
            }
        }
        verificar(plano.criarBoss(new Wave(5), jogador, PLANO) instanceof Brutamontes, "wave 5: Brutamontes");
        verificar(plano.criarBoss(new Wave(10), jogador, PLANO) instanceof RainhaAranha, "wave 10: Rainha Aranha");
        verificar(plano.criarBoss(new Wave(15), jogador, PLANO) instanceof Brutamontes, "wave 15: Brutamontes");
        verificar(plano.criarBoss(new Wave(20), jogador, PLANO) instanceof RainhaAranha, "wave 20: Rainha Aranha");
        verificar(plano.criarBoss(new Wave(25), jogador, PLANO) instanceof SenhorDaFloresta, "wave 25: Senhor da Floresta");
        try {
            plano.criarBoss(new Wave(4), jogador, PLANO);
            verificar(false, "pedir o boss de uma wave sem boss devia dar erro");
        } catch (IllegalArgumentException e) {
            verificar(true, "wave sem boss: " + e.getMessage());
        }
        verificar(plano.proporcaoAranhas(2) == 0f && plano.proporcaoAranhas(3) > 0f, "as aranhas aparecem a partir da wave 3");

        // a wave 10 a sério: o boss aparece primeiro e as aranhas que invoca juntam-se à wave
        GameRegistry registry = new GameRegistry();
        jogador.setPosition(0f, 0f, 0f);
        GestorWaves gestor = new GestorWaves(registry, jogador, PLANO, plano, new Random(42));
        gestor.aoComecarNoite(10);
        int totalInicial = gestor.getWaveAtual().getTotalInimigos();
        gestor.update(TPF);
        verificar(gestor.getBossAtual() instanceof RainhaAranha, "o primeiro inimigo da wave 10 é o boss");
        for (int i = 0; i < 80; i++) { // 4 s: tempo para a rainha invocar
            gestor.update(TPF);
            for (GameObject obj : registry.getAll()) {
                if (obj instanceof Inimigo inimigo) {
                    inimigo.update(TPF);
                }
            }
        }
        verificar(gestor.getWaveAtual().getTotalInimigos() > totalInicial,
                "as aranhas invocadas contam na wave (" + totalInicial + " -> "
                        + gestor.getWaveAtual().getTotalInimigos() + ")");

        Boss boss = gestor.getBossAtual();
        int pontosAntes = jogador.getTotalScore();
        boss.receberDano(boss.getMaxHealth());
        gestor.update(TPF);
        verificar(gestor.getBossAtual() == null, "o boss morto sai da wave");
        verificar(jogador.getTotalScore() - pontosAntes >= boss.getPontos(), "matar o boss dá " + boss.getPontos() + " points");
    }

    // ---------------------------------------------------------------- ajudas

    private static Player novoJogador() {
        Player jogador = new Player();
        jogador.setPosition(0f, 0f, 0f);
        return jogador;
    }

    /** Avança o tempo de um inimigo aos bocadinhos de {@link #TPF}. */
    private static void simular(Inimigo inimigo, float segundos) {
        for (float t = 0f; t < segundos; t += TPF) {
            inimigo.update(TPF);
        }
    }

    /** Avança o tempo até o inimigo chegar ao estado pedido (ou acabar o tempo). @return o estado final */
    private static EstadoInimigo simularAte(Inimigo inimigo, EstadoInimigo estado, float maximo) {
        for (float t = 0f; t < maximo && inimigo.getEstado() != estado; t += TPF) {
            inimigo.update(TPF);
        }
        return inimigo.getEstado();
    }

    private static float distancia(GameObject a, GameObject b) {
        float dx = a.getPosition().x - b.getPosition().x;
        float dz = a.getPosition().z - b.getPosition().z;
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    private static void verificar(boolean condicao, String descricao) {
        System.out.println((condicao ? "  OK      " : "  FALHOU  ") + descricao);
        if (!condicao) {
            falhas++;
        }
    }
}
