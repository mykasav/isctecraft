package jogo.persistence;

import jogo.gameobject.character.Player;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.WoodItem;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Demonstracao independente do sistema de Save/Load e tratamento de excecoes.
 */
public class SaveDemo {

    public static void main(String[] args) {
        System.out.println("=== Demo Save/Load v1 ===");

        try {
            SaveManager manager = new SaveManager("saves/demo_save.txt");
            Player jogador = new Player();
            jogador.setPosition(12.5f, 8.0f, -4.2f);
            jogador.setHealth(85);
            jogador.getInventory().addItem(new WoodItem());
            jogador.getInventory().addItem(new HealthPotion());

            manager.guardarJogo(jogador, 12345L, 3, "NOITE", 45.5f, 250);
            System.out.println("1) Save gravado com sucesso.");

            SaveData carregado = manager.carregarDados();
            Player jogadorCarregado = new Player();
            manager.aplicarAoJogador(jogadorCarregado, carregado);
            System.out.println("2) Save carregado: wave=" + carregado.getWave()
                    + ", pos=" + jogadorCarregado.getPosition()
                    + ", vida=" + jogadorCarregado.getHealth()
                    + ", itens=" + jogadorCarregado.getInventory().getItems().size());
        } catch (Exception e) {
            System.err.println("Erro inesperado no teste valido: " + e.getMessage());
        }

        // Teste ficheiro em falta
        try {
            SaveManager inexistente = new SaveManager("saves/nao_existe.txt");
            inexistente.carregarDados();
        } catch (SaveException e) {
            System.out.println("3) Excecao esperada (ficheiro em falta): " + e.getMessage());
        }

        // Teste ficheiro corrompido
        try {
            File corrompido = new File("saves/corrompido.txt");
            corrompido.getParentFile().mkdirs();
            try (PrintWriter pw = new PrintWriter(corrompido, StandardCharsets.UTF_8)) {
                pw.println("seed=abc_invalido");
                pw.println("linha_sem_igual");
            }
            SaveManager mgrCorrompido = new SaveManager(corrompido);
            mgrCorrompido.carregarDados();
        } catch (SaveCorrompidoException e) {
            System.out.println("4) Excecao esperada (ficheiro corrompido): " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erro inesperado: " + e.getMessage());
        }
    }
}
