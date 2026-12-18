package jogo.persistence;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Le e grava a {@link TabelaHighscores} num ficheiro de texto.
 * <p>
 * Formato: uma linha por resultado, {@code nome;wave;pontuacao;venceu;data}
 * (ex.: {@code Jogador;12;1500;false;2026-12-18}). Linhas vazias e linhas
 * comecadas por {@code #} sao ignoradas.
 * </p>
 * <p>
 * Um ficheiro que ainda nao existe nao e um erro: e uma tabela vazia (primeiro jogo).
 * Um ficheiro com uma linha mal formada lanca {@link SaveCorrompidoException},
 * com o numero da linha.
 * </p>
 */
public class GestorHighscores {

    private static final String SEPARADOR = ";";

    private final File ficheiro;
    private final int capacidade;

    /**
     * @param caminho    caminho do ficheiro (ex.: "saves/highscores.txt")
     * @param capacidade quantos resultados a tabela guarda
     * @throws IllegalArgumentException se o caminho for vazio
     */
    public GestorHighscores(String caminho, int capacidade) {
        if (caminho == null || caminho.isBlank()) {
            throw new IllegalArgumentException("O caminho do ficheiro de highscores nao pode ser vazio.");
        }
        this.ficheiro = new File(caminho);
        this.capacidade = capacidade;
    }

    /**
     * @param caminho caminho do ficheiro, com {@link TabelaHighscores#CAPACIDADE_OMISSAO} lugares
     */
    public GestorHighscores(String caminho) {
        this(caminho, TabelaHighscores.CAPACIDADE_OMISSAO);
    }

    /**
     * Le a tabela do ficheiro.
     *
     * @return a tabela (vazia se o ficheiro ainda nao existe)
     * @throws SaveCorrompidoException se alguma linha estiver mal formada
     * @throws SaveException           se nao for possivel ler o ficheiro
     */
    public TabelaHighscores carregar() throws SaveException {
        TabelaHighscores tabela = new TabelaHighscores(capacidade);
        if (!ficheiro.exists()) {
            return tabela;
        }
        try (Scanner scanner = new Scanner(ficheiro, StandardCharsets.UTF_8)) {
            int numeroLinha = 0;
            while (scanner.hasNextLine()) {
                numeroLinha++;
                String linha = scanner.nextLine().trim();
                if (!linha.isEmpty() && !linha.startsWith("#")) {
                    tabela.adicionar(lerLinha(linha, numeroLinha));
                }
            }
        } catch (FileNotFoundException e) {
            throw new SaveException("Ficheiro de highscores nao encontrado: " + ficheiro.getPath(), e);
        } catch (IOException e) {
            throw new SaveException("Erro ao ler os highscores: " + e.getMessage(), e);
        }
        return tabela;
    }

    /**
     * Grava a tabela no ficheiro (substitui o que la estava).
     *
     * @param tabela a tabela a gravar
     * @throws SaveException se a tabela for null ou nao for possivel escrever
     */
    public void guardar(TabelaHighscores tabela) throws SaveException {
        if (tabela == null) {
            throw new SaveException("A tabela de highscores nao pode ser nula.");
        }
        File pastaPai = ficheiro.getParentFile();
        if (pastaPai != null && !pastaPai.exists()) {
            pastaPai.mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(ficheiro, StandardCharsets.UTF_8)) {
            writer.println("# IscteCraft Highscores (nome;wave;pontuacao;venceu;data)");
            for (EntradaHighscore e : tabela.getTop()) {
                writer.println(e.getNome() + SEPARADOR + e.getWave() + SEPARADOR + e.getPontuacao()
                        + SEPARADOR + e.isVenceu() + SEPARADOR + e.getData());
            }
        } catch (IOException e) {
            throw new SaveException("Erro ao gravar os highscores: " + e.getMessage(), e);
        }
    }

    /**
     * Junta um resultado aos highscores guardados e grava a tabela.
     *
     * @param entrada o resultado do jogo que acabou
     * @return o lugar em que ficou (1 = o melhor), ou -1 se nao entrou no top
     * @throws SaveException se nao for possivel ler ou gravar o ficheiro
     */
    public int registar(EntradaHighscore entrada) throws SaveException {
        TabelaHighscores tabela = carregar();
        int lugar = tabela.adicionar(entrada);
        guardar(tabela);
        return lugar;
    }

    /** Converte uma linha do ficheiro numa entrada. */
    private EntradaHighscore lerLinha(String linha, int numeroLinha) throws SaveCorrompidoException {
        String[] partes = linha.split(SEPARADOR, -1);
        if (partes.length != 5) {
            throw new SaveCorrompidoException("Highscore com " + partes.length
                    + " campos (esperados 5) na linha " + numeroLinha + ": " + linha);
        }
        if (!partes[3].equals("true") && !partes[3].equals("false")) {
            throw new SaveCorrompidoException("Valor 'venceu' invalido na linha " + numeroLinha + ": " + partes[3]);
        }
        try {
            return new EntradaHighscore(partes[0], Integer.parseInt(partes[1].trim()),
                    Integer.parseInt(partes[2].trim()), Boolean.parseBoolean(partes[3]), partes[4].trim());
        } catch (IllegalArgumentException e) { // inclui NumberFormatException
            throw new SaveCorrompidoException("Highscore invalido na linha " + numeroLinha + ": " + e.getMessage(), e);
        }
    }
}
