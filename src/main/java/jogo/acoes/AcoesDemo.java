package jogo.acoes;

import jogo.crafting.CraftingManager;
import jogo.engine.GameRegistry;
import jogo.gameobject.character.Player;
import jogo.gameobject.character.VendorNpc;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.MonsterFangItem;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Testes de apanhar itens do chão e de fazer crafting e compras pelas teclas
 * (correr com {@code -ea} para ativar as verificações).
 */
public class AcoesDemo {

    /**
     * Corre os cenários de teste.
     *
     * @param args não usados
     */
    public static void main(String[] args) {
        System.out.println("=== TESTE: RECOLHA, CRAFTING E LOJA NO JOGO ===");
        testarRecolha();
        testarCrafting();
        testarLoja();
        testarPocao();
        System.out.println("\n=== TODOS OS TESTES PASSARAM ===");
    }

    private static void testarRecolha() {
        System.out.println("\n--- 1. Apanhar itens do chao ---");
        GameRegistry registry = new GameRegistry();
        Player jogador = new Player();
        jogador.setPosition(10f, 5f, 10f);
        SistemaRecolha recolha = new SistemaRecolha(registry, jogador);
        List<String> mensagens = new ArrayList<>();
        recolha.adicionarOuvinte((t, d, ok) -> mensagens.add((ok ? "OK: " : "FALHOU: ") + t));

        WoodItem perto = noChao(registry, new WoodItem(5), 10.8f, 5f, 10.5f);
        WoodItem pilha = noChao(registry, new WoodItem(3), 9.5f, 5.5f, 10f);
        StoneItem longe = noChao(registry, new StoneItem(4), 14f, 5f, 10f);
        StoneItem alto = noChao(registry, new StoneItem(2), 10f, 9f, 10f);

        recolha.update(0.016f);
        assert jogador.getInventory().countItem("Madeira") == 8 : "devia ter 5 + 3 de madeira";
        assert jogador.getInventory().getSize() == 1 : "a madeira devia ficar numa so pilha";
        assert !registry.getAll().contains(perto) && !registry.getAll().contains(pilha) : "madeira saiu do mundo";
        assert registry.getAll().contains(longe) && registry.getAll().contains(alto) : "itens longe ficam no chao";
        System.out.println("  Madeira x5 + x3 apanhada numa so pilha (8); itens longe ou muito acima ficaram no chao.");

        jogador.setPosition(14f, 5f, 10f);
        recolha.update(0.016f);
        assert jogador.getInventory().countItem("Pedra") == 4 : "pedra apanhada ao chegar perto";
        System.out.println("  Ao andar ate a pedra, foi apanhada.");

        // Inventário cheio: o item fica no chão e o aviso aparece uma só vez
        Player cheio = new Player();
        SistemaRecolha recolhaCheio = new SistemaRecolha(registry, cheio);
        List<String> avisos = new ArrayList<>();
        recolhaCheio.adicionarOuvinte((t, d, ok) -> avisos.add(t));
        try {
            while (!cheio.getInventory().isFull()) {
                cheio.getInventory().addItem(new HealthPotion());
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        cheio.setPosition(10f, 9f, 10f);
        recolhaCheio.update(0.016f);
        recolhaCheio.update(0.016f);
        assert registry.getAll().contains(alto) : "com o inventario cheio o item fica no chao";
        assert avisos.size() == 1 : "o aviso de inventario cheio so aparece uma vez";
        System.out.println("  Inventario cheio: o item ficou no chao e o aviso apareceu 1 vez.");

        // Pilha do mesmo tipo já no inventário: entra mesmo com o inventário cheio
        Player cheioComPilha = new Player();
        try {
            cheioComPilha.getInventory().addItem(new StoneItem(1));
            while (!cheioComPilha.getInventory().isFull()) {
                cheioComPilha.getInventory().addItem(new HealthPotion());
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        cheioComPilha.setPosition(10f, 9f, 10f);
        new SistemaRecolha(registry, cheioComPilha).update(0.016f);
        assert cheioComPilha.getInventory().countItem("Pedra") == 3 : "junta-se a pilha existente";
        assert !registry.getAll().contains(alto) : "e sai do mundo";
        System.out.println("  Inventario cheio mas com pilha de pedra: a pedra juntou-se a pilha.");
        System.out.println("  Mensagens: " + mensagens);
    }

    private static void testarCrafting() {
        System.out.println("\n--- 2. Crafting pelas teclas C e F ---");
        GameRegistry registry = new GameRegistry();
        Player jogador = new Player();
        GestorAcoes acoes = new GestorAcoes(jogador, new CraftingManager(), registry);
        List<String> mensagens = new ArrayList<>();
        acoes.adicionarOuvinte((t, d, ok) -> mensagens.add((ok ? "OK: " : "FALHOU: ") + t));

        acoes.confirmar();
        assert mensagens.get(0).startsWith("FALHOU") : "F sem nada escolhido falha";

        acoes.proximaReceita(); // receita 1: espada de madeira (3x Madeira)
        assert acoes.getModo() == GestorAcoes.Modo.CRAFTING;
        acoes.confirmar();
        assert mensagens.get(mensagens.size() - 1).startsWith("FALHOU") : "sem madeira nao fabrica";

        try {
            jogador.getInventory().addItem(new WoodItem(3));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        acoes.confirmar();
        assert jogador.getInventory().countItem("Madeira") == 0 : "gastou a madeira";
        assert jogador.getInventory().countItem("Espada de Madeira") == 1 : "fabricou a espada";
        System.out.println("  Sem materiais falhou; com 3x Madeira fabricou a espada.");

        // A tecla C dá a volta às receitas todas
        int total = new CraftingManager().getRecipes().size();
        for (int i = 0; i < total; i++) {
            acoes.proximaReceita();
        }
        assert mensagens.get(mensagens.size() - 1).contains("Receita 1/") : "volta a primeira receita";
        System.out.println("  C percorre as " + total + " receitas e volta a primeira.");
        System.out.println("  Mensagens: " + mensagens);
    }

    private static void testarLoja() {
        System.out.println("\n--- 3. Loja pelas teclas B e F ---");
        GameRegistry registry = new GameRegistry();
        Player jogador = new Player();
        jogador.setPosition(0f, 5f, 0f);
        GestorAcoes acoes = new GestorAcoes(jogador, new CraftingManager(), registry);
        List<String> mensagens = new ArrayList<>();
        acoes.adicionarOuvinte((t, d, ok) -> mensagens.add((ok ? "OK: " : "FALHOU: ") + t));

        VendorNpc vendedor = new VendorNpc();
        vendedor.setPosition(10f, 5f, 0f);
        registry.add(vendedor);

        acoes.proximoArtigo();
        assert acoes.getModo() == GestorAcoes.Modo.NENHUM : "longe do vendedor nao abre a loja";

        jogador.setPosition(8f, 5f, 0f);
        acoes.proximoArtigo(); // artigo 1
        assert acoes.getModo() == GestorAcoes.Modo.LOJA;
        acoes.confirmar();
        assert mensagens.get(mensagens.size() - 1).startsWith("FALHOU") : "sem points nao compra";

        jogador.addPoints(200);
        int saldo = jogador.getPointsBalance();
        int itens = jogador.getInventory().getSize();
        acoes.confirmar();
        assert jogador.getPointsBalance() < saldo : "gastou points";
        assert jogador.getInventory().getSize() == itens + 1 : "recebeu o artigo";
        System.out.println("  Longe nao abriu; sem points falhou; com points comprou (saldo "
                + saldo + " -> " + jogador.getPointsBalance() + ").");

        jogador.setPosition(30f, 5f, 0f);
        acoes.confirmar();
        assert mensagens.get(mensagens.size() - 1).startsWith("FALHOU") : "afastou-se: nao compra";
        assert acoes.getModo() == GestorAcoes.Modo.NENHUM;
        System.out.println("  Depois de se afastar, o F ja nao compra.");

        // Drop raro apanhado e usado numa receita avançada
        try {
            jogador.getInventory().addItem(new MonsterFangItem(1));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        assert jogador.getInventory().countItem("Presa de Monstro") == 1;
        System.out.println("  Mensagens: " + mensagens);
    }

    private static void testarPocao() {
        System.out.println("\n--- 4. Beber pocao de vida (tecla H e E no chao) ---");
        GameRegistry registry = new GameRegistry();
        Player jogador = new Player();
        GestorAcoes acoes = new GestorAcoes(jogador, new CraftingManager(), registry);
        List<String> mensagens = new ArrayList<>();
        acoes.adicionarOuvinte((t, d, ok) -> mensagens.add((ok ? "OK: " : "FALHOU: ") + t));

        // Sem poções no inventário
        assert !acoes.beberPocao() : "sem pocao nao pode beber";
        assert mensagens.get(mensagens.size() - 1).startsWith("FALHOU");

        // Poção já gasta no inventário é ignorada
        HealthPotion usada = new HealthPotion(40);
        usada.setUsed(true);
        HealthPotion valida = new HealthPotion(50);
        try {
            jogador.getInventory().addItem(usada);
            jogador.getInventory().addItem(valida);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }

        // Com vida cheia não desperdiça a poção
        assert !acoes.beberPocao() : "com vida cheia nao bebe a pocao";
        assert !valida.isUsed() : "pocao nao fica gasta";
        assert jogador.getInventory().contains(valida) : "pocao continua no inventario";

        // Ferido: bebe a primeira poção por usar, cura e remove do inventário
        jogador.setHealth(70);
        assert acoes.beberPocao() : "ferido deve beber a pocao";
        assert jogador.getHealth() == 100 : "cura limitada a vida maxima (70 + 50 -> 100)";
        assert valida.isUsed() : "pocao ficou marcada como usada";
        assert !jogador.getInventory().contains(valida) : "pocao bebida sai do inventario";
        assert mensagens.get(mensagens.size() - 1).startsWith("OK:");

        // Morto não pode beber
        HealthPotion noChao = noChao(registry, new HealthPotion(30), 1f, 0f, 1f);
        jogador.setHealth(0);
        assert !acoes.beberPocaoDoChao(noChao) : "jogador morto nao bebe pocao";
        assert registry.getAll().contains(noChao) : "pocao fica no chao";

        // Beber do chão com vida cheia não desperdiça; ferido cura e sai do mundo
        jogador.setHealth(100);
        assert !acoes.beberPocaoDoChao(noChao) : "vida cheia nao bebe do chao";
        assert !noChao.isUsed() && registry.getAll().contains(noChao);
        jogador.setHealth(40);
        assert acoes.beberPocaoDoChao(noChao) : "ferido bebe do chao";
        assert jogador.getHealth() == 70 : "40 + 30 -> 70 HP";
        assert !registry.getAll().contains(noChao) : "pocao bebida sai do mundo";
        System.out.println("  Sem pocao, vida cheia, pocao ja usada, morto e beber do chao: tudo OK.");
        System.out.println("  Mensagens: " + mensagens);
    }

    private static <T extends Item> T noChao(GameRegistry registry, T item, float x, float y, float z) {
        item.setPosition(x, y, z);
        registry.add(item);
        return item;
    }
}
