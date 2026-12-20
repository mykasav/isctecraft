package jogo.gameobject.character;

import jogo.gameobject.item.Item;
import jogo.inventory.InventoryFullException;
import jogo.shop.InsufficientPointsException;
import jogo.shop.Shop;
import jogo.shop.ShopItemNotFoundException;
import jogo.shop.ShopOffer;

/**
 * NPC aliado vendedor que gere a {@link Shop} do acampamento.
 * <p>
 * Faz uma pequena vigilia junto a sua banca durante o jogo ({@link #updateAI(float)}),
 * apresenta o catalogo de artigos quando o jogador interage com a tecla E ({@link #onInteract()})
 * e processa trocas por points atraves de {@link #sellTo(Player, String)}.
 * </p>
 */
public class VendorNpc extends AllyNpc {

    private static final float PATROL_SPEED = 0.6f;
    private static final float PATROL_RADIUS = 1.0f;

    /** Loja associada a este vendedor. */
    private final Shop shop;

    /** Posicao inicial em X usada como centro da vigilia do vendedor. */
    private float originX;

    /** Direcao atual do movimento de vigilia (1 = direita, -1 = esquerda). */
    private int direction = 1;

    /**
     * Constroi um vendedor aliado com uma loja padrao.
     */
    public VendorNpc() {
        this("Vendedor", new Shop());
    }

    /**
     * Constroi um vendedor aliado com nome e loja especificos.
     *
     * @param name nome do vendedor
     * @param shop loja associada ao vendedor (nao pode ser nula)
     */
    public VendorNpc(String name, Shop shop) {
        super(name, "Comerciante", "Bem-vindo! Tenho equipamento superior em troca de points.");
        if (shop == null) {
            throw new IllegalArgumentException("A loja do vendedor nao pode ser nula.");
        }
        this.shop = shop;
    }

    /**
     * Devolve a loja gerida por este vendedor.
     *
     * @return instancia da {@link Shop}
     */
    public Shop getShop() {
        return shop;
    }

    /**
     * Define a posicao do vendedor e atualiza o ponto de referencia ({@code originX})
     * usado para a sua ronda junto a banca.
     *
     * @param x coordenada X
     * @param y coordenada Y
     * @param z coordenada Z
     */
    @Override
    public void setPosition(float x, float y, float z) {
        super.setPosition(x, y, z);
        this.originX = x;
    }

    /**
     * Atualiza o comportamento do vendedor: ronda calmamente junto ao seu posto.
     *
     * @param tpf segundos desde o ultimo frame
     */
    @Override
    protected void updateAI(float tpf) {
        if (tpf <= 0f) {
            return;
        }
        float nextX = position.x + direction * PATROL_SPEED * tpf;
        if (Math.abs(nextX - originX) > PATROL_RADIUS) {
            direction = -direction;
            nextX = position.x + direction * PATROL_SPEED * tpf;
        }
        position.x = nextX;
    }

    /**
     * Apresenta a saudacao do vendedor e lista os artigos disponiveis na loja (tecla E).
     */
    @Override
    public void onInteract() {
        super.onInteract();
        System.out.println("=== LOJA DO " + getName().toUpperCase() + " (Catalogo em Points) ===");
        for (ShopOffer offer : shop.getOffers()) {
            System.out.println("  " + offer);
        }
    }

    /**
     * Vende um artigo da loja ao jogador em troca de points do seu saldo.
     *
     * @param player  jogador comprador
     * @param offerId identificador do artigo na loja
     * @return o item entregue ao inventario do jogador
     * @throws ShopItemNotFoundException   se o artigo nao existir no catalogo
     * @throws InsufficientPointsException se o jogador nao tiver saldo de points suficiente
     * @throws InventoryFullException      se o inventario do jogador estiver cheio
     */
    public Item sellTo(Player player, String offerId)
            throws ShopItemNotFoundException, InsufficientPointsException, InventoryFullException {
        return shop.buy(offerId, player);
    }
}
