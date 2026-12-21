package jogo.loot;

import jogo.crafting.CraftingManager;
import jogo.crafting.InsufficientResourcesException;
import jogo.crafting.Recipe;
import jogo.gameobject.Interactable;
import jogo.gameobject.character.AllyNpc;
import jogo.gameobject.character.HealerNpc;
import jogo.gameobject.character.Player;
import jogo.gameobject.character.VendorNpc;
import jogo.gameobject.item.HunterSpear;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.MonsterFangItem;
import jogo.gameobject.item.NightEssenceItem;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.inventory.Inventory;
import jogo.persistence.SaveData;
import jogo.persistence.SaveManager;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Demonstracao e verificacao das entregas da Semana 4:
 * <ul>
 *   <li>Livro de receitas expandido para >= 4 receitas (5 receitas, incluindo drops raros);</li>
 *   <li>Tabela de loot ponderada por {@link Rarity} ({@link LootTable});</li>
 *   <li>Segundo aliado ({@link HealerNpc}) com comportamento distinto e polimorfismo
 *       sobre {@link AllyNpc} e {@link Interactable};</li>
 *   <li>Compatibilidade dos novos itens com {@link SaveManager}.</li>
 * </ul>
 * Executar com {@code -ea} para ativar todas as assercoes.
 */
public class LootCraftingAllyDemo {

