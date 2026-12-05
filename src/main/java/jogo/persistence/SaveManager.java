package jogo.persistence;

import jogo.framework.math.Vec3;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.inventory.Inventory;
import jogo.inventory.InventoryFullException;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Gere a gravacao e o carregamento do estado do jogo em ficheiro de texto.
 */
public class SaveManager {

    private final File saveFile;

    /**
     * Constroi um gestor de saves apontando para o ficheiro indicado.
     *
     * @param saveFile ficheiro onde o estado do jogo sera guardado e lido
     */
    public SaveManager(File saveFile) {
        if (saveFile == null) {
            throw new IllegalArgumentException("O ficheiro de save nao pode ser nulo.");
        }
        this.saveFile = saveFile;
    }

    /**
     * Constroi um gestor de saves a partir do caminho em texto.
     *
     * @param caminhoFicheiro caminho do ficheiro (ex.: "saves/savegame.txt")
     */
    public SaveManager(String caminhoFicheiro) {
        if (caminhoFicheiro == null || caminhoFicheiro.isBlank()) {
            throw new IllegalArgumentException("O caminho do ficheiro nao pode ser vazio.");
        }
        this.saveFile = new File(caminhoFicheiro);
    }

    /**
     * Extrai os dados relevantes do jogador e da sessao atual e grava em disco.
     *
     * @param player    instancia do jogador atual (posicao, vida e inventario)
     * @param seed      semente do mundo atual
     * @param wave      numero da onda atual
     * @param fase      fase atual do ciclo dia/noite
     * @param tempoFase tempo decorrido na fase atual
     * @param pontos    pontuacao atual do jogador
     * @throws SaveException se ocorrer algum erro de escrita no ficheiro
     */
    public void guardarJogo(Player player, long seed, int wave, String fase, float tempoFase, int pontos) throws SaveException {
        if (player == null) {
            throw new SaveException("Nao e possivel guardar: jogador nulo.");
        }

        List<String> nomesItens = new ArrayList<>();
        for (Item item : player.getInventory().getItems()) {
            nomesItens.add(item.getClass().getSimpleName());
        }

        Vec3 pos = player.getPosition();
        SaveData data = new SaveData(seed, wave, fase, tempoFase,
                pos.x, pos.y, pos.z, player.getHealth(), pontos, nomesItens);

        guardarDados(data);
    }

    /**
     * Escreve um objeto {@link SaveData} no ficheiro em formato chave=valor usando PrintWriter.
     *
     * @param data dados da sessao a gravar
     * @throws SaveException se ocorrer erro ao escrever o ficheiro
     */
    public void guardarDados(SaveData data) throws SaveException {
        if (data == null) {
            throw new SaveException("Os dados de save nao podem ser nulos.");
        }

        File pastaPai = saveFile.getParentFile();
        if (pastaPai != null && !pastaPai.exists()) {
            pastaPai.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(saveFile, StandardCharsets.UTF_8)) {
            writer.println("# IscteCraft Save File v1");
            writer.println("seed=" + data.getSeed());
            writer.println("wave=" + data.getWave());
            writer.println("fase=" + (data.getFase() != null ? data.getFase() : "DIA"));
            writer.println("tempoFase=" + data.getTempoFase());
            writer.println("playerX=" + data.getPlayerX());
            writer.println("playerY=" + data.getPlayerY());
            writer.println("playerZ=" + data.getPlayerZ());
            writer.println("vida=" + data.getVida());
            writer.println("pontos=" + data.getPontos());
            writer.println("inventario=" + String.join(";", data.getItensInventario()));
        } catch (IOException e) {
            throw new SaveException("Erro ao gravar o ficheiro de save: " + saveFile.getPath(), e);
        }
    }

