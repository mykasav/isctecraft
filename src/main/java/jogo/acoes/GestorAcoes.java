package jogo.acoes;

import jogo.crafting.CraftingException;
import jogo.crafting.CraftingManager;
import jogo.crafting.Recipe;
import jogo.crafting.RecipeIngredient;
import jogo.engine.GameRegistry;
import jogo.framework.math.Vec3;
import jogo.gameobject.GameObject;
import jogo.gameobject.character.Player;
import jogo.gameobject.character.VendorNpc;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.inventory.Inventory;
import jogo.inventory.InventoryFullException;
import jogo.inventory.ItemNotFoundException;
import jogo.shop.ShopException;
import jogo.shop.ShopOffer;

import java.util.List;
import java.util.StringJoiner;

/**
 * Liga o crafting e a loja do vendedor às teclas do jogo.
 * <p>
 * Funciona com três ações:
 * </p>
 * <ul>
 *   <li>{@link #proximaReceita()} (tecla C): escolhe a receita seguinte e mostra o que precisa;</li>
 *   <li>{@link #proximoArtigo()} (tecla B): escolhe o artigo seguinte da loja, só perto de um vendedor;</li>
 *   <li>{@link #confirmar()} (tecla F): fabrica a receita ou compra o artigo escolhido;</li>
 *   <li>{@link #beberPocao()} (tecla H): bebe uma poção de vida do inventário.</li>
 * </ul>
 * <p>
 * A última tecla de escolha usada (C ou B) decide o que o F confirma.
 * </p>
 */
public class GestorAcoes extends Mensageiro {

    /** Distância máxima (em blocos) a que o jogador tem de estar de um vendedor para comprar. */
    public static final float ALCANCE_VENDEDOR = 4f;

    /** O que a tecla de confirmar faz neste momento. */
    public enum Modo { NENHUM, CRAFTING, LOJA }

    private final Player jogador;
    private final CraftingManager crafting;
    private final GameRegistry registry;

    private Modo modo = Modo.NENHUM;
    private int indiceReceita = -1;
    private int indiceArtigo = -1;
    private VendorNpc vendedorAtual;

    /**
     * @param jogador  quem fabrica e compra
     * @param crafting livro de receitas
     * @param registry onde estão os vendedores do mundo
     * @throws IllegalArgumentException se algum argumento for null
     */
    public GestorAcoes(Player jogador, CraftingManager crafting, GameRegistry registry) {
        if (jogador == null || crafting == null || registry == null) {
            throw new IllegalArgumentException("Nenhum argumento do GestorAcoes pode ser null");
        }
        this.jogador = jogador;
        this.crafting = crafting;
        this.registry = registry;
    }

    /** Escolhe a receita seguinte (volta à primeira depois da última) e mostra os ingredientes. */
    public void proximaReceita() {
        List<Recipe> receitas = crafting.getRecipes();
        if (receitas.isEmpty()) {
            avisar("Nao ha receitas", "", false);
            return;
        }
        indiceReceita = (indiceReceita + 1) % receitas.size();
        modo = Modo.CRAFTING;

        Recipe r = receitas.get(indiceReceita);
        String estado = r.canCraft(jogador.getInventory()) ? "F para fabricar" : "faltam materiais";
        avisar("Receita " + (indiceReceita + 1) + "/" + receitas.size() + ": " + r.getName(),
                descreverIngredientes(r) + "  (" + estado + ")", true);
    }

    /** Escolhe o artigo seguinte da loja do vendedor mais próximo (tem de estar perto). */
    public void proximoArtigo() {
        VendorNpc vendedor = vendedorProximo();
        if (vendedor == null) {
            avisar("Nenhum vendedor por perto", "Aproxima-te do vendedor para comprar", false);
            return;
        }
        List<ShopOffer> artigos = vendedor.getShop().getOffers();
        if (artigos.isEmpty()) {
            avisar("A loja esta vazia", "", false);
            return;
        }
        if (vendedor != vendedorAtual) {
            vendedorAtual = vendedor;
            indiceArtigo = -1;
        }
        indiceArtigo = (indiceArtigo + 1) % artigos.size();
        modo = Modo.LOJA;

        ShopOffer o = artigos.get(indiceArtigo);
        avisar("Loja " + (indiceArtigo + 1) + "/" + artigos.size() + ": " + o.getName(),
                o.getPriceInPoints() + " points (tens " + jogador.getPointsBalance() + ")  F para comprar", true);
    }

    /** Fabrica a receita ou compra o artigo escolhido, conforme o modo atual. */
    public void confirmar() {
        switch (modo) {
            case CRAFTING -> fabricar();
            case LOJA -> comprar();
            default -> avisar("Nada escolhido", "C escolhe uma receita, B um artigo da loja", false);
        }
    }