    /**
     * Executa a demonstracao das receitas expandidas, da tabela de loot por raridade,
     * do segundo aliado ({@link HealerNpc}) e da integracao com o {@link SaveManager}.
     *
     * @param args argumentos da linha de comandos (nao utilizados)
     * @throws Exception se ocorrer algum erro inesperado durante os testes
     */
    public static void main(String[] args) throws Exception {
        System.out.println("=== TESTE SEMANA 4: >= 4 RECEITAS, LOOT RARO E 2.o ALIADO ===");

        // 1. Verificar >= 4 receitas no CraftingManager
        CraftingManager crafting = new CraftingManager();
        List<Recipe> receitas = crafting.getRecipes();
        System.out.println("\n--- 1. Livro de Receitas (" + receitas.size() + " receitas) ---");
        for (Recipe r : receitas) {
            System.out.println("  " + r);
        }
        assert receitas.size() >= 4 : "Devem existir pelo menos 4 receitas";

        // 2. Testar tabela de loot por raridade
        System.out.println("\n--- 2. Tabela de Loot por Raridade ---");
        LootTable lootTable = new LootTable(new Random(42L));
        for (Rarity r : Rarity.values()) {
            System.out.printf("  Raridade %-7s -> %.0f%% dos drops%n",
                    r.getDisplayName(), lootTable.getRarityShare(r) * 100.0);
        }

        Map<Rarity, Integer> contagem = new EnumMap<>(Rarity.class);
        for (Rarity r : Rarity.values()) {
            contagem.put(r, 0);
        }
        int totalRolls = 1000;
        for (int i = 0; i < totalRolls; i++) {
            LootResult res = lootTable.rollGuaranteed();
            contagem.put(res.getRarity(), contagem.get(res.getRarity()) + 1);
        }
        System.out.println("Distribuicao em " + totalRolls + " drops:");
        for (Rarity r : Rarity.values()) {
            System.out.println("  " + r.getDisplayName() + ": " + contagem.get(r));
            assert contagem.get(r) > 0 : "Todas as raridades deviam sair em 1000 rolls: " + r;
        }
        assert contagem.get(Rarity.COMUM) > contagem.get(Rarity.RARO)
                && contagem.get(Rarity.RARO) > contagem.get(Rarity.EPICO)
                : "Drops comuns devem ser mais frequentes do que raros e epicos";

        // 3. Testar crafting com drops raros e excecao quando falta drop raro
        System.out.println("\n--- 3. Crafting com Drops Raros ---");
        Player jogador = new Player();
        Inventory inv = jogador.getInventory();
        inv.addItem(new WoodItem(5));
        inv.addItem(new StoneItem(4));

        try {
            crafting.craft("lanca_cacador", inv);
            throw new AssertionError("Devia falhar sem Presa de Monstro!");
        } catch (InsufficientResourcesException e) {
            System.out.println("SUCESSO (sem drop raro): " + e.getMessage());
            assert inv.countItem("Madeira") == 5 : "Madeira deve ficar intacta";
        }

        inv.addItem(new MonsterFangItem(1));
        inv.addItem(new NightEssenceItem(1));

        Item lanca = crafting.craft("lanca_cacador", inv);
        Item pocao = crafting.craft("pocao_vida", inv);
        System.out.println("Fabricado com drop raro: " + lanca);
        System.out.println("Fabricado com drop raro: " + pocao);
        assert lanca instanceof HunterSpear : "Devia produzir HunterSpear";
        assert inv.countItem("Presa de Monstro") == 0 : "Presa devia ter sido consumida";
        assert inv.countItem("Essencia Noturna") == 0 : "Essencia devia ter sido consumida";

        // 4. Testar polimorfismo dos 2 aliados (VendorNpc + HealerNpc)
        System.out.println("\n--- 4. Polimorfismo dos 2 Aliados ---");
        VendorNpc vendedor = new VendorNpc();
        vendedor.setPosition(0f, 0f, 0f);

        jogador.setPosition(10f, 0f, 0f);
        jogador.setHealth(50); // ferido

        HealerNpc curandeiro = new HealerNpc(jogador);
        curandeiro.setPosition(0f, 0f, 0f);

        List<AllyNpc> aliados = List.of(vendedor, curandeiro);
        for (AllyNpc aliado : aliados) {
            aliado.update(1.0f); // polimorfismo: VendorNpc patrulha, HealerNpc segue o jogador
        }
        assert curandeiro.getState() == HealerNpc.State.FOLLOWING : "Curandeiro devia seguir jogador distante";
        assert curandeiro.getPosition().x > 0f : "Curandeiro devia aproximar-se no eixo X";

        // Aproxima curandeiro do jogador para curar
        curandeiro.setPosition(9f, 0f, 0f);
        curandeiro.update(0.1f);
        assert jogador.getHealth() == 75 : "Curandeiro devia curar +25 HP (50 -> 75)";
        assert curandeiro.getState() == HealerNpc.State.HEALING : "Estado devia passar a HEALING";

        // Em cooldown nao cura logo de seguida
        int vidaAntes = jogador.getHealth();
        curandeiro.onInteract();
        assert jogador.getHealth() == vidaAntes : "Nao devia curar durante cooldown";

        // Passa o cooldown e interage polimorficamente via Interactable
        curandeiro.update(HealerNpc.DEFAULT_COOLDOWN);
        List<Interactable> interativos = List.of(vendedor, curandeiro);
        for (Interactable obj : interativos) {
            obj.onInteract();
        }
        assert jogador.getHealth() == 100 : "Apos cooldown, onInteract devia curar ate 100 HP";

        // 5. Compatibilidade com Save/Load (novos itens)
        System.out.println("\n--- 5. Compatibilidade com Save/Load ---");
        inv.addItem(new MonsterFangItem(2));
        inv.addItem(new NightEssenceItem(1));
        SaveManager saveManager = new SaveManager("saves/demo_week4.txt");
        saveManager.guardarJogo(jogador, 999L, 4, "DIA", 12.5f);
        SaveData data = saveManager.carregarDados();
        Player carregado = new Player();
        saveManager.aplicarAoJogador(carregado, data);
        assert carregado.getInventory().countItem("Presa de Monstro") == 2 : "Drop raro deve persistir";
        assert carregado.getInventory().countItem("Essencia Noturna") == 1 : "Essencia deve persistir";
        System.out.println("Save/Load validado com os novos itens e drops!");

        System.out.println("\n=== TODOS OS TESTES DA SEMANA 4 PASSARAM COM SUCESSO! ===");
    }
}
