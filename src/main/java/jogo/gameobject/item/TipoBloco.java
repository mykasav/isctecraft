package jogo.gameobject.item;

/**
 * Blocos que o jogador pode carregar no inventário: os que larga ao partir e os
 * que consegue colocar no mundo.
 * <p>
 * É a ponte entre os itens (camada de jogo) e os blocos do mundo (motor): o motor
 * sabe que bloco corresponde a cada tipo, os itens sabem em que tipo se transformam
 * ({@link Colocavel}). Assim nenhuma das camadas precisa de conhecer a outra.
 */
public enum TipoBloco {

    /** Tronco de árvore. Material de crafting e parede simples. */
    MADEIRA("Madeira"),
    /** Pedra. Material de crafting e parede resistente. */
    PEDRA("Pedra"),
    /** Areia: cai se não tiver nada por baixo e abranda quem anda por cima (inimigos incluídos). */
    AREIA("Areia"),
    /** Barricada de espinhos: fere os inimigos que lhe tocam. */
    BARRICADA("Barricada de Madeira");

    private final String nome;

    TipoBloco(String nome) {
        this.nome = nome;
    }

    /** @return nome para mostrar ao jogador */
    public String getNome() {
        return nome;
    }

    /**
     * Cria o item que representa este bloco no inventário (ex.: o que cai ao partir um tronco).
     *
     * @param quantidade quantos blocos
     * @return um item novo, empilhável e colocável
     */
    public Item criarItem(int quantidade) {
        return switch (this) {
            case MADEIRA -> new WoodItem(quantidade);
            case PEDRA -> new StoneItem(quantidade);
            case AREIA -> new SandItem(quantidade);
            case BARRICADA -> new BarricadeItem(quantidade);
        };
    }
}