    /**
     * Bebe a primeira poção de vida por usar no inventário do jogador.
     * Não desperdiça a poção se o jogador estiver com a vida cheia ou morto.
     *
     * @return true se a poção foi bebida e removida do inventário
     */
    public boolean beberPocao() {
        if (!jogador.estaVivo()) {
            return false;
        }
        HealthPotion pocao = procurarPocaoDisponivel();
        if (pocao == null) {
            avisar("Nao tens pocoes", "Compra na loja ou fabrica com Essencia Noturna + Madeira", false);
            return false;
        }
        if (jogador.getHealth() >= jogador.getMaxHealth()) {
            avisar("Vida ja esta cheia", "Nao precisas de beber a pocao agora", false);
            return false;
        }
        int curado = pocao.consumir(jogador);
        if (curado <= 0) {
            return false;
        }
        Inventory inventario = jogador.getInventory();
        try {
            inventario.removeItem(pocao);
        } catch (ItemNotFoundException e) {
            // não pode acontecer: a poção veio do inventário agora mesmo
            throw new IllegalStateException(e);
        }
        avisar("Bebeste " + pocao.getName() + "!",
                "+" + curado + " HP (" + jogador.getHealth() + "/" + jogador.getMaxHealth() + ")", true);
        return true;
    }

    /**
     * Bebe uma poção de vida que está no chão (tecla E), sem a desperdiçar se o jogador
     * já tiver a vida cheia.
     *
     * @param pocao poção no mundo
     * @return true se a poção foi bebida e retirada do mundo
     */
    public boolean beberPocaoDoChao(HealthPotion pocao) {
        if (pocao == null || !jogador.estaVivo() || !registry.getAll().contains(pocao)) {
            return false;
        }
        if (pocao.isUsed()) {
            avisar("Frasco vazio", "Esta pocao ja foi bebida", false);
            return false;
        }
        if (jogador.getHealth() >= jogador.getMaxHealth()) {
            avisar("Vida ja esta cheia", "Aproxima-te para a guardar no inventario", false);
            return false;
        }
        int curado = pocao.consumir(jogador);
        if (curado <= 0) {
            return false;
        }
        registry.remove(pocao);
        avisar("Bebeste " + pocao.getName() + "!",
                "+" + curado + " HP (" + jogador.getHealth() + "/" + jogador.getMaxHealth() + ")", true);
        return true;
    }

    private HealthPotion procurarPocaoDisponivel() {
        for (Item item : jogador.getInventory().getItems()) {
            if (item instanceof HealthPotion pocao && !pocao.isUsed()) {
                return pocao;
            }
        }
        return null;
    }

    private void fabricar() {
        Recipe r = crafting.getRecipes().get(indiceReceita);
        try {
            Item item = crafting.craft(r.getId(), jogador.getInventory());
            avisar("Fabricaste " + item.getName() + "!", "", true);
        } catch (CraftingException | InventoryFullException e) {
            avisar("Nao foi possivel fabricar " + r.getName(), e.getMessage(), false);
        }
    }

    private void comprar() {
        if (vendedorAtual == null || !estaPerto(vendedorAtual)) {
            avisar("Afastaste-te do vendedor", "Volta para perto dele para comprar", false);
            modo = Modo.NENHUM;
            return;
        }
        ShopOffer o = vendedorAtual.getShop().getOffers().get(indiceArtigo);
        try {
            Item item = vendedorAtual.sellTo(jogador, o.getId());
            avisar("Compraste " + item.getName() + "!", "Saldo: " + jogador.getPointsBalance() + " points", true);
        } catch (ShopException | InventoryFullException e) {
            avisar("Nao foi possivel comprar " + o.getName(), e.getMessage(), false);
        }
    }

    /** @return o vendedor mais próximo dentro do alcance, ou null se não houver nenhum */
    private VendorNpc vendedorProximo() {
        VendorNpc melhor = null;
        float melhorDist = Float.MAX_VALUE;
        for (GameObject obj : registry.getAll()) {
            if (obj instanceof VendorNpc v) {
                float d = distanciaXZ(v.getPosition());
                if (d <= ALCANCE_VENDEDOR && d < melhorDist) {
                    melhor = v;
                    melhorDist = d;
                }
            }
        }
        return melhor;
    }

    private boolean estaPerto(VendorNpc v) {
        return registry.getAll().contains(v) && distanciaXZ(v.getPosition()) <= ALCANCE_VENDEDOR;
    }

    private float distanciaXZ(Vec3 outro) {
        Vec3 p = jogador.getPosition();
        float dx = outro.x - p.x;
        float dz = outro.z - p.z;
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    private static String descreverIngredientes(Recipe r) {
        StringJoiner sj = new StringJoiner(" + ");
        for (RecipeIngredient ing : r.getIngredients()) {
            sj.add(ing.getQuantity() + "x " + ing.getItemName());
        }
        return sj.toString();
    }

    /** @return o que a tecla de confirmar faz neste momento */
    public Modo getModo() {
        return modo;
    }
}
