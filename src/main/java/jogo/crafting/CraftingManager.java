package jogo.crafting;

import jogo.gameobject.item.BarricadeItem;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.HunterSpear;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.StoneAxe;
import jogo.gameobject.item.WoodenSword;
import jogo.inventory.Inventory;
import jogo.inventory.InventoryFullException;
import jogo.inventory.ItemNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Gere o livro de receitas e executa o crafting de novos itens a partir
 * dos materiais existentes no {@link Inventory} do jogador.
 * <p>
 * Valida a existencia da receita, a disponibilidade de todos os recursos e o
 * espaco livre no inventario antes de consumir qualquer material (operacao atomica).
 * </p>
 */
public class CraftingManager {

    /** Mapa de receitas indexado por identificador normalizado em minusculas. */
    private final Map<String, Recipe> recipes = new LinkedHashMap<>();

    /**
     * Constroi o gestor de crafting ja populado com as receitas iniciais do jogo.
     */
    public CraftingManager() {
        registerDefaultRecipes();
    }

    private void registerDefaultRecipes() {
        registerRecipe(new Recipe(
                "espada_madeira",
                "Espada de Madeira",
                "Arma corpo a corpo basica (12 dano)",
                List.of(new RecipeIngredient("Madeira", 3)),
                WoodenSword::new
        ));

        registerRecipe(new Recipe(
                "machado_pedra",
                "Machado de Pedra",
                "Arma corpo a corpo resistente (20 dano)",
                List.of(
                        new RecipeIngredient("Madeira", 2),
                        new RecipeIngredient("Pedra", 3)
                ),
                StoneAxe::new
        ));

        registerRecipe(new Recipe(
                "barricada",
                "Barricada de Madeira",
                "Estrutura defensiva para travar inimigos",
                List.of(
                        new RecipeIngredient("Madeira", 2),
                        new RecipeIngredient("Pedra", 2)
                ),
                () -> new BarricadeItem(1)
        ));

        registerRecipe(new Recipe(
                "pocao_vida",
                "Pocao de Vida",
                "Consumivel alquimico que restaura 35 de vida",
                List.of(
                        new RecipeIngredient("Essencia Noturna", 1),
                        new RecipeIngredient("Madeira", 1)
                ),
                () -> new HealthPotion(35)
        ));

        registerRecipe(new Recipe(
                "lanca_cacador",
                "Lanca de Cacador",
                "Arma corpo a corpo avancada feita com drop raro (28 dano)",
                List.of(
                        new RecipeIngredient("Madeira", 2),
                        new RecipeIngredient("Pedra", 2),
                        new RecipeIngredient("Presa de Monstro", 1)
                ),
                HunterSpear::new
        ));
    }

    /**
     * Regista uma nova receita no livro de receitas.
     *
     * @param recipe receita a adicionar (nao pode ser nula)
     * @throws IllegalArgumentException se a receita for nula ou ja existir um id igual
     */
    public void registerRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException("Nao e possivel registar uma receita nula.");
        }
        String key = normalizeId(recipe.getId());
        if (recipes.containsKey(key)) {
            throw new IllegalArgumentException("Ja existe uma receita registada com o id: " + recipe.getId());
        }
        recipes.put(key, recipe);
    }

    /**
     * Devolve a receita correspondente ao identificador fornecido.
     *
     * @param recipeId identificador da receita
     * @return receita encontrada
     * @throws InvalidRecipeException se o identificador for nulo, vazio ou desconhecido
     */
    public Recipe getRecipe(String recipeId) throws InvalidRecipeException {
        if (recipeId == null || recipeId.isBlank()) {
            throw new InvalidRecipeException("O identificador da receita nao pode ser nulo ou vazio.");
        }
        Recipe recipe = recipes.get(normalizeId(recipeId));
        if (recipe == null) {
            throw new InvalidRecipeException("Receita invalida ou desconhecida: '" + recipeId + "'.");
        }
        return recipe;
    }

    /**
     * Devolve todas as receitas registadas pela ordem de registo.
     *
     * @return lista imutavel de receitas disponiveis
     */
    public List<Recipe> getRecipes() {
        return Collections.unmodifiableList(new ArrayList<>(recipes.values()));
    }

    /**
     * Fabrica o item da receita indicada usando os recursos do inventario fornecido.
     * <p>
     * Nenhum recurso e consumido se a receita for invalida, se faltar algum material
     * ou se o inventario nao tiver espaco para o item resultante.
     * </p>
     *
     * @param recipeId  identificador da receita a fabricar
     * @param inventory inventario do jogador
     * @return o novo item fabricado e ja inserido no inventario
     * @throws InvalidRecipeException         se a receita nao existir
     * @throws InsufficientResourcesException se faltarem materiais no inventario
     * @throws InventoryFullException         se o inventario estiver cheio mesmo apos consumir ingredientes
     */
    public Item craft(String recipeId, Inventory inventory)
            throws InvalidRecipeException, InsufficientResourcesException, InventoryFullException {
        if (inventory == null) {
            throw new IllegalArgumentException("O inventario para crafting nao pode ser nulo.");
        }

        Recipe recipe = getRecipe(recipeId);

        // 1. Validar todos os ingredientes antes de consumir qualquer unidade
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            int available = inventory.countItem(ingredient.getItemName());
            if (available < ingredient.getQuantity()) {
                throw new InsufficientResourcesException("Recursos insuficientes para fabricar '"
                        + recipe.getName() + "': precisa de " + ingredient.getQuantity()
                        + "x " + ingredient.getItemName() + ", mas tem apenas " + available + ".");
            }
        }

        // 2. Garantir que havera pelo menos 1 slot livre apos o consumo dos materiais
        int freedSlots = 0;
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            freedSlots += inventory.countSlotsFreed(ingredient.getItemName(), ingredient.getQuantity());
        }
        int freeSlotsAfterConsume = (inventory.getCapacity() - inventory.getSize()) + freedSlots;
        if (freeSlotsAfterConsume < 1) {
            throw new InventoryFullException("Inventario cheio! Liberta pelo menos 1 slot antes de fabricar '"
                    + recipe.getName() + "'.");
        }

        // 3. Consumir ingredientes e adicionar o item produzido
        try {
            for (RecipeIngredient ingredient : recipe.getIngredients()) {
                inventory.consumeItem(ingredient.getItemName(), ingredient.getQuantity());
            }
        } catch (ItemNotFoundException e) {
            throw new IllegalStateException("Falha interna ao consumir recursos validados.", e);
        }

        Item craftedItem = recipe.createResult();
        inventory.addItem(craftedItem);
        return craftedItem;
    }

    private static String normalizeId(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }
}