    /**
     * Le o ficheiro de save linha a linha usando Scanner e devolve os dados validados.
     *
     * @return objeto {@link SaveData} com o estado carregado
     * @throws SaveException se o ficheiro nao existir ou estiver corrompido
     */
    public SaveData carregarDados() throws SaveException {
        if (!saveFile.exists()) {
            throw new SaveException("Ficheiro de save nao encontrado: " + saveFile.getPath());
        }

        Map<String, String> campos = new HashMap<>();

        try (Scanner scanner = new Scanner(saveFile, StandardCharsets.UTF_8)) {
            int numLinha = 0;
            while (scanner.hasNextLine()) {
                numLinha++;
                String linha = scanner.nextLine().trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                int sep = linha.indexOf('=');
                if (sep <= 0) {
                    throw new SaveCorrompidoException("Linha invalida (sem '=') na linha " + numLinha + ": " + linha);
                }
                String chave = linha.substring(0, sep).trim();
                String valor = linha.substring(sep + 1).trim();
                campos.put(chave, valor);
            }
        } catch (FileNotFoundException e) {
            throw new SaveException("Ficheiro de save nao encontrado: " + saveFile.getPath(), e);
        } catch (IOException e) {
            throw new SaveException("Erro de leitura no ficheiro de save: " + saveFile.getPath(), e);
        }

        try {
            long seed = Long.parseLong(obterCampoObrigatorio(campos, "seed"));
            int wave = Integer.parseInt(obterCampoObrigatorio(campos, "wave"));
            String fase = obterCampoObrigatorio(campos, "fase");
            float tempoFase = Float.parseFloat(obterCampoObrigatorio(campos, "tempoFase"));
            float playerX = Float.parseFloat(obterCampoObrigatorio(campos, "playerX"));
            float playerY = Float.parseFloat(obterCampoObrigatorio(campos, "playerY"));
            float playerZ = Float.parseFloat(obterCampoObrigatorio(campos, "playerZ"));
            int vida = Integer.parseInt(obterCampoObrigatorio(campos, "vida"));
            int pontos = Integer.parseInt(obterCampoObrigatorio(campos, "pontos"));

            if (vida < 0 || wave < 0 || pontos < 0) {
                throw new SaveCorrompidoException("Valores negativos invalidos no ficheiro de save.");
            }

            List<String> itens = new ArrayList<>();
            String invRaw = campos.getOrDefault("inventario", "");
            if (!invRaw.isEmpty()) {
                String[] tokens = invRaw.split(";");
                for (String token : tokens) {
                    if (!token.trim().isEmpty()) {
                        itens.add(token.trim());
                    }
                }
            }

            return new SaveData(seed, wave, fase, tempoFase, playerX, playerY, playerZ, vida, pontos, itens);
        } catch (NumberFormatException e) {
            throw new SaveCorrompidoException("Valor numerico corrompido no ficheiro de save.", e);
        }
    }

    /**
     * Aplica a posicao, a vida e os itens carregados a uma instancia de {@link Player}.
     *
     * @param player jogador a atualizar
     * @param data   dados carregados do ficheiro de save
     * @throws SaveCorrompidoException se algum item desconhecido existir ou exceder o inventario
     */
    public void aplicarAoJogador(Player player, SaveData data) throws SaveCorrompidoException {
        if (player == null || data == null) {
            throw new IllegalArgumentException("Jogador e SaveData nao podem ser nulos.");
        }

        player.setPosition(data.getPlayerX(), data.getPlayerY(), data.getPlayerZ());
        player.setHealth(data.getVida());

        Inventory inv = player.getInventory();
        inv.clear();

        for (String nomeItem : data.getItensInventario()) {
            Item item = criarItemPorNome(nomeItem);
            try {
                inv.addItem(item);
            } catch (InventoryFullException e) {
                throw new SaveCorrompidoException("O save contem mais itens do que a capacidade do inventario.", e);
            }
        }
    }

    private String obterCampoObrigatorio(Map<String, String> campos, String chave) throws SaveCorrompidoException {
        String valor = campos.get(chave);
        if (valor == null || valor.isEmpty()) {
            throw new SaveCorrompidoException("Campo obrigatorio em falta no save: " + chave);
        }
        return valor;
    }

    private Item criarItemPorNome(String nomeClasse) throws SaveCorrompidoException {
        if ("WoodItem".equals(nomeClasse)) {
            return new WoodItem();
        } else if ("StoneItem".equals(nomeClasse)) {
            return new StoneItem();
        } else if ("HealthPotion".equals(nomeClasse)) {
            return new HealthPotion();
        } else {
            throw new SaveCorrompidoException("Tipo de item desconhecido no save: " + nomeClasse);
        }
    }
}
