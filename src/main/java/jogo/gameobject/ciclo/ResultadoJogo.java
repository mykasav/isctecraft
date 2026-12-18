package jogo.gameobject.ciclo;

import jogo.persistence.EntradaHighscore;

import java.util.List;

/**
 * Como acabou um jogo: se o jogador venceu, o resultado que foi para o highscore,
 * o lugar em que ficou e o top atual.
 *
 * @param venceu  true se derrotou o boss final; false se morreu
 * @param entrada o resultado registado (nome, wave, pontuação, data)
 * @param lugar   lugar no top (1 = o melhor), ou -1 se não entrou (ou não foi possível gravar)
 * @param top     os melhores resultados, do melhor para o pior (vazio se não foi possível ler)
 */
public record ResultadoJogo(boolean venceu, EntradaHighscore entrada, int lugar, List<EntradaHighscore> top) {

    /** Guarda uma cópia do top, para quem recebe o resultado não o poder mudar. */
    public ResultadoJogo {
        top = List.copyOf(top);
    }

    /** @return true se o resultado entrou no top */
    public boolean entrouNoTop() {
        return lugar > 0;
    }
}
