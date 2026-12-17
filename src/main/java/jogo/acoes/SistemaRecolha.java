package jogo.acoes;

import jogo.engine.GameRegistry;
import jogo.framework.math.Vec3;
import jogo.gameobject.GameObject;
import jogo.gameobject.Updatable;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.Stackable;
import jogo.inventory.Inventory;
import jogo.inventory.InventoryFullException;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Apanha automaticamente os itens que estão no chão quando o jogador passa por cima
 * deles (como no Minecraft): o item entra no inventário e sai do mundo.
 * <p>
 * Itens empilháveis ({@link Stackable}) juntam-se a uma pilha do mesmo tipo que já
 * esteja no inventário, por isso não gastam um slot novo. Se o inventário estiver
 * cheio, o item fica no chão e o jogador é avisado uma única vez.
 * </p>
 */
public class SistemaRecolha extends Mensageiro implements Updatable {

    /** Distância horizontal máxima (em blocos) para apanhar um item. */
    public static final float ALCANCE_HORIZONTAL = 1.6f;

    /** Diferença de altura máxima (em blocos) entre os pés do jogador e o item. */
    public static final float ALCANCE_VERTICAL = 2.5f;

    private final GameRegistry registry;
    private final Player jogador;
    private final Set<Item> avisadosInventarioCheio = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * @param registry onde estão os itens do mundo
     * @param jogador  quem apanha os itens
     * @throws IllegalArgumentException se algum argumento for null
     */
    public SistemaRecolha(GameRegistry registry, Player jogador) {
        if (registry == null || jogador == null) {
            throw new IllegalArgumentException("O registry e o jogador nao podem ser null");
        }
        this.registry = registry;
        this.jogador = jogador;
    }

    @Override
    public void update(float tpf) {
        if (!jogador.estaVivo()) {
            return;
        }
        for (GameObject obj : registry.getAll()) {
            if (obj instanceof Item item && estaAoAlcance(item)) {
                tentarApanhar(item);
            }
        }
    }

    /**
     * Indica se um item está perto o suficiente dos pés do jogador para ser apanhado.
     *
     * @param item item no mundo
     * @return true se estiver ao alcance
     */
    public boolean estaAoAlcance(Item item) {
        Vec3 p = jogador.getPosition();
        Vec3 i = item.getPosition();
        float dx = i.x - p.x;
        float dz = i.z - p.z;
        return dx * dx + dz * dz <= ALCANCE_HORIZONTAL * ALCANCE_HORIZONTAL
                && Math.abs(i.y - p.y) <= ALCANCE_VERTICAL;
    }

    /**
     * Tenta pôr o item no inventário do jogador e tirá-lo do mundo.
     *
     * @param item item que está no chão
     * @return true se o item foi apanhado
     */
    public boolean tentarApanhar(Item item) {
        Inventory inventario = jogador.getInventory();
        Stackable pilha = (item instanceof Stackable) ? procurarPilha(inventario, item) : null;

        if (pilha != null) {
            pilha.add(((Stackable) item).getQuantity());
        } else {
            try {
                inventario.addItem(item);
            } catch (InventoryFullException e) {
                if (avisadosInventarioCheio.add(item)) {
                    avisar("Inventario cheio!", "Nao ha espaco para " + item.getName(), false);
                }
                return false;
            }
        }

        registry.remove(item);
        avisadosInventarioCheio.remove(item);
        avisar("Apanhaste " + descrever(item), "", true);
        return true;
    }

    /** Procura no inventário uma pilha da mesma classe do item, para juntar as quantidades. */
    private Stackable procurarPilha(Inventory inventario, Item item) {
        for (Item existente : inventario.getItems()) {
            if (existente != item && existente.getClass() == item.getClass()
                    && existente instanceof Stackable pilha) {
                return pilha;
            }
        }
        return null;
    }

    private static String descrever(Item item) {
        if (item instanceof Stackable s && s.getQuantity() > 1) {
            return item.getName() + " x" + s.getQuantity();
        }
        return item.getName();
    }
}
