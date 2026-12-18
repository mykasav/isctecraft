package jogo.loot;

/**
 * Niveis de raridade usados na tabela de loot dos inimigos.
 */
public enum Rarity {
    COMUM("Comum"),
    INCOMUM("Incomum"),
    RARO("Raro"),
    EPICO("Epico");

    private final String displayName;

    Rarity(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Devolve o nome legivel da raridade em portugues.
     *
     * @return nome de apresentacao da raridade
     */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
