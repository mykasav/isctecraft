package jogo.gameobject.character;

/**
 * Estados da máquina de estados dos inimigos.
 * <p>
 * Cada inimigo está sempre num destes estados ({@link Inimigo#getEstado()}) e é a
 * sua subclasse que decide, em {@link Inimigo#atualizarIA(float)}, o que faz em cada
 * estado e quando passa para outro. Nem todos os inimigos usam todos os estados:
 * o {@link Zombie} só usa os três primeiros, a {@link Aranha} junta-lhe o
 * {@link #RECUAR} e os bosses usam os restantes.
 */
public enum EstadoInimigo {

    /** À espera: acabou de aparecer, ou o alvo está longe demais (ou morto). */
    PARADO,
    /** Anda até ao alvo. */
    PERSEGUIR,
    /** Está ao alcance do alvo e ataca-o sempre que pode. */
    ATACAR,
    /** Afasta-se do alvo depois de o atacar, para voltar a atacar logo a seguir. */
    RECUAR,
    /** Parado a carregar um golpe forte: dá tempo ao jogador para fugir. */
    PREPARAR,
    /** Corre em linha reta na direção onde viu o alvo, muito depressa. */
    INVESTIDA,
    /** Parado a chamar lacaios. */
    INVOCAR,
    /** Cansado depois de um golpe forte: é a altura de o jogador lhe bater. */
    DESCANSAR
}
