package jogo.acoes;

import jogo.engine.GameRegistry;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.Colocavel;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.TipoBloco;
import jogo.inventory.Inventory;
import jogo.inventory.ItemNotFoundException;

import java.util.ArrayList;
import java.util.List;

/**
 * Partir e colocar blocos, do lado da camada de jogo.
 * <ul>
 *   <li>Partir um bloco que tem material ({@link TipoBloco}) larga esse material no chão
 *       ({@link #largarMaterial}); o {@link SistemaRecolha} apanha-o depois.</li>
 *   <li>A tecla Q escolhe qual dos blocos do inventário se coloca ({@link #proximoBloco()}).</li>
 *   <li>A tecla E apontada a um bloco coloca o bloco escolhido ({@link #colocar(LocalDeConstrucao)})
 *       e gasta uma unidade do item.</li>
 * </ul>
 * Não sabe nada do mundo de voxels: quem põe mesmo o bloco no mundo é o
 * {@link LocalDeConstrucao} que o motor lhe dá.
 */
public class SistemaConstrucao extends Mensageiro {

    private final Player jogador;
    private final GameRegistry registry;
    private TipoBloco escolhido; // null até o jogador escolher; aí usa o primeiro que tiver

    /** O sítio para onde o jogador aponta, visto pela camada de jogo. */
    @FunctionalInterface
    public interface LocalDeConstrucao {
        /**
         * Tenta pôr o bloco no sítio.
         *
         * @param tipo o bloco a pôr
         * @return false se o sítio não serve (ex.: o jogador está lá dentro)
         */
        boolean colocar(TipoBloco tipo);
    }

    /**
     * @param jogador  dono do inventário de onde saem e para onde vão os blocos
     * @param registry onde ficam os materiais largados no chão
     * @throws IllegalArgumentException se algum argumento for null
     */
    public SistemaConstrucao(Player jogador, GameRegistry registry) {
        if (jogador == null || registry == null) {
            throw new IllegalArgumentException("O jogador e o registry nao podem ser null");
        }
        this.jogador = jogador;
        this.registry = registry;
    }

    /**
     * Põe no chão o material de um bloco que acabou de ser partido.
     *
     * @param tipo    o material do bloco
     * @param x       onde cai (x)
     * @param y       onde cai (y, o chão)
     * @param z       onde cai (z)
     * @return o item largado
     */
    public Item largarMaterial(TipoBloco tipo, float x, float y, float z) {
        Item item = tipo.criarItem(1);
        item.setPosition(x, y, z);
        registry.add(item);
        return item;
    }

    /** Passa para o tipo de bloco seguinte que há no inventário e diz qual é. */
    public void proximoBloco() {
        List<Colocavel> blocos = blocosNoInventario();
        if (blocos.isEmpty()) {
            avisar("Nao tens blocos", "Parte troncos, pedra ou areia, ou fabrica barricadas", false);
            return;
        }
        Colocavel atual = getItemEscolhido();
        int i = atual == null ? -1 : blocos.indexOf(atual);
        Colocavel seguinte = blocos.get((i + 1) % blocos.size());
        escolhido = seguinte.getTipoBloco();
        avisar("Bloco: " + escolhido.getNome() + " x" + seguinte.getQuantity(), "E num bloco para colocar", true);
    }

    /**
     * Coloca o bloco escolhido no sítio dado e gasta uma unidade do item.
     *
     * @param local para onde o jogador aponta
     * @return true se colocou
     */
    public boolean colocar(LocalDeConstrucao local) {
        Colocavel item = getItemEscolhido();
        if (item == null) {
            avisar("Nao tens blocos para colocar", "Parte troncos, pedra ou areia, ou fabrica barricadas", false);
            return false;
        }
        if (!local.colocar(item.getTipoBloco())) {
            avisar("Nao da para colocar aqui", "", false);
            return false;
        }
        gastarUm(item);
        return true;
    }

    /**
     * @return o item que vai ser colocado: o do tipo escolhido com Q, ou o primeiro bloco
     * do inventário se o escolhido acabou; null se não há blocos
     */
    public Colocavel getItemEscolhido() {
        List<Colocavel> blocos = blocosNoInventario();
        for (Colocavel bloco : blocos) {
            if (bloco.getTipoBloco() == escolhido) {
                return bloco;
            }
        }
        return blocos.isEmpty() ? null : blocos.get(0);
    }

    /** Os itens colocáveis do inventário (com pelo menos uma unidade), pela ordem dos slots. */
    private List<Colocavel> blocosNoInventario() {
        List<Colocavel> blocos = new ArrayList<>();
        for (Item item : jogador.getInventory().getItems()) {
            if (item instanceof Colocavel c && c.getQuantity() > 0) {
                blocos.add(c);
            }
        }
        return blocos;
    }

    /** Tira uma unidade; a pilha que fica vazia sai do inventário. */
    private void gastarUm(Colocavel item) {
        item.setQuantity(item.getQuantity() - 1);
        if (item.getQuantity() > 0) {
            return;
        }
        Inventory inventario = jogador.getInventory();
        try {
            inventario.removeItem((Item) item);
        } catch (ItemNotFoundException e) {
            // não pode acontecer: o item veio do inventário agora mesmo
            throw new IllegalStateException(e);
        }
    }
}
