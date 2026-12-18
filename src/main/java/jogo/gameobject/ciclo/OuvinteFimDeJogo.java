package jogo.gameobject.ciclo;

/**
 * Contrato para quem quer saber quando o jogo acaba (ex.: o HUD, que mostra o ecrã
 * de fim, e o motor, que pausa o jogo).
 * <p>
 * Regista-se com {@link GestorFimDeJogo#adicionarOuvinte(OuvinteFimDeJogo)}.
 */
@FunctionalInterface
public interface OuvinteFimDeJogo {

    /**
     * Chamado uma vez, quando o jogador morre ou derrota o boss final.
     *
     * @param resultado como acabou e o top atual
     */
    void aoAcabarJogo(ResultadoJogo resultado);

    /** Chamado quando começa um jogo novo depois do fim. Por omissão não faz nada. */
    default void aoRecomecarJogo() { }
}
