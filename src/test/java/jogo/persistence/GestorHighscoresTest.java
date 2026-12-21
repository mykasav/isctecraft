package jogo.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes da tabela de highscores (ordenação top-N) e da sua gravação em ficheiro.
 */
class GestorHighscoresTest {

    @TempDir
    Path tempDir;

    private static EntradaHighscore entrada(String nome, int wave, int pontos, boolean venceu, String data) {
        return new EntradaHighscore(nome, wave, pontos, venceu, data);
    }

    @Test
    void tabelaOrdenaVitoriaDepoisWaveDepoisPontos() {
        TabelaHighscores tabela = new TabelaHighscores(10);
        tabela.adicionar(entrada("Ana", 12, 4000, false, "2026-12-01"));
        tabela.adicionar(entrada("Bruno", 25, 9000, true, "2026-12-02"));
        tabela.adicionar(entrada("Carla", 12, 5000, false, "2026-12-03"));
        tabela.adicionar(entrada("Dinis", 20, 1000, false, "2026-12-04"));

        List<EntradaHighscore> top = tabela.getTop();
        assertEquals("Bruno", top.get(0).getNome(), "quem venceu fica sempre em primeiro");
        assertEquals("Dinis", top.get(1).getNome(), "depois, quem chegou a uma wave mais alta");
        assertEquals("Carla", top.get(2).getNome(), "na mesma wave, mais pontos fica a frente");
        assertEquals("Ana", top.get(3).getNome());
        assertEquals("Bruno", tabela.getMelhor().getNome());
    }

    @Test
    void empateDesfeitoPelaDataMaisAntiga() {
        TabelaHighscores tabela = new TabelaHighscores(5);
        tabela.adicionar(entrada("Nova", 7, 800, false, "2026-12-10"));
        tabela.adicionar(entrada("Antiga", 7, 800, false, "2026-11-30"));

        assertEquals("Antiga", tabela.getMelhor().getNome());
    }

    @Test
    void tabelaCheiaGuardaSoOsMelhores() {
        TabelaHighscores tabela = new TabelaHighscores(3);
        assertEquals(1, tabela.adicionar(entrada("A", 5, 100, false, "2026-12-01")));
        tabela.adicionar(entrada("B", 6, 100, false, "2026-12-01"));
        tabela.adicionar(entrada("C", 7, 100, false, "2026-12-01"));

        EntradaHighscore fraca = entrada("Fraca", 2, 10, false, "2026-12-01");
        assertFalse(tabela.entraNoTop(fraca));
        assertEquals(-1, tabela.adicionar(fraca), "um resultado pior do que todos nao entra no top");
        assertEquals(3, tabela.getTamanho());

        EntradaHighscore forte = entrada("Forte", 9, 100, false, "2026-12-01");
        assertTrue(tabela.entraNoTop(forte));
        assertEquals(1, tabela.adicionar(forte), "o melhor resultado fica no 1.o lugar");
        assertEquals(3, tabela.getTamanho(), "a tabela nunca passa da capacidade");
        assertFalse(tabela.getTop().stream().anyMatch(e -> e.getNome().equals("A")), "o pior saiu da tabela");
    }

    @Test
    void capacidadeInvalidaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new TabelaHighscores(0));
    }

    @Test
    void entradaInvalidaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> entrada("", 3, 10, false, "2026-12-01"));
        assertThrows(IllegalArgumentException.class, () -> entrada("com;ponto", 3, 10, false, "2026-12-01"));
        assertThrows(IllegalArgumentException.class, () -> entrada("Ok", 0, 10, false, "2026-12-01"));
        assertThrows(IllegalArgumentException.class, () -> entrada("Ok", 3, -1, false, "2026-12-01"));
        assertThrows(IllegalArgumentException.class, () -> entrada("Ok", 3, 10, false, "01/12/2026"));
    }

    @Test
    void ficheiroInexistenteDaTabelaVazia() throws SaveException {
        GestorHighscores gestor = new GestorHighscores(tempDir.resolve("nao_existe.txt").toString(), 5);

        TabelaHighscores tabela = gestor.carregar();
        assertEquals(0, tabela.getTamanho());
        assertNull(tabela.getMelhor());
    }

    @Test
    void registarGuardaEVoltaACarregarPorOrdem() throws SaveException {
        String caminho = tempDir.resolve("highscores.txt").toString();
        GestorHighscores gestor = new GestorHighscores(caminho, 3);

        assertEquals(1, gestor.registar(entrada("Ana", 4, 300, false, "2026-12-01")));
        assertEquals(1, gestor.registar(entrada("Bruno", 10, 2000, false, "2026-12-02")));
        assertEquals(3, gestor.registar(entrada("Carla", 2, 50, false, "2026-12-03")));
        assertEquals(-1, gestor.registar(entrada("Dinis", 1, 10, false, "2026-12-04")),
                "com a tabela cheia, um resultado pior nao entra");

        TabelaHighscores lida = new GestorHighscores(caminho, 3).carregar();
        List<EntradaHighscore> top = lida.getTop();
        assertEquals(3, top.size());
        assertEquals("Bruno", top.get(0).getNome());
        assertEquals(10, top.get(0).getWave());
        assertEquals(2000, top.get(0).getPontuacao());
        assertEquals("2026-12-02", top.get(0).getData());
        assertEquals("Ana", top.get(1).getNome());
        assertEquals("Carla", top.get(2).getNome());
    }

    @Test
    void linhaComCamposAMenosLancaSaveCorrompido() throws IOException {
        Path ficheiro = tempDir.resolve("faltam_campos.txt");
        Files.writeString(ficheiro, "# cabecalho\nAna;4;300;false\n", StandardCharsets.UTF_8);

        GestorHighscores gestor = new GestorHighscores(ficheiro.toString());
        assertThrows(SaveCorrompidoException.class, gestor::carregar);
    }

    @Test
    void valorVenceuInvalidoLancaSaveCorrompido() throws IOException {
        Path ficheiro = tempDir.resolve("venceu_invalido.txt");
        Files.writeString(ficheiro, "Ana;4;300;talvez;2026-12-01\n", StandardCharsets.UTF_8);

        GestorHighscores gestor = new GestorHighscores(ficheiro.toString());
        assertThrows(SaveCorrompidoException.class, gestor::carregar);
    }

    @Test
    void numeroInvalidoLancaSaveCorrompido() throws IOException {
        Path ficheiro = tempDir.resolve("numero_invalido.txt");
        Files.writeString(ficheiro, "Ana;quatro;300;false;2026-12-01\n", StandardCharsets.UTF_8);

        GestorHighscores gestor = new GestorHighscores(ficheiro.toString());
        assertThrows(SaveCorrompidoException.class, gestor::carregar);
    }
}
