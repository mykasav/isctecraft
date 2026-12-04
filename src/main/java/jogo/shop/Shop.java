package jogo.shop;

import jogo.gameobject.character.Player;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.ReinforcedSword;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.inventory.InventoryFullException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Loja do vendedor aliado onde o jogador pode trocar points do seu saldo
 * por equipamento superior, consumiveis e pacotes de recursos.
 * <p>
 * As compras debitam apenas o saldo ({@link Player#getPointsBalance()}),
 * mantendo intacta a pontuacao total acumulada para o highscore.
 * </p>
 */
public class Shop {

    /** Catalogo de ofertas indexado por identificador normalizado em minusculas. */
    private final Map<String, ShopOffer> offers = new LinkedHashMap<>();

    /**
     * Constroi uma loja ja populada com o catalogo inicial do jogo.
     */
    public Shop() {
        registerDefaultOffers();
    }

    private void registerDefaultOffers() {
        registerOffer(new ShopOffer(
                "pocao_vida",
                "Pocao de Vida (50 HP)",
                "Restaura 50 pontos de vida durante ou apos uma wave",
                30,
                () -> new HealthPotion(50)
        ));

        registerOffer(new ShopOffer(
                "espada_reforcada",
                "Espada Reforcada",
                "Arma corpo a corpo superior nao craftavel (35 dano)",
                100,
                ReinforcedSword::new
        ));

        registerOffer(new ShopOffer(
                "pack_madeira",
                "Pacote de Madeira (x5)",
                "5 unidades de madeira para defesas de emergencia",
                20,
                () -> new WoodItem(5)
        ));

        registerOffer(new ShopOffer(
                "pack_pedra",
                "Pacote de Pedra (x5)",
                "5 unidades de pedra para reforcar barreiras",
                25,
                () -> new StoneItem(5)
        ));
    }

    /**
     * Regista uma nova oferta no catalogo da loja.
     *
     * @param offer oferta a adicionar (nao pode ser nula)
     * @throws IllegalArgumentException se a oferta for nula ou o id ja existir
     */
    public void registerOffer(ShopOffer offer) {
        if (offer == null) {
            throw new IllegalArgumentException("Nao e possivel registar uma oferta nula na loja.");
        }
        String key = normalizeId(offer.getId());
        if (offers.containsKey(key)) {
            throw new IllegalArgumentException("Ja existe uma oferta na loja com o id: " + offer.getId());
        }
        offers.put(key, offer);
    }

    /**
     * Consulta uma oferta pelo seu identificador.
     *
     * @param offerId identificador da oferta
     * @return oferta correspondente
     * @throws ShopItemNotFoundException se o identificador for nulo, vazio ou nao existir no catalogo
     */
    public ShopOffer getOffer(String offerId) throws ShopItemNotFoundException {
        if (offerId == null || offerId.isBlank()) {
            throw new ShopItemNotFoundException("O identificador do artigo da loja nao pode ser vazio.");
        }
        ShopOffer offer = offers.get(normalizeId(offerId));
        if (offer == null) {
            throw new ShopItemNotFoundException("Artigo nao encontrado na loja: '" + offerId + "'.");
        }
        return offer;
    }

    /**
     * Devolve todas as ofertas disponiveis no catalogo pela ordem de registo.
     *
     * @return lista imutavel das ofertas
     */
    public List<ShopOffer> getOffers() {
        return Collections.unmodifiableList(new ArrayList<>(offers.values()));
    }

    /**
     * Efetua a compra de uma oferta para o jogador indicado.
     * <p>
     * Valida a existencia da oferta, o saldo de points e o espaco livre no inventario
     * antes de debitar qualquer valor ou alterar o inventario.
     * </p>
     *
     * @param offerId identificador da oferta a comprar
     * @param player  jogador comprador
     * @return o item comprado ja adicionado ao inventario do jogador
     * @throws ShopItemNotFoundException   se a oferta nao existir no catalogo
     * @throws InsufficientPointsException se o saldo de points do jogador for insuficiente
     * @throws InventoryFullException      se o inventario do jogador estiver cheio
     */
    public Item buy(String offerId, Player player)
            throws ShopItemNotFoundException, InsufficientPointsException, InventoryFullException {
        if (player == null) {
            throw new IllegalArgumentException("O jogador comprador nao pode ser nulo.");
        }

        ShopOffer offer = getOffer(offerId);

        if (player.getPointsBalance() < offer.getPriceInPoints()) {
            throw new InsufficientPointsException("Saldo insuficiente para comprar '" + offer.getName()
                    + "': custa " + offer.getPriceInPoints() + " points, saldo atual "
                    + player.getPointsBalance() + " points.");
        }

        if (player.getInventory().isFull()) {
            throw new InventoryFullException("Inventario cheio! Nao ha espaco para guardar '"
                    + offer.getName() + "'.");
        }

        // So debita points e cria o item depois de todas as validacoes passarem
        player.spendPoints(offer.getPriceInPoints());
        Item item = offer.createItem();
        player.getInventory().addItem(item);
        return item;
    }

    private static String normalizeId(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }
}
