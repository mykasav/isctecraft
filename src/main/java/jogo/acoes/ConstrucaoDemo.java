package jogo.acoes;

import jogo.engine.GameRegistry;
import jogo.gameobject.Terreno;
import jogo.gameobject.character.Player;
import jogo.gameobject.character.Zombie;
import jogo.gameobject.item.BarricadeItem;
import jogo.gameobject.item.Colocavel;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.SandItem;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.TipoBloco;
import jogo.gameobject.item.WoodItem;
import jogo.gameobject.wave.Dificuldade;
import jogo.inventory.InventoryFullException;
import jogo.voxel.GeradorArvores;
import jogo.voxel.GeradorTerreno;

import java.util.List;

/**
 * Testes (sem o motor) dos blocos: partir e colocar, blocos de defesa contra os
 * inimigos e determinismo da geração v2.
 * <p>
 * Correr com o método {@code main}: escreve OK/FALHOU em cada verificação e
 * termina com código 1 se alguma falhar.
 */
public class ConstrucaoDemo {

    private static int falhas = 0;

    public static void main(String[] args) throws InventoryFullException {
        testarTiposDeBloco();
        testarColocar();
        testarLargarMaterial();
        testarDefesasContraInimigos();
        testarGeracaoDeterminista();

        System.out.println();
        System.out.println(falhas == 0 ? "Todos os testes passaram." : falhas + " verificação(ões) falharam.");
        if (falhas > 0) {
            System.exit(1);
        }
    }

    private static void testarTiposDeBloco() {
        System.out.println("== Cada tipo de bloco tem o seu item, e o item volta a dar o bloco ==");
        for (TipoBloco tipo : TipoBloco.values()) {
            Item item = tipo.criarItem(3);
            verificar(item instanceof Colocavel c && c.getTipoBloco() == tipo && c.getQuantity() == 3,
                    tipo + " -> " + item.getName() + " x3 -> " + tipo);
        }
    }

    private static void testarColocar() throws InventoryFullException {
        System.out.println("== Colocar blocos (Q escolhe, E coloca e gasta) ==");
        Player jogador = new Player();
        jogador.getInventory().clear();
        SistemaConstrucao construcao = new SistemaConstrucao(jogador, new GameRegistry());

        verificar(!construcao.colocar(tipo -> true), "sem blocos no inventário não coloca nada");

        WoodItem madeira = new WoodItem(2);
        SandItem areia = new SandItem(1);
        jogador.getInventory().addItem(madeira);
        jogador.getInventory().addItem(areia);
        verificar(construcao.getItemEscolhido() == madeira, "sem escolher, usa o primeiro bloco do inventário");

        construcao.proximoBloco();
        verificar(construcao.getItemEscolhido() == areia, "Q passa para a areia");

        TipoBloco[] posto = new TipoBloco[1];
        verificar(construcao.colocar(tipo -> { posto[0] = tipo; return true; }) && posto[0] == TipoBloco.AREIA,
                "E coloca um bloco de areia");
        verificar(!jogador.getInventory().contains(areia), "a pilha de areia acabou e saiu do inventário");
        verificar(construcao.getItemEscolhido() == madeira, "acabada a areia, volta à madeira");

        verificar(!construcao.colocar(tipo -> false) && madeira.getQuantity() == 2,
                "num sítio que não serve não coloca nem gasta");
        construcao.colocar(tipo -> true);
        verificar(madeira.getQuantity() == 1, "cada bloco colocado gasta uma unidade");
    }

    private static void testarLargarMaterial() {
        System.out.println("== Partir um bloco larga o material no chão ==");
        GameRegistry registry = new GameRegistry();
        SistemaConstrucao construcao = new SistemaConstrucao(new Player(), registry);
        Item item = construcao.largarMaterial(TipoBloco.PEDRA, 3f, 10f, 4f);
        verificar(item instanceof StoneItem && registry.getAll().contains(item), "partir pedra deixa uma Pedra no mundo");
        verificar(item.getPosition().x == 3f && item.getPosition().y == 10f, "no sítio onde o bloco estava");
    }

