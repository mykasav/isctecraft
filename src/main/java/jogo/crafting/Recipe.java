package jogo.crafting;

import jogo.gameobject.item.Item;
import jogo.inventory.Inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Representa uma receita de crafting composta por um identificador unico,
 * uma lista de ingredientes e uma fabrica que produz o item resultante.
 */
public class Recipe {

    private final String id;
    private final String name;
    private final String description;
    private final List<RecipeIngredient> ingredients;
    private final Supplier<Item> resultFactory;

    /**
     * Constroi uma nova receita de crafting.
     *
     * @param id            identificador curto da receita (ex.: "espada_madeira")
     * @param name          nome legivel do item produzido
     * @param description   descricao curta do efeito ou utilidade do item
     * @param ingredients   lista nao vazia de ingredientes necessarios (sem nomes duplicados)
     * @param resultFactory funcao fornecedora que cria uma nova instancia do item resultante
     * @throws IllegalArgumentException se algum parametro obrigatorio for invalido
     */
    public Recipe(String id, String name, String description,
                  List<RecipeIngredient> ingredients, Supplier<Item> resultFactory) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O id da receita nao pode ser vazio.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da receita nao pode ser vazio.");
        }
        if (ingredients == null || ingredients.isEmpty()) {
            throw new IllegalArgumentException("A receita tem de exigir pelo menos um ingrediente.");
        }
        if (resultFactory == null) {
            throw new IllegalArgumentException("A fabrica do resultado nao pode ser nula.");
        }

        Set<String> seenNames = new HashSet<>();
        for (RecipeIngredient ingredient : ingredients) {
            if (ingredient == null) {
                throw new IllegalArgumentException("A receita contem um ingrediente nulo.");
            }
            String normalized = ingredient.getItemName().toLowerCase(Locale.ROOT);
            if (!seenNames.add(normalized)) {
                throw new IllegalArgumentException("Ingrediente duplicado na receita: " + ingredient.getItemName());
            }
        }

        this.id = id.trim();
        this.name = name.trim();
        this.description = description != null ? description.trim() : "";
        this.ingredients = Collections.unmodifiableList(new ArrayList<>(ingredients));
        this.resultFactory = resultFactory;
    }

    /** @return identificador unico da receita */
    public String getId() {
        return id;
    }

    /** @return nome do item produzido */
    public String getName() {
        return name;
    }

    /** @return descricao da receita */
    public String getDescription() {
        return description;
    }

    /** @return lista imutavel dos ingredientes exigidos */
    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    /**
     * Verifica se o inventario indicado possui todos os ingredientes necessarios.
     *
     * @param inventory inventario a validar
     * @return true se todos os ingredientes existirem em quantidade suficiente
     */
    public boolean canCraft(Inventory inventory) {
        if (inventory == null) {
            return false;
        }
        for (RecipeIngredient ingredient : ingredients) {
            if (!inventory.hasItem(ingredient.getItemName(), ingredient.getQuantity())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Cria uma nova instancia do item produzido por esta receita.
     *
     * @return novo item fabricado
     */
    public Item createResult() {
        Item item = resultFactory.get();
        if (item == null) {
            throw new IllegalStateException("A receita '" + id + "' produziu um item nulo.");
        }
        return item;
    }

    /**
     * Devolve uma representacao textual legivel da receita, com identificador,
     * ingredientes necessarios e descricao opcional.
     *
     * @return resumo textual da receita
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(id).append("] ").append(name).append(" <- ");
        for (int i = 0; i < ingredients.size(); i++) {
            if (i > 0) {
                sb.append(" + ");
            }
            sb.append(ingredients.get(i));
        }
        if (!description.isEmpty()) {
            sb.append(" (").append(description).append(")");
        }
        return sb.toString();
    }
}
