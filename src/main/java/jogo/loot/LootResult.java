package jogo.loot;

import jogo.gameobject.item.Item;

/**
 * Resultado de um sorteio bem-sucedido na {@link LootTable}, agrupando o item
 * gerado e a entrada/raridade que o originou.
 */
public class LootResult {

    private final LootEntry entry;
    private final Item item;

    /**
     * Constroi um resultado de drop.
     *
     * @param entry entrada sorteada da tabela
     * @param item  instancia concreta do item gerado
     */
    public LootResult(LootEntry entry, Item item) {
        if (entry == null || item == null) {
            throw new IllegalArgumentException("Entrada e item do resultado nao podem ser nulos.");
        }
        this.entry = entry;
        this.item = item;
    }

    /** @return entrada da tabela que gerou o drop */
    public LootEntry getEntry() {
        return entry;
    }

    /** @return raridade do drop sorteado */
    public Rarity getRarity() {
        return entry.getRarity();
    }

    /** @return item gerado pronto a ser recolhido ou registado no mundo */
    public Item getItem() {
        return item;
    }
}
