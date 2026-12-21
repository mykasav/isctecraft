package jogo.shop;

import jogo.gameobject.item.Item;

import java.util.function.Supplier;

/**
 * Representa um artigo disponivel para compra na loja do vendedor aliado,
 * com o respetivo preco em points e fabrica de criacao do item.
 */
public class ShopOffer {

    private final String id;
    private final String name;
    private final String description;
    private final int priceInPoints;
    private final Supplier<Item> itemFactory;

    /**
     * Constroi uma oferta da loja.
     *
     * @param id            identificador unico da oferta (ex.: "espada_reforcada")
     * @param name          nome de apresentacao do item
     * @param description   descricao curta do item
     * @param priceInPoints custo em points (> 0)
     * @param itemFactory   funcao fornecedora que cria o item comprado
     * @throws IllegalArgumentException se algum parametro for invalido
     */
    public ShopOffer(String id, String name, String description,
                     int priceInPoints, Supplier<Item> itemFactory) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O id da oferta da loja nao pode ser vazio.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da oferta da loja nao pode ser vazio.");
        }
        if (priceInPoints <= 0) {
            throw new IllegalArgumentException("O preco em points deve ser positivo: " + priceInPoints);
        }
        if (itemFactory == null) {
            throw new IllegalArgumentException("A fabrica do item da loja nao pode ser nula.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.description = description != null ? description.trim() : "";
        this.priceInPoints = priceInPoints;
        this.itemFactory = itemFactory;
    }

    /** @return identificador unico da oferta */
    public String getId() {
        return id;
    }

    /** @return nome do artigo */
    public String getName() {
        return name;
    }

    /** @return descricao do artigo */
    public String getDescription() {
        return description;
    }

    /** @return preco da oferta em points */
    public int getPriceInPoints() {
        return priceInPoints;
    }

    /**
     * Cria uma nova instancia do item correspondente a esta oferta.
     *
     * @return item comprado
     */
    public Item createItem() {
        Item item = itemFactory.get();
        if (item == null) {
            throw new IllegalStateException("A oferta '" + id + "' produziu um item nulo.");
        }
        return item;
    }

    /**
     * Devolve uma representacao textual da oferta com identificador, nome, preco e descricao.
     *
     * @return resumo textual da oferta da loja
     */
    @Override
    public String toString() {
        String base = "[" + id + "] " + name + " - " + priceInPoints + " points";
        if (!description.isEmpty()) {
            return base + " (" + description + ")";
        }
        return base;
    }
}
