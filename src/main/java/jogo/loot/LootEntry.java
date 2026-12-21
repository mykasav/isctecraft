package jogo.loot;

import jogo.gameobject.item.Item;

import java.util.Random;
import java.util.function.IntFunction;

/**
 * Entrada individual numa tabela de loot ({@link LootTable}), associando um item
 * a sua {@link Rarity}, peso relativo de sorteio e intervalo de quantidades.
 */
public class LootEntry {

    private final String id;
    private final String itemName;
    private final Rarity rarity;
    private final int weight;
    private final int minQuantity;
    private final int maxQuantity;
    private final IntFunction<Item> itemFactory;

    /**
     * Constroi uma entrada de loot com intervalo de quantidades.
     *
     * @param id          identificador unico da entrada
     * @param itemName    nome legivel do item sorteado
     * @param rarity      nivel de raridade do drop
     * @param weight      peso relativo na tabela (> 0)
     * @param minQuantity quantidade minima gerada (>= 1)
     * @param maxQuantity quantidade maxima gerada (>= minQuantity)
     * @param itemFactory fabrica que cria o item recebendo a quantidade sorteada
     * @throws IllegalArgumentException se algum parametro for invalido
     */
    public LootEntry(String id, String itemName, Rarity rarity, int weight,
                     int minQuantity, int maxQuantity, IntFunction<Item> itemFactory) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O id da entrada de loot nao pode ser vazio.");
        }
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("O nome do item de loot nao pode ser vazio.");
        }
        if (rarity == null) {
            throw new IllegalArgumentException("A raridade nao pode ser nula.");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("O peso da entrada tem de ser positivo: " + weight);
        }
        if (minQuantity < 1 || maxQuantity < minQuantity) {
            throw new IllegalArgumentException("Intervalo de quantidades invalido: "
                    + minQuantity + ".." + maxQuantity);
        }
        if (itemFactory == null) {
            throw new IllegalArgumentException("A fabrica do item nao pode ser nula.");
        }

        this.id = id.trim();
        this.itemName = itemName.trim();
        this.rarity = rarity;
        this.weight = weight;
        this.minQuantity = minQuantity;
        this.maxQuantity = maxQuantity;
        this.itemFactory = itemFactory;
    }

    /** @return identificador da entrada */
    public String getId() {
        return id;
    }

    /** @return nome do item desta entrada */
    public String getItemName() {
        return itemName;
    }

    /** @return raridade do drop */
    public Rarity getRarity() {
        return rarity;
    }

    /** @return peso relativo na tabela de sorteio */
    public int getWeight() {
        return weight;
    }

    /** @return quantidade minima possivel */
    public int getMinQuantity() {
        return minQuantity;
    }

    /** @return quantidade maxima possivel */
    public int getMaxQuantity() {
        return maxQuantity;
    }

    /**
     * Cria uma nova instancia do item sorteado com quantidade aleatoria no intervalo definido.
     *
     * @param random gerador aleatorio a utilizar
     * @return instancia do item gerado
     */
    public Item createItem(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador Random nao pode ser nulo.");
        }
        int quantity = minQuantity == maxQuantity
                ? minQuantity
                : minQuantity + random.nextInt(maxQuantity - minQuantity + 1);
        Item item = itemFactory.apply(quantity);
        if (item == null) {
            throw new IllegalStateException("A entrada de loot '" + id + "' produziu um item nulo.");
        }
        return item;
    }

    /**
     * Devolve uma representacao textual da entrada de loot com raridade, item,
     * intervalo de quantidades e peso relativo.
     *
     * @return resumo textual da entrada de loot
     */
    @Override
    public String toString() {
        String qty = minQuantity == maxQuantity
                ? String.valueOf(minQuantity)
                : minQuantity + "-" + maxQuantity;
        return "[" + rarity + "] " + itemName + " (qtd: " + qty + ", peso: " + weight + ")";
    }
}
