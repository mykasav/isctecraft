package jogo.loot;

/**
 * Niveis de raridade usados na tabela de loot dos inimigos.
 */
public enum Rarity {
    /** Drop frequente (materiais basicos de construcao e crafting). */
    COMUM("Comum"),
    /** Drop moderadamente raro (ingredientes intermedios). */
    INCOMUM("Incomum"),
    /** Drop raro (ingredientes alquimicos e de receitas avancadas). */
    RARO("Raro"),
    /** Drop muito raro (itens prontos de elevado valor). */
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

    /**
     * Devolve o nome de apresentacao da raridade.
     *
     * @return texto legivel da raridade
     */
    @Override
    public String toString() {
        return displayName;
    }
}
