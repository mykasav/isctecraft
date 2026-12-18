package jogo.persistence;

/**
 * Um resultado na tabela de highscores: quem jogou, ate onde chegou e com quantos points.
 * <p>
 * Criterio de ordenacao ({@link #compareTo}), do melhor para o pior:
 * </p>
 * <ol>
 *   <li>quem venceu o jogo (derrotou o boss final) fica a frente;</li>
 *   <li>depois, a wave mais alta a que chegou;</li>
 *   <li>depois, a pontuacao total mais alta;</li>
 *   <li>em empate total, fica a frente o resultado mais antigo (quem la chegou primeiro).</li>
 * </ol>
 * Objeto imutavel.
 */
public class EntradaHighscore implements Comparable<EntradaHighscore> {

    private final String nome;
    private final int wave;
    private final int pontuacao;
    private final boolean venceu;
    private final String data;

    /**
     * @param nome      nome do jogador (sem ';', que e o separador do ficheiro)
     * @param wave      wave a que chegou (>= 1)
     * @param pontuacao pontuacao total no fim do jogo (>= 0)
     * @param venceu    true se derrotou o boss final
     * @param data      dia do jogo, no formato AAAA-MM-DD
     * @throws IllegalArgumentException se algum valor nao for valido
     */
    public EntradaHighscore(String nome, int wave, int pontuacao, boolean venceu, String data) {
        if (nome == null || nome.isBlank() || nome.contains(";")) {
            throw new IllegalArgumentException("Nome invalido para o highscore: " + nome);
        }
        if (wave < 1 || pontuacao < 0) {
            throw new IllegalArgumentException("Wave tem de ser >= 1 e pontuacao >= 0");
        }
        if (data == null || !data.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Data invalida (AAAA-MM-DD): " + data);
        }
        this.nome = nome.trim();
        this.wave = wave;
        this.pontuacao = pontuacao;
        this.venceu = venceu;
        this.data = data;
    }

    /**
     * Compara pela ordem do ranking: um valor negativo quer dizer que este resultado
     * e melhor (fica mais acima) do que o outro.
     *
     * @param outro o resultado a comparar
     * @return negativo se este e melhor, positivo se e pior, 0 se empatam em tudo
     */
    @Override
    public int compareTo(EntradaHighscore outro) {
        if (venceu != outro.venceu) {
            return venceu ? -1 : 1;
        }
        if (wave != outro.wave) {
            return Integer.compare(outro.wave, wave);
        }
        if (pontuacao != outro.pontuacao) {
            return Integer.compare(outro.pontuacao, pontuacao);
        }
        return data.compareTo(outro.data); // a data mais antiga primeiro
    }

    /** @return o nome do jogador */
    public String getNome() {
        return nome;
    }

    /** @return a wave a que chegou */
    public int getWave() {
        return wave;
    }

    /** @return a pontuacao total */
    public int getPontuacao() {
        return pontuacao;
    }

    /** @return true se derrotou o boss final */
    public boolean isVenceu() {
        return venceu;
    }

    /** @return o dia do jogo (AAAA-MM-DD) */
    public String getData() {
        return data;
    }

    /** @return o resultado numa linha, ex.: "Ana - wave 12 - 1500 points (2026-12-18)" */
    @Override
    public String toString() {
        return nome + " - " + (venceu ? "VENCEU" : "wave " + wave) + " - " + pontuacao + " points (" + data + ")";
    }
}
