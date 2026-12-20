package jogo.crafting;

import jogo.gameobject.Interactable;
import jogo.gameobject.character.AllyNpc;
import jogo.gameobject.character.Player;
import jogo.gameobject.character.VendorNpc;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.inventory.Inventory;
import jogo.inventory.InventoryFullException;
import jogo.shop.InsufficientPointsException;
import jogo.shop.ShopItemNotFoundException;

/**
 * Classe de demonstracao e teste dos sistemas de Crafting e Shop (Semana 3).
 * <p>Valida:</p>
 * <ul>
 *   <li>Crafting de multiplas receitas (>= 2) e consumo correto de recursos;</li>
 *   <li>Tratamento de excecoes ({@link InvalidRecipeException},
 *       {@link InsufficientResourcesException}, {@link InventoryFullException});</li>
 *   <li>Vendedor aliado ({@link VendorNpc}) com polimorfismo ({@link AllyNpc},
 *       {@link Interactable});</li>
 *   <li>Compras na loja usando saldo de points separado da pontuacao total e
 *       tratamento de {@link InsufficientPointsException} e
 *       {@link ShopItemNotFoundException}.</li>
 * </ul>
 */
public class CraftingShopDemo {

    /**
     * Executa os cenarios de demonstracao e teste do crafting, do vendedor aliado e da loja.
     *
     * @param args argumentos da linha de comandos (nao utilizados)
     */
    public static void main(String[] args) {
        System.out.println("=== TESTE DE CRAFTING E SHOP (IscteCraft - Semana 3) ===");

        Player player = new Player();
        Inventory inv = player.getInventory();
        CraftingManager crafting = new CraftingManager();
        VendorNpc vendedor = new VendorNpc();

        System.out.println("\n--- 1. Receitas Disponiveis ---");
        for (Recipe r : crafting.getRecipes()) {
            System.out.println("  " + r);
        }

        // Dar recursos iniciais ao jogador (inclui pilhas separadas para testar consumo multi-slot)
        try {
            inv.addItem(new WoodItem(4));
            inv.addItem(new WoodItem(3)); // total: 7 Madeira em 2 slots
            inv.addItem(new StoneItem(5));
        } catch (InventoryFullException e) {
            throw new AssertionError("Inventario nao devia estar cheio no setup", e);
        }

        System.out.println("\n--- 2. Crafting Bem-Sucedido (>= 2 receitas) ---");
        try {
            Item espada = crafting.craft("espada_madeira", inv); // gasta 3 Madeira -> sobra 4 Madeira
            System.out.println("Fabricado: " + espada);

            Item machado = crafting.craft("machado_pedra", inv); // gasta 2 Madeira + 3 Pedra -> sobra 2 Madeira, 2 Pedra
            System.out.println("Fabricado: " + machado);

            Item barricada = crafting.craft("barricada", inv);   // gasta 2 Madeira + 2 Pedra -> sobra 0 Madeira, 0 Pedra
            System.out.println("Fabricado: " + barricada);

            if (inv.countItem("Madeira") != 0 || inv.countItem("Pedra") != 0) {
                throw new AssertionError("Recursos restantes incorretos apos crafting!");
            }
        } catch (Exception e) {
            throw new AssertionError("Erro inesperado no crafting valido", e);
        }

        System.out.println("\nEstado do inventario apos 3 receitas:");
        System.out.println(inv);

        System.out.println("\n--- 3. Excecao: Receita Invalida ---");
        try {
            crafting.craft("espada_diamante", inv);
            throw new AssertionError("Devia ter lancado InvalidRecipeException!");
        } catch (InvalidRecipeException e) {
            System.out.println("SUCESSO: Excecao apanhada -> " + e.getMessage());
        } catch (Exception e) {
            throw new AssertionError("Tipo de excecao inesperado", e);
        }

        System.out.println("\n--- 4. Excecao: Recursos Insuficientes (Atomicidade) ---");
        try {
            inv.addItem(new WoodItem(2)); // tem 2 Madeira, mas 0 Pedra
            crafting.craft("machado_pedra", inv);
            throw new AssertionError("Devia ter lancado InsufficientResourcesException!");
        } catch (InsufficientResourcesException e) {
            System.out.println("SUCESSO: Excecao apanhada -> " + e.getMessage());
            if (inv.countItem("Madeira") != 2) {
                throw new AssertionError("Nao devia ter gasto madeira quando falhou a pedra!");
            }
            System.out.println("Confirmado: madeira intacta (" + inv.countItem("Madeira") + " unidades).");
        } catch (Exception e) {
            throw new AssertionError("Tipo de excecao inesperado", e);
        }

        System.out.println("\n--- 5. Polimorfismo do Aliado e Interacao com o Vendedor ---");
        vendedor.setPosition(10f, 5f, 10f);
        AllyNpc aliadoRef = vendedor;
        aliadoRef.update(0.5f); // chama updateAI(0.5f) polimorficamente
        System.out.println("Posicao do vendedor apos updateAI: " + aliadoRef.getPosition().x);

        Interactable interacaoVendedor = vendedor;
        interacaoVendedor.onInteract();

        System.out.println("\n--- 6. Economia de Points e Compras na Shop ---");
        player.addPoints(150);
        System.out.println("Points ganhos! TotalScore=" + player.getTotalScore()
                + ", Saldo=" + player.getPointsBalance());

        try {
            Item comprada = vendedor.sellTo(player, "espada_reforcada"); // custa 100 points
            System.out.println("Comprado na loja: " + comprada);
            System.out.println("Apos compra -> TotalScore=" + player.getTotalScore()
                    + " (inalterado), Saldo=" + player.getPointsBalance());

            if (player.getTotalScore() != 150 || player.getPointsBalance() != 50) {
                throw new AssertionError("Separacao entre pontuacao total e saldo falhou!");
            }
        } catch (Exception e) {
            throw new AssertionError("Erro inesperado na compra valida", e);
        }

        System.out.println("\n--- 7. Excecao: Points Insuficientes ---");
        try {
            vendedor.sellTo(player, "espada_reforcada"); // custa 100, saldo = 50
            throw new AssertionError("Devia ter lancado InsufficientPointsException!");
        } catch (InsufficientPointsException e) {
            System.out.println("SUCESSO: Excecao apanhada -> " + e.getMessage());
        } catch (Exception e) {
            throw new AssertionError("Tipo de excecao inesperado", e);
        }

        System.out.println("\n--- 8. Excecao: Artigo Inexistente na Shop ---");
        try {
            vendedor.sellTo(player, "arco_laser");
            throw new AssertionError("Devia ter lancado ShopItemNotFoundException!");
        } catch (ShopItemNotFoundException e) {
            System.out.println("SUCESSO: Excecao apanhada -> " + e.getMessage());
        } catch (Exception e) {
            throw new AssertionError("Tipo de excecao inesperado", e);
        }

        System.out.println("\n--- 9. Excecao: Inventario Cheio no Crafting e na Shop ---");
        try {
            while (!inv.isFull()) {
                inv.addItem(new HealthPotion(25));
            }
            System.out.println("Inventario enchido (" + inv.getSize() + "/" + inv.getCapacity() + ").");
            try {
                // Inventario cheio (8/8), tem 2 Madeira mas precisa de 3 para espada_madeira -> falta recurso primeiro;
                // com 1 Madeira extra no lugar de uma pocao nao caberia, mas vamos testar com inventario cheio de 1 slot com 5 Madeira
                Inventory invCheio = new Inventory(6);
                invCheio.addItem(new WoodItem(5)); // 5 Madeira -> gasta 3, sobram 2 (slot NAO fica livre)
                for (int i = 0; i < 5; i++) {
                    invCheio.addItem(new HealthPotion(25));
                }
                crafting.craft("espada_madeira", invCheio);
                throw new AssertionError("Devia ter lancado InventoryFullException no crafting!");
            } catch (InventoryFullException e) {
                System.out.println("SUCESSO (Crafting): Excecao apanhada -> " + e.getMessage());
            }

            try {
                // Inventario cheio (8/8), saldo suficiente (50 >= 30):
                vendedor.sellTo(player, "pocao_vida");
                throw new AssertionError("Devia ter lancado InventoryFullException na shop!");
            } catch (InventoryFullException e) {
                System.out.println("SUCESSO (Shop): Excecao apanhada -> " + e.getMessage());
                if (player.getPointsBalance() != 50) {
                    throw new AssertionError("Nao devia debitar points quando o inventario esta cheio!");
                }
            }
        } catch (Exception e) {
            throw new AssertionError("Erro inesperado ao testar inventario cheio", e);
        }

        System.out.println("\n=== TODOS OS TESTES DA SEMANA 3 PASSARAM COM SUCESSO! ===");
    }
}
