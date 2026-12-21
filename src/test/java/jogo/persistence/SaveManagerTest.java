package jogo.persistence;

import jogo.gameobject.character.Player;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.gameobject.item.WoodenSword;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaveManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void guardarECarregarDadosComSucesso() throws SaveException {
        Path ficheiro = tempDir.resolve("save_valido.txt");
        SaveManager manager = new SaveManager(ficheiro.toFile());

        SaveData original = new SaveData(
                12345L,
                3,
                "NOITE",
                45.5f,
                10.0f, 20.0f, -5.0f,
                80,
                500,
                200,
                List.of("WoodItem:5", "StoneItem:2", "HealthPotion:25")
        );

        manager.guardarDados(original);
        SaveData carregado = manager.carregarDados();

        assertEquals(12345L, carregado.getSeed());
        assertEquals(3, carregado.getWave());
        assertEquals("NOITE", carregado.getFase());
        assertEquals(45.5f, carregado.getTempoFase(), 0.001f);
        assertEquals(10.0f, carregado.getPlayerX(), 0.001f);
        assertEquals(20.0f, carregado.getPlayerY(), 0.001f);
        assertEquals(-5.0f, carregado.getPlayerZ(), 0.001f);
        assertEquals(80, carregado.getVida());
        assertEquals(500, carregado.getPontosTotal());
        assertEquals(200, carregado.getPontosSaldo());
        assertEquals(List.of("WoodItem:5", "StoneItem:2", "HealthPotion:25"), carregado.getItensInventario());
    }

    @Test
    void guardarEAplicarAoJogador() throws Exception {
        Path ficheiro = tempDir.resolve("save_player.txt");
        SaveManager manager = new SaveManager(ficheiro.toFile());

        Player origem = new Player();
        origem.setPosition(12.0f, 4.0f, -8.0f);
        origem.setHealth(65);
        origem.restaurarPontos(300, 150);
        origem.getInventory().addItem(new WoodItem(4));
        origem.getInventory().addItem(new StoneItem(3));
        origem.getInventory().addItem(new HealthPotion(30));

        WoodenSword espada = new WoodenSword();
        espada.consumeDurability();
        int durabilidadeEsperada = espada.getDurability();
        origem.getInventory().addItem(espada);

        manager.guardarJogo(origem, 999L, 2, "DIA", 12.5f);

        SaveData carregado = manager.carregarDados();
        Player destino = new Player();
        manager.aplicarAoJogador(destino, carregado);

        assertEquals(12.0f, destino.getPosition().x, 0.001f);
        assertEquals(4.0f, destino.getPosition().y, 0.001f);
        assertEquals(-8.0f, destino.getPosition().z, 0.001f);
        assertEquals(65, destino.getHealth());
        assertEquals(300, destino.getTotalScore());
        assertEquals(150, destino.getPointsBalance());
        assertEquals(4, destino.getInventory().getItems().size());

        WoodenSword espadaCarregada = (WoodenSword) destino.getInventory().getItems().get(3);
        assertEquals(durabilidadeEsperada, espadaCarregada.getDurability());
    }

    @Test
    void carregarFicheiroInexistenteLancaExcecao() {
        Path inexistente = tempDir.resolve("nao_existe.txt");
        SaveManager manager = new SaveManager(inexistente.toFile());

        assertThrows(SaveException.class, manager::carregarDados);
    }

    @Test
    void carregarFicheiroSemIgualLancaSaveCorrompido() throws IOException {
        Path corrompido = tempDir.resolve("sem_igual.txt");
        Files.writeString(corrompido, "isto_nao_tem_igual\n", StandardCharsets.UTF_8);

        SaveManager manager = new SaveManager(corrompido.toFile());
        assertThrows(SaveCorrompidoException.class, manager::carregarDados);
    }

    @Test
    void carregarComSaldoMaiorQueTotalLancaSaveCorrompido() throws IOException {
        Path corrompido = tempDir.resolve("saldo_invalido.txt");
        String conteudo = """
                seed=1
                wave=1
                fase=DIA
                tempoFase=0
                playerX=0
                playerY=0
                playerZ=0
                vida=100
                pontosTotal=50
                pontosSaldo=100
                inventario=
                """;
        Files.writeString(corrompido, conteudo, StandardCharsets.UTF_8);

        SaveManager manager = new SaveManager(corrompido.toFile());
        assertThrows(SaveCorrompidoException.class, manager::carregarDados);
    }

    @Test
    void carregarComFaseInvalidaLancaSaveCorrompido() throws IOException {
        Path corrompido = tempDir.resolve("fase_invalida.txt");
        String conteudo = """
                seed=1
                wave=1
                fase=TARDE
                tempoFase=0
                playerX=0
                playerY=0
                playerZ=0
                vida=100
                pontosTotal=10
                pontosSaldo=10
                inventario=
                """;
        Files.writeString(corrompido, conteudo, StandardCharsets.UTF_8);

        SaveManager manager = new SaveManager(corrompido.toFile());
        assertThrows(SaveCorrompidoException.class, manager::carregarDados);
    }

    @Test
    void aplicarItemDesconhecidoNaoAlteraJogador() {
        Path ficheiro = tempDir.resolve("item_invalido.txt");
        SaveManager manager = new SaveManager(ficheiro.toFile());

        Player player = new Player();
        player.setHealth(90);

        SaveData dadosInvalidos = new SaveData(
                1L, 1, "DIA", 0f,
                5f, 5f, 5f, 20, 100, 50,
                List.of("ItemQueNaoExiste:1")
        );

        assertThrows(SaveCorrompidoException.class, () -> manager.aplicarAoJogador(player, dadosInvalidos));
        assertEquals(90, player.getHealth());
    }
}
