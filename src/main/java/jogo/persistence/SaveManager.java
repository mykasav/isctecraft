package jogo.persistence;

import jogo.framework.math.Vec3;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.BarricadeItem;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.HunterSpear;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.MeleeWeapon;
import jogo.gameobject.item.MonsterFangItem;
import jogo.gameobject.item.NightEssenceItem;
import jogo.gameobject.item.ReinforcedSword;
import jogo.gameobject.item.Stackable;
import jogo.gameobject.item.StoneAxe;
import jogo.gameobject.item.SandItem;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.gameobject.item.WoodenSword;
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
 * <p>
 * Cada item do inventario e guardado como {@code Tipo:valor}, em que o valor depende
 * do tipo de item: quantidade para itens {@link Stackable}, durabilidade restante para
 * armas ({@link MeleeWeapon}) e quantidade de cura para pocoes ({@link HealthPotion}).
 * </p>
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
     * Os points (total e saldo) sao lidos diretamente do jogador.
     *
     * @param player    instancia do jogador atual (posicao, vida, points e inventario)
     * @param seed      semente do mundo atual
     * @param wave      numero da noite/wave atual
     * @param fase      fase atual do ciclo dia/noite
     * @param tempoFase tempo decorrido na fase atual
     * @throws SaveException se o jogador for nulo, houver um item desconhecido ou falhar a escrita
     */
    public void guardarJogo(Player player, long seed, int wave, String fase, float tempoFase) throws SaveException {
        if (player == null) {
            throw new SaveException("Nao e possivel guardar: jogador nulo.");
        }

        List<String> itens = new ArrayList<>();
        for (Item item : player.getInventory().getItems()) {
            itens.add(serializarItem(item));
        }

        Vec3 pos = player.getPosition();
        SaveData data = new SaveData(seed, wave, fase, tempoFase,
                pos.x, pos.y, pos.z, player.getHealth(),
                player.getTotalScore(), player.getPointsBalance(), itens);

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
            writer.println("pontosTotal=" + data.getPontosTotal());
            writer.println("pontosSaldo=" + data.getPontosSaldo());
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
            int pontosTotal = Integer.parseInt(obterCampoObrigatorio(campos, "pontosTotal"));
            int pontosSaldo = Integer.parseInt(obterCampoObrigatorio(campos, "pontosSaldo"));

            if (vida < 0 || wave < 0 || pontosTotal < 0 || pontosSaldo < 0) {
                throw new SaveCorrompidoException("Valores negativos invalidos no ficheiro de save.");
            }
            if (pontosSaldo > pontosTotal) {
                throw new SaveCorrompidoException("O saldo de points nao pode ser maior do que a pontuacao total.");
            }
            if (!"DIA".equalsIgnoreCase(fase) && !"NOITE".equalsIgnoreCase(fase)) {
                throw new SaveCorrompidoException("Fase desconhecida no save: " + fase);
            }

            List<String> itens = new ArrayList<>();
            String invRaw = campos.getOrDefault("inventario", "");
            if (!invRaw.isEmpty()) {
                for (String token : invRaw.split(";")) {
                    if (!token.trim().isEmpty()) {
                        itens.add(token.trim());
                    }
                }
            }

            return new SaveData(seed, wave, fase, tempoFase, playerX, playerY, playerZ,
                    vida, pontosTotal, pontosSaldo, itens);
        } catch (NumberFormatException e) {
            throw new SaveCorrompidoException("Valor numerico corrompido no ficheiro de save.", e);
        }
    }

    /**
     * Aplica a posicao, a vida, os points e os itens carregados a uma instancia de {@link Player}.
     * <p>
     * Os itens sao todos validados antes de o inventario ser alterado: se algum for
     * invalido, o jogador fica exatamente como estava.
     * </p>
     *
     * @param player jogador a atualizar
     * @param data   dados carregados do ficheiro de save
     * @throws SaveCorrompidoException se algum item for desconhecido ou invalido, ou exceder o inventario
     */
    public void aplicarAoJogador(Player player, SaveData data) throws SaveCorrompidoException {
        if (player == null || data == null) {
            throw new IllegalArgumentException("Jogador e SaveData nao podem ser nulos.");
        }

        List<Item> itens = new ArrayList<>();
        for (String token : data.getItensInventario()) {
            itens.add(criarItem(token));
        }

        Inventory inv = player.getInventory();
        if (itens.size() > inv.getCapacity()) {
            throw new SaveCorrompidoException("O save contem mais itens ("
                    + itens.size() + ") do que a capacidade do inventario (" + inv.getCapacity() + ").");
        }

        player.setPosition(data.getPlayerX(), data.getPlayerY(), data.getPlayerZ());
        player.setHealth(data.getVida());
        player.restaurarPontos(data.getPontosTotal(), data.getPontosSaldo());

        inv.clear();
        for (Item item : itens) {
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

    /**
     * Converte um item no texto guardado no ficheiro ({@code Tipo:valor}).
     */
    private String serializarItem(Item item) throws SaveException {
        String tipo = item.getClass().getSimpleName();
        if (item instanceof Stackable stackable) {
            return tipo + ":" + stackable.getQuantity();
        } else if (item instanceof MeleeWeapon arma) {
            return tipo + ":" + arma.getDurability();
        } else if (item instanceof HealthPotion pocao) {
            return tipo + ":" + pocao.getHealAmount();
        }
        throw new SaveException("Nao e possivel guardar o item '" + item.getName()
                + "': o tipo " + tipo + " nao e suportado pelo save.");
    }

    /**
     * Reconstroi um item a partir do texto guardado ({@code Tipo} ou {@code Tipo:valor}).
     */
    private Item criarItem(String token) throws SaveCorrompidoException {
        String[] partes = token.split(":", 2);
        String tipo = partes[0].trim();
        Integer valor = null;
        if (partes.length == 2) {
            try {
                valor = Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                throw new SaveCorrompidoException("Valor invalido para o item '" + token + "'.", e);
            }
            if (valor < 1) {
                throw new SaveCorrompidoException("O valor do item '" + token + "' tem de ser pelo menos 1.");
            }
        }

        return switch (tipo) {
            case "WoodItem" -> valor != null ? new WoodItem(valor) : new WoodItem();
            case "StoneItem" -> valor != null ? new StoneItem(valor) : new StoneItem();
            case "SandItem" -> valor != null ? new SandItem(valor) : new SandItem();
            case "BarricadeItem" -> valor != null ? new BarricadeItem(valor) : new BarricadeItem();
            case "MonsterFangItem" -> valor != null ? new MonsterFangItem(valor) : new MonsterFangItem();
            case "NightEssenceItem" -> valor != null ? new NightEssenceItem(valor) : new NightEssenceItem();
            case "HealthPotion" -> valor != null ? new HealthPotion(valor) : new HealthPotion();
            case "WoodenSword" -> comDurabilidade(new WoodenSword(), valor);
            case "StoneAxe" -> comDurabilidade(new StoneAxe(), valor);
            case "HunterSpear" -> comDurabilidade(new HunterSpear(), valor);
            case "ReinforcedSword" -> comDurabilidade(new ReinforcedSword(), valor);
            default -> throw new SaveCorrompidoException("Tipo de item desconhecido no save: " + tipo);
        };
    }

    /**
     * Gasta a durabilidade de uma arma nova ate ficar com o valor guardado.
     */
    private MeleeWeapon comDurabilidade(MeleeWeapon arma, Integer durabilidade) throws SaveCorrompidoException {
        if (durabilidade == null) {
            return arma;
        }
        if (durabilidade > arma.getDurability()) {
            throw new SaveCorrompidoException("Durabilidade " + durabilidade + " invalida para "
                    + arma.getName() + " (maximo " + arma.getDurability() + ").");
        }
        while (arma.getDurability() > durabilidade) {
            arma.consumeDurability();
        }
        return arma;
    }
}
