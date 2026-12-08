package jogo.gameobject;

/**
 * Contrato de capacidade para objetos do mundo com os quais o jogador pode interagir
 * atraves da tecla de interacao (E).
 * <p>
 * Permite tratar de forma polimorfica itens recolhiveis, NPCs aliados e outros
 * objetos interativos sem depender das suas classes concretas.
 * </p>
 */
public interface Interactable {

    /**
     * Executa a acao de interacao quando o jogador ativa este objeto (tecla E).
     */
    void onInteract();
}
