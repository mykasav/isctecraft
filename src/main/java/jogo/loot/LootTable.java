package jogo.loot;

import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.MonsterFangItem;
import jogo.gameobject.item.NightEssenceItem;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Tabela de loot ponderada por pesos e niveis de {@link Rarity}.
 * <p>
 * Permite sortear drops raros ao derrotar inimigos durante as waves noturnas,
 * suportando uma probabilidade base de drop e selecao ponderada entre entradas
 * comuns, incomuns, raras e epicas.
 * </p>
 */
public class LootTable {

    /** Probabilidade base por omissao (70%) de um inimigo derrotado largar loot. */
    public static final double DEFAULT_DROP_CHANCE = 0.70;

    private final List<LootEntry> entries = new ArrayList<>();
    private final Random random;
    private final double baseDropChance;
    private int totalWeight = 0;

    /**
     * Constroi a tabela de loot padrao dos inimigos com probabilidade base de 70%.
     */
    public LootTable() {
        this(DEFAULT_DROP_CHANCE, new Random(), true);
    }

    /**
     * Constroi a tabela de loot padrao usando o gerador {@link Random} indicado.
     *
     * @param random gerador aleatorio (util para determinismo ou testes)
     */
    public LootTable(Random random) {
        this(DEFAULT_DROP_CHANCE, random, true);
    }

    /**
     * Constroi uma tabela de loot configuravel.
     *
     * @param baseDropChance   probabilidade de cair um drop entre 0.0 e 1.0
     * @param random           gerador aleatorio a utilizar
     * @param populateDefaults true para carregar as entradas padrao dos inimigos
     * @throws IllegalArgumentException se a probabilidade estiver fora de [0, 1] ou random for nulo
     */
    public LootTable(double baseDropChance, Random random, boolean populateDefaults) {
        if (baseDropChance < 0.0 || baseDropChance > 1.0 || Double.isNaN(baseDropChance)) {
            throw new IllegalArgumentException("A probabilidade de drop tem de estar entre 0.0 e 1.0: " + baseDropChance);
        }
        if (random == null) {
            throw new IllegalArgumentException("O gerador Random nao pode ser nulo.");
        }
        this.baseDropChance = baseDropChance;
        this.random = random;
        if (populateDefaults) {
            registerDefaultEntries();
        }
    }

    private void registerDefaultEntries() {
        // Soma dos pesos = 100 (Comum 50%, Incomum 28%, Raro 16%, Epico 6%)
        registerEntry(new LootEntry(
                "drop_madeira", "Madeira", Rarity.COMUM, 30, 1, 2,
                WoodItem::new
        ));
        registerEntry(new LootEntry(
                "drop_pedra", "Pedra", Rarity.COMUM, 20, 1, 2,
                StoneItem::new
        ));
        registerEntry(new LootEntry(
                "drop_presa", "Presa de Monstro", Rarity.INCOMUM, 28, 1, 1,
                MonsterFangItem::new
        ));
        registerEntry(new LootEntry(
                "drop_essencia", "Essencia Noturna", Rarity.RARO, 16, 1, 1,
                NightEssenceItem::new
        ));
        registerEntry(new LootEntry(
                "drop_pocao", "Pocao de Vida", Rarity.EPICO, 6, 1, 1,
                qty -> new HealthPotion(40)
        ));
    }

    /**
     * Adiciona uma nova entrada ponderada a tabela de loot.
     *
     * @param entry entrada a registar (nao pode ser nula)
     * @throws IllegalArgumentException se a entrada for nula ou ja existir id repetido
     */
    public void registerEntry(LootEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Nao e possivel registar uma entrada de loot nula.");
        }
        for (LootEntry existing : entries) {
            if (existing.getId().equalsIgnoreCase(entry.getId())) {
                throw new IllegalArgumentException("Ja existe uma entrada de loot com o id: " + entry.getId());
            }
        }
        entries.add(entry);
        totalWeight += entry.getWeight();
    }

    /**
     * Tenta sortear um drop respeitando {@link #getBaseDropChance()}.
     *
     * @return resultado com o item e raridade sorteados, ou vazio se nao cair drop
     */
    public Optional<LootResult> rollDrop() {
        if (entries.isEmpty() || baseDropChance <= 0.0) {
            return Optional.empty();
        }
        if (random.nextDouble() >= baseDropChance) {
            return Optional.empty();
        }
        return Optional.of(rollGuaranteed());
    }

    /**
     * Atalho que devolve apenas o {@link Item} sorteado quando cai um drop.
     *
     * @return item sorteado ou vazio
     */
    public Optional<Item> rollItem() {
        return rollDrop().map(LootResult::getItem);
    }

    /**
     * Sorteia garantidamente uma entrada da tabela proporcionalmente aos respetivos pesos.
     *
     * @return resultado com o item gerado e a entrada correspondente
     * @throws IllegalStateException se a tabela nao tiver entradas registadas
     */
    public LootResult rollGuaranteed() {
        if (entries.isEmpty() || totalWeight <= 0) {
            throw new IllegalStateException("A tabela de loot esta vazia.");
        }
        int roll = random.nextInt(totalWeight);
        int cumulative = 0;
        for (LootEntry entry : entries) {
            cumulative += entry.getWeight();
            if (roll < cumulative) {
                return new LootResult(entry, entry.createItem(random));
            }
        }
        LootEntry last = entries.get(entries.size() - 1);
        return new LootResult(last, last.createItem(random));
    }

    /** @return lista imutavel das entradas configuradas na tabela */
    public List<LootEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /**
     * Filtra as entradas da tabela pelo nivel de raridade pedido.
     *
     * @param rarity raridade pretendida
     * @return lista imutavel das entradas dessa raridade
     */
    public List<LootEntry> getEntriesByRarity(Rarity rarity) {
        if (rarity == null) {
            return List.of();
        }
        List<LootEntry> filtered = new ArrayList<>();
        for (LootEntry entry : entries) {
            if (entry.getRarity() == rarity) {
                filtered.add(entry);
            }
        }
        return Collections.unmodifiableList(filtered);
    }

    /** @return probabilidade base de ocorrer um drop (0.0 a 1.0) */
    public double getBaseDropChance() {
        return baseDropChance;
    }

    /** @return soma dos pesos de todas as entradas da tabela */
    public int getTotalWeight() {
        return totalWeight;
    }

    /**
     * Calcula a probabilidade condicional (0.0 a 1.0) de sair uma entrada especifica
     * quando ocorre um drop.
     *
     * @param entry entrada a consultar
     * @return fracao do peso da entrada face ao peso total
     */
    public double getDropShare(LootEntry entry) {
        if (entry == null || totalWeight <= 0) {
            return 0.0;
        }
        return (double) entry.getWeight() / totalWeight;
    }

    /**
     * Calcula a probabilidade condicional (0.0 a 1.0) de um drop pertencer a uma dada raridade.
     *
     * @param rarity raridade a consultar
     * @return fracao do peso dessa raridade face ao peso total
     */
    public double getRarityShare(Rarity rarity) {
        if (rarity == null || totalWeight <= 0) {
            return 0.0;
        }
        int rarityWeight = 0;
        for (LootEntry entry : getEntriesByRarity(rarity)) {
            rarityWeight += entry.getWeight();
        }
        return (double) rarityWeight / totalWeight;
    }
}
