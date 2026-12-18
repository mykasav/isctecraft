package jogo.persistence;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Testes do highscore: ordenacao, fila top-N, gravar/ler o ficheiro e os erros
 * (ficheiro em falta e ficheiro corrompido).
 * <p>
 * Correr com o metodo {@code main}: escreve OK/FALHOU em cada verificacao e
 * termina com codigo 1 se alguma falhar. Usa ficheiros na pasta {@code saves/teste}.
 * </p>
 */
public class HighscoreDemo {

    private static int falhas = 0;

    public static void main(String[] args) throws SaveException, IOException {
        testarOrdenacao();
        testarTopN();
        testarFicheiro();
        testarErros();

        System.out.println();
        System.out.println(falhas == 0 ? "Todos os testes passaram." : falhas + " verificacao(oes) falharam.");
        if (falhas > 0) {
            System.exit(1);
        }
    }

    private static void testarOrdenacao() {
        System.out.println("== Ordenacao: venceu > wave > pontuacao > mais antigo ==");
        EntradaHighscore venceu = new EntradaHighscore("Ana", 25, 100, true, "2026-12-18");
        EntradaHighscore wave20 = new EntradaHighscore("Rui", 20, 5000, false, "2026-12-18");
        EntradaHighscore wave20menos = new EntradaHighscore("Eva", 20, 3000, false, "2026-12-18");
        EntradaHighscore antigo = new EntradaHighscore("Bia", 20, 3000, false, "2026-12-01");
        verificar(venceu.compareTo(wave20) < 0, "quem venceu fica a frente de quem tem mais points");
        verificar(wave20.compareTo(wave20menos) < 0, "na mesma wave, mais points fica a frente");
        verificar(antigo.compareTo(wave20menos) < 0, "em empate, o resultado mais antigo fica a frente");
    }

    private static void testarTopN() {
        System.out.println("== Fila top-N: so ficam os N melhores ==");
        TabelaHighscores tabela = new TabelaHighscores(3);
        tabela.adicionar(new EntradaHighscore("A", 5, 100, false, "2026-12-18"));
        tabela.adicionar(new EntradaHighscore("B", 8, 100, false, "2026-12-18"));
        tabela.adicionar(new EntradaHighscore("C", 3, 100, false, "2026-12-18"));
        EntradaHighscore fraco = new EntradaHighscore("D", 2, 50, false, "2026-12-18");
        verificar(!tabela.entraNoTop(fraco) && tabela.adicionar(fraco) == -1, "um resultado pior que todos nao entra");
        int lugar = tabela.adicionar(new EntradaHighscore("E", 10, 900, false, "2026-12-18"));
        List<EntradaHighscore> top = tabela.getTop();
        verificar(lugar == 1 && top.get(0).getNome().equals("E"), "um resultado melhor entra em 1.o lugar");
        verificar(tabela.getTamanho() == 3 && top.get(2).getNome().equals("A"), "a tabela continua com 3: saiu o pior (C)");
    }

    private static void testarFicheiro() throws SaveException {
        System.out.println("== Gravar e voltar a ler ==");
        File f = new File("saves/teste/highscores.txt");
        f.delete();
        GestorHighscores gestor = new GestorHighscores(f.getPath(), 5);
        verificar(gestor.carregar().getTamanho() == 0, "ficheiro que ainda nao existe = tabela vazia");

        gestor.registar(new EntradaHighscore("Jogador", 7, 640, false, "2026-12-18"));
        int lugar = gestor.registar(new EntradaHighscore("Jogador", 25, 9000, true, "2026-12-19"));
        TabelaHighscores lida = gestor.carregar();
        verificar(lugar == 1 && lida.getTamanho() == 2, "dois jogos registados, o vencedor em 1.o");
        verificar(lida.getMelhor().isVenceu() && lida.getMelhor().getPontuacao() == 9000, "os valores voltam iguais do ficheiro");
    }

    private static void testarErros() throws IOException {
        System.out.println("== Erros: ficheiro corrompido e valores invalidos ==");
        File f = new File("saves/teste/highscores_corrompido.txt");
        f.getParentFile().mkdirs();
        try (PrintWriter w = new PrintWriter(f, StandardCharsets.UTF_8)) {
            w.println("# comentario");
            w.println("Jogador;7;640;false;2026-12-18");
            w.println("Jogador;sete;640;false;2026-12-18");
        }
        try {
            new GestorHighscores(f.getPath()).carregar();
            verificar(false, "um numero invalido devia dar SaveCorrompidoException");
        } catch (SaveCorrompidoException e) {
            verificar(e.getMessage().contains("linha 3"), "linha corrompida: " + e.getMessage());
        } catch (SaveException e) {
            verificar(false, "devia ser SaveCorrompidoException: " + e);
        }
        try {
            new EntradaHighscore("a;b", 1, 0, false, "2026-12-18");
            verificar(false, "um nome com ';' devia ser recusado");
        } catch (IllegalArgumentException e) {
            verificar(true, "nome com ';' recusado: " + e.getMessage());
        }
    }

    private static void verificar(boolean condicao, String descricao) {
        System.out.println((condicao ? "  OK      " : "  FALHOU  ") + descricao);
        if (!condicao) {
            falhas++;
        }
    }
}