    private static void testarDefesasContraInimigos() {
        System.out.println("== Areia abranda os inimigos, a barricada fere-os ==");
        Player jogador = new Player();
        jogador.setPosition(50f, 0f, 0f);

        float normal = distanciaAndada(new Chao(1f, 0f), jogador);
        float naAreia = distanciaAndada(new Chao(0.6f, 0f), jogador);
        verificar(Math.abs(naAreia / normal - 0.6f) < 0.01f,
                String.format("na areia anda 60%% (%.1f em vez de %.1f blocos)", naAreia, normal));

        Zombie zombie = new Zombie(Dificuldade.daWave(1), jogador, new Chao(1f, 10f));
        int vida = zombie.getHealth();
        for (int i = 0; i < 20; i++) {
            zombie.update(0.05f); // 1 segundo
        }
        verificar(vida - zombie.getHealth() == 10, "encostado a uma barricada perde 10 de vida por segundo");
        verificar(new BarricadeItem().getTipoBloco() == TipoBloco.BARRICADA, "as barricadas fabricadas colocam-se como bloco");
    }

    /** Quanto um zombie anda em 3 s (depois de acordar) num chão com o fator dado. */
    private static float distanciaAndada(Terreno chao, Player alvo) {
        Zombie zombie = new Zombie(Dificuldade.daWave(1), alvo, chao);
        zombie.setPosition(30f, 0f, 0f); // a 20 blocos do alvo: vê-o e vai atrás dele
        for (int i = 0; i < 30; i++) {
            zombie.update(0.05f); // 1,5 s: acorda e começa a perseguir
        }
        float inicio = zombie.getPosition().x;
        for (int i = 0; i < 60; i++) {
            zombie.update(0.05f);
        }
        return zombie.getPosition().x - inicio;
    }

    private static void testarGeracaoDeterminista() {
        System.out.println("== Geração v2: a mesma seed dá sempre o mesmo mundo ==");
        GeradorTerreno a = new GeradorTerreno(12345L, 320, 320);
        GeradorTerreno b = new GeradorTerreno(12345L, 320, 320);
        GeradorTerreno c = new GeradorTerreno(999L, 320, 320);
        boolean iguais = true;
        boolean diferentes = false;
        for (int x = 96; x < 224; x += 7) {
            for (int z = 96; z < 224; z += 7) {
                iguais &= a.alturaEm(x, z) == b.alturaEm(x, z) && a.frioEm(x, z) == b.frioEm(x, z)
                        && a.densidadeFlorestaEm(x, z) == b.densidadeFlorestaEm(x, z);
                diferentes |= a.alturaEm(x, z) != c.alturaEm(x, z);
            }
        }
        verificar(iguais, "mesma seed: mesmo relevo, mesmo clima, mesma floresta");
        verificar(diferentes, "outra seed: outro relevo");

        GeradorArvores.ProbabilidadeArvore densidade =
                (x, z) -> GeradorArvores.probabilidadeParaDensidade(a.densidadeFlorestaEm(x, z));
        List<GeradorArvores.Arvore> arvores1 = new GeradorArvores(12345L).arvoresNaZona(96, 96, 128, densidade);
        List<GeradorArvores.Arvore> arvores2 = new GeradorArvores(12345L).arvoresNaZona(96, 96, 128, densidade);
        verificar(arvores1.equals(arvores2) && !arvores1.isEmpty(), "mesma seed: as mesmas " + arvores1.size() + " árvores");
        verificar(GeradorArvores.probabilidadeParaDensidade(0) < GeradorArvores.probabilidadeParaDensidade(1),
                "mais densidade, mais árvores (clareiras e matas cerradas)");
    }

    /** Chão plano de 0 a 100, com um fator de velocidade e um dano fixos. */
    private record Chao(float fator, float dano) implements Terreno {
        @Override
        public float getAlturaChao(float x, float z) {
            return 0f;
        }

        @Override
        public boolean dentroDosLimites(float x, float z) {
            return x >= 0 && x <= 100 && Math.abs(z) <= 100;
        }

        @Override
        public float getFatorVelocidade(float x, float z) {
            return fator;
        }

        @Override
        public float getDanoPorSegundo(float x, float z) {
            return dano;
        }
    }

    private static void verificar(boolean condicao, String descricao) {
        System.out.println((condicao ? "  OK      " : "  FALHOU  ") + descricao);
        if (!condicao) {
            falhas++;
        }
    }
}
