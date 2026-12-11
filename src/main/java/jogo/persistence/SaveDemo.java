package jogo.persistence;

import jogo.gameobject.character.Player;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.WoodItem;
import jogo.gameobject.item.WoodenSword;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Demonstracao independente do sistema de Save/Load e tratamento de excecoes.
 */
public class SaveDemo {

    /**
     * Corre os cenarios de teste do Save/Load (correr com {@code -ea} para ativar as verificacoes).
     *
     * @param args nao usados
     */
    public static void main(String[] args) {
        System.out.println("=== Demo Save/Load v1 ===");

        try {
            SaveManager manager = new SaveManager("saves/demo_save.txt");
            Player jogador = new Player();
            jogador.setPosition(12.5f, 8.0f, -4.2f);
            jogador.setHealth(85);
            jogador.addPoints(250);
            jogador.spendPoints(100);
            jogador.getInventory().addItem(new WoodItem(5));
            jogador.getInventory().addItem(new HealthPotion(50));
            WoodenSword espada = new WoodenSword();
            espada.consumeDurability();
            espada.consumeDurability();
            jogador.getInventory().addItem(espada);

            manager.guardarJogo(jogador, 12345L, 3, "NOITE", 45.5f);
            System.out.println("1) Save gravado com sucesso.");

            SaveData carregado = manager.carregarDados();
            Player jogadorCarregado = new Player();
            manager.aplicarAoJogador(jogadorCarregado, carregado);
            System.out.println("2) Save carregado: wave=" + carregado.getWave()
                    + ", pos=(" + jogadorCarregado.getPosition().x + ", " + jogadorCarregado.getPosition().y
                    + ", " + jogadorCarregado.getPosition().z + ")"
                    + ", vida=" + jogadorCarregado.getHealth()
                    + ", pontos=" + jogadorCarregado.getTotalScore() + "/" + jogadorCarregado.getPointsBalance());
            for (Item item : jogadorCarregado.getInventory().getItems()) {
                System.out.println("   - " + item);
            }

            assert jogadorCarregado.getTotalScore() == 250 : "pontuacao total";
            assert jogadorCarregado.getPointsBalance() == 150 : "saldo";
            assert jogadorCarregado.getInventory().countItem("Madeira") == 5 : "quantidade de madeira";
            assert ((WoodenSword) jogadorCarregado.getInventory().getItems().get(2)).getDurability()
                    == espada.getDurability() : "durabilidade da espada";
            assert ((HealthPotion) jogadorCarregado.getInventory().getItems().get(1)).getHealAmount() == 50 : "cura";
            System.out.println("   Quantidades, durabilidade, cura e points restaurados corretamente.");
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

        // Teste item desconhecido: o jogador nao pode ficar alterado
        try {
            File estranho = new File("saves/item_desconhecido.txt");
            try (PrintWriter pw = new PrintWriter(estranho, StandardCharsets.UTF_8)) {
                pw.println("seed=1");
                pw.println("wave=1");
                pw.println("fase=DIA");
                pw.println("tempoFase=0");
                pw.println("playerX=0");
                pw.println("playerY=0");
                pw.println("playerZ=0");
                pw.println("vida=100");
                pw.println("pontosTotal=0");
                pw.println("pontosSaldo=0");
                pw.println("inventario=WoodItem:3;ArcoLaser:1");
            }
            Player jogador = new Player();
            jogador.getInventory().addItem(new WoodItem(7));
            SaveManager mgr = new SaveManager(estranho);
            try {
                mgr.aplicarAoJogador(jogador, mgr.carregarDados());
            } catch (SaveCorrompidoException e) {
                System.out.println("5) Excecao esperada (item desconhecido): " + e.getMessage());
            }
            assert jogador.getInventory().countItem("Madeira") == 7 : "o inventario nao devia ter mudado";
            System.out.println("   Inventario do jogador ficou intacto.");
        } catch (Exception e) {
            System.err.println("Erro inesperado: " + e.getMessage());
        }
    }
}
