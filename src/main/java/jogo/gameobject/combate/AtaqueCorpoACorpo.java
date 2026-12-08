package jogo.gameobject.combate;

import jogo.gameobject.Updatable;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.MeleeWeapon;
import jogo.inventory.ItemNotFoundException;

/**
 * Regras do ataque corpo a corpo do jogador: com que arma bate, quanto dano faz
 * e de quanto em quanto tempo pode bater.
 * <p>
 * O jogador bate com a arma mais forte que tiver no inventário; sem armas, bate
 * com os punhos. Cada golpe gasta durabilidade e, quando a arma parte, sai do
 * inventário. Não sabe nada do motor: quem procura o alvo na mira é o
 * {@code CombateAppState}.
 */
public class AtaqueCorpoACorpo implements Updatable {

    /** Dano de um soco, quando o jogador não tem armas. */
    public static final int DANO_PUNHO = 5;
    /** Distância máxima (em blocos) a que o jogador acerta. */
    public static final float ALCANCE = 3f;
    /** Segundos entre dois golpes seguidos. */
    public static final float INTERVALO = 0.5f;

    private final Player atacante;
    private float recarga = 0f;

    /**
     * @param atacante o jogador que ataca
     * @throws IllegalArgumentException se o jogador for null
     */
    public AtaqueCorpoACorpo(Player atacante) {
        if (atacante == null) {
            throw new IllegalArgumentException("O atacante não pode ser null");
        }
        this.atacante = atacante;
    }

    /** Conta o tempo até o próximo golpe estar pronto. */
    @Override
    public void update(float tpf) {
        recarga = Math.max(0f, recarga - tpf);
    }

    /** @return true se o jogador está vivo e já passou o intervalo desde o último golpe */
    public boolean podeAtacar() {
        return recarga <= 0f && atacante.estaVivo();
    }

    /**
     * Dá um golpe no alvo, se for possível atacar agora.
     *
     * @param alvo o que está na mira do jogador
     * @return o dano feito, ou 0 se não atacou (em recarga, ou alvo já morto)
     */
    public int atacar(Danificavel alvo) {
        if (alvo == null || !alvo.estaVivo() || !podeAtacar()) {
            return 0;
        }
        MeleeWeapon arma = getArmaAtual();
        int dano = arma != null ? arma.getDamage() : DANO_PUNHO;
        alvo.receberDano(dano);
        recarga = INTERVALO;
        if (arma != null) {
            gastarArma(arma);
        }
        return dano;
    }

    /** @return a arma mais forte (e não partida) do inventário, ou null se só tem os punhos */
    public MeleeWeapon getArmaAtual() {
        MeleeWeapon melhor = null;
        for (Item item : atacante.getInventory().getItems()) {
            if (item instanceof MeleeWeapon arma && !arma.isBroken()
                    && (melhor == null || arma.getDamage() > melhor.getDamage())) {
                melhor = arma;
            }
        }
        return melhor;
    }

    private void gastarArma(MeleeWeapon arma) {
        if (arma.consumeDurability()) {
            return;
        }
        try {
            atacante.getInventory().removeItem(arma);
            System.out.println("[Combate] " + arma.getName() + " partiu-se!");
        } catch (ItemNotFoundException e) {
            // não pode acontecer: a arma veio do inventário neste mesmo golpe
            throw new IllegalStateException(e);
        }
    }
}
