package jogo;

import com.jme3.app.SimpleApplication;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.post.FilterPostProcessor;
import com.jme3.system.AppSettings;
import jogo.acoes.GestorAcoes;
import jogo.acoes.SistemaConstrucao;
import jogo.acoes.SistemaRecolha;
import jogo.appstate.CicloDiaNoiteAppState;
import jogo.appstate.CombateAppState;
import jogo.appstate.GameLogicAppState;
import jogo.appstate.HudAppState;
import jogo.appstate.InputAppState;
import jogo.appstate.InteractionAppState;
import jogo.appstate.PlayerAppState;
import jogo.appstate.RenderAppState;
import jogo.appstate.WorldAppState;
import jogo.crafting.CraftingManager;
import jogo.engine.GameRegistry;
import jogo.engine.RenderIndex;
import jogo.gameobject.character.HealerNpc;
import jogo.gameobject.character.Player;
import jogo.gameobject.character.VendorNpc;
import jogo.gameobject.ciclo.Fase;
import jogo.gameobject.ciclo.GestorFases;
import jogo.gameobject.ciclo.GestorFimDeJogo;
import jogo.gameobject.combate.AtaqueCorpoACorpo;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.gameobject.wave.GestorWaves;
import jogo.persistence.GestorHighscores;
import jogo.persistence.SaveData;
import jogo.persistence.SaveException;
import jogo.persistence.SaveManager;
import jogo.voxel.TerrenoVoxel;

/**
 * Ponto de entrada do jogo: cria o motor e liga os sistemas da camada de jogo
 * (jogador, combate, waves, ciclo dia/noite, crafting, construção, fim de jogo)
 * aos AppStates que os desenham e lhes dão input.
 */
public class Jogo extends SimpleApplication {

    /**
     * Arranca o jogo numa janela de 1280x720.
     *
     * @param args não são usados
     */
    public static void main(String[] args) {
        // LWJGL's legacy memory backend uses deprecated sun.misc.Unsafe APIs.
        // FFM is available on Java 25+; preserve explicit user backend choices.
        if (Runtime.version().feature() >= 25
                && System.getProperty("org.lwjgl.system.memoryBackend") == null) {
            System.setProperty("org.lwjgl.system.memoryBackend", "ffm");
        }
        Jogo app = new Jogo();
        // AWT dialogs conflict with LWJGL first-thread startup on macOS.
        boolean isMac = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT).contains("mac");
        app.setShowSettings(!isMac);
        AppSettings settings = new AppSettings(true);
        settings.setTitle("Test");
        settings.setWidth(1280);
        settings.setHeight(720);
        settings.setGammaCorrection(true); // enable sRGB gamma-correct rendering
        app.setSettings(settings);
        app.start();
    }

    private BulletAppState bulletAppState;
    private WorldAppState world;
    private GameRegistry registry;
    private InputAppState input;
    private PlayerAppState playerAppState;
    private TerrenoVoxel terreno;
    private GestorAcoes gestorAcoes;
    private SistemaConstrucao construcao;
    private GestorFases gestorFases;
    private GestorFimDeJogo fimDeJogo;
    private GameLogicAppState gameLogic;
    private CombateAppState combate;
    private CicloDiaNoiteAppState cicloDiaNoite;
    private SaveManager saveManager;
    private boolean npcCriado = false;

    @Override
    public void simpleInitApp() {
        // disable flyCam, we manage camera ourselves
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(false);
        setDisplayStatView(false); // as estatísticas do motor tapavam o HUD (F5 volta a mostrá-las)
        viewPort.setBackgroundColor(new ColorRGBA(0.6f, 0.75f, 1f, 1f)); // sky-like

        // Physics
        bulletAppState = new BulletAppState();
        stateManager.attach(bulletAppState);
        bulletAppState.setDebugEnabled(false); // toggle off later
        PhysicsSpace physicsSpace = bulletAppState.getPhysicsSpace();

        // AppStates (order matters a bit: input -> combat -> world -> render -> interaction -> player)
        input = new InputAppState();
        stateManager.attach(input);

        // Engine registry and render layers
        registry = new GameRegistry();
        RenderIndex renderIndex = new RenderIndex();

        // Jogador da camada de jogo: partilhado pelo movimento, combate, waves e HUD
        Player jogador = new Player();

        // Combate antes do mundo: um clique num inimigo é um ataque e não parte o bloco atrás dele
        AtaqueCorpoACorpo ataque = new AtaqueCorpoACorpo(jogador);
        combate = new CombateAppState(rootNode, cam, input, renderIndex, ataque);
        stateManager.attach(combate);

        world = new WorldAppState(rootNode, assetManager, physicsSpace, cam, input);
        stateManager.attach(world);

        stateManager.attach(new RenderAppState(rootNode, assetManager, registry, renderIndex));
        gameLogic = new GameLogicAppState(registry);
        stateManager.attach(gameLogic);
        InteractionAppState interacao = new InteractionAppState(rootNode, cam, input, renderIndex, world);
        stateManager.attach(interacao);

        // Ciclo dia/noite: o gestor (camada de jogo) decide a fase, o AppState trata das luzes e do céu
        gestorFases = new GestorFases();
        cicloDiaNoite = new CicloDiaNoiteAppState(gestorFases, world, input);
        stateManager.attach(cicloDiaNoite);

        // Waves: cada noite traz uma wave; os inimigos andam no terreno de voxels
        terreno = new TerrenoVoxel(world::getVoxelWorld);
        GestorWaves gestorWaves = new GestorWaves(registry, jogador, terreno);
        gestorFases.adicionarOuvinte(gestorWaves);
        gameLogic.adicionarSistema(gestorWaves);

        // Fim de jogo: morrer ou vencer o boss final regista o resultado no highscore e pausa o jogo
        fimDeJogo = new GestorFimDeJogo(jogador, gestorFases, new GestorHighscores("saves/highscores.txt"));
        gestorWaves.adicionarOuvinte(fimDeJogo);
        gameLogic.adicionarSistema(fimDeJogo);
        fimDeJogo.adicionarOuvinte(resultado -> pausarJogo(true));

        // Apanhar itens do chão (automático, ao passar por cima) e crafting/loja pelas teclas C, B e F
        SistemaRecolha recolha = new SistemaRecolha(registry, jogador);
        gameLogic.adicionarSistema(recolha);
        gestorAcoes = new GestorAcoes(jogador, new CraftingManager(), registry);
        interacao.setGestorAcoes(gestorAcoes);

        // Partir um bloco larga o seu material; E num bloco coloca o bloco escolhido com Q
        construcao = new SistemaConstrucao(jogador, registry);
        world.setConstrucao(construcao);
        interacao.setConstrucao(construcao);

        // Demo objects
        // Chest chest = new Chest();
        // chest.setPosition(26.5f, world.getRecommendedSpawnPosition().y - 2f, 26.5f);
        // registry.add(chest);

        playerAppState = new PlayerAppState(rootNode, assetManager, cam, input, physicsSpace, world, jogador);
        stateManager.attach(playerAppState);

        saveManager = new SaveManager("saves/savegame.txt");

        // Post-processing: SSAO for subtle contact shadows
        try {
            FilterPostProcessor fpp = new FilterPostProcessor(assetManager);
            Class<?> ssaoCls = Class.forName("com.jme3.post.ssao.SSAOFilter");
            Object ssao = ssaoCls.getConstructor(float.class, float.class, float.class, float.class)
                    .newInstance(2.1f, 0.6f, 0.5f, 0.02f); // radius, intensity, scale, bias
            // Add filter via reflection to avoid compile-time dependency
            java.lang.reflect.Method addFilter = FilterPostProcessor.class.getMethod("addFilter", Class.forName("com.jme3.post.Filter"));
            addFilter.invoke(fpp, ssao);
            viewPort.addProcessor(fpp);
        } catch (Exception e) {
            System.out.println("SSAO not available (effects module missing?): " + e.getMessage());
        }

        // HUD: mira, fase do dia/noite, wave, points, vida, arma e inventário
        HudAppState hud = new HudAppState(guiNode, assetManager, gestorFases, gestorWaves, jogador, ataque);
        stateManager.attach(hud);
        hud.setConstrucao(construcao);
        recolha.adicionarOuvinte(hud);
        gestorAcoes.adicionarOuvinte(hud);
        construcao.adicionarOuvinte(hud);
        fimDeJogo.adicionarOuvinte(hud);
    }

    @Override
    public void simpleUpdate(float tpf) {
        // Só no 1.º frame: o mundo já foi construído e o spawn já é o verdadeiro
        if (!npcCriado) {
            var spawn = world.getRecommendedSpawnPosition();

            // Vendedor aliado (Miguel - Semana 3)
            VendorNpc vendedor = new VendorNpc();
            vendedor.setPosition(spawn.x - 3, spawn.y - 2, spawn.z);
            registry.add(vendedor);

            // 2.o aliado: Curandeiro (Miguel - Semana 4)
            HealerNpc curandeiro = new HealerNpc(playerAppState.getPlayer(), terreno);
            curandeiro.setPosition(spawn.x + 3, spawn.y - 2, spawn.z);
            registry.add(curandeiro);

            // Itens de teste (Miguel - Semana 1)
            HealthPotion potion = new HealthPotion(50);
            potion.setPosition(spawn.x + 1, spawn.y - 2, spawn.z + 1);
            registry.add(potion);

            WoodItem wood = new WoodItem(5);
            wood.setPosition(spawn.x - 1, spawn.y - 2, spawn.z + 1);
            registry.add(wood);

            StoneItem stone = new StoneItem(10);
            stone.setPosition(spawn.x, spawn.y - 2, spawn.z + 2);
            registry.add(stone);

            npcCriado = true;
        }

        // Depois do fim do jogo só conta o R (jogar outra vez); o resto fica parado
        if (fimDeJogo.isAcabado()) {
            if (input.consumeRespawnRequested()) {
                fimDeJogo.recomecar();
                playerAppState.renascer();
                pausarJogo(false);
            }
            return;
        }

        if (input != null) {
            if (input.consumeNextRecipeRequested()) gestorAcoes.proximaReceita();
            if (input.consumeNextOfferRequested()) gestorAcoes.proximoArtigo();
            if (input.consumeConfirmRequested()) gestorAcoes.confirmar();
            if (input.consumeNextBlockRequested()) construcao.proximoBloco();
            if (input.consumeDrinkPotionRequested()) gestorAcoes.beberPocao();
        }

        if (input != null && input.consumeSaveRequested()) {
            try {
                Player p = playerAppState.getPlayer();
                Vector3f pos = playerAppState.getPlayerWorldPosition();
                p.setPosition(pos.x, pos.y, pos.z);
                long seed = (world != null && world.getVoxelWorld() != null)
                        ? world.getVoxelWorld().getSeed()
                        : 0L;
                // A noite N traz a wave N, por isso o numero do ciclo e tambem o numero da wave
                saveManager.guardarJogo(p, seed, gestorFases.getNumero(),
                        gestorFases.getFase().name(), gestorFases.getTempoNaFase());
                System.out.println("[Save] Jogo guardado com sucesso em saves/savegame.txt (seed=" + seed + ")");
            } catch (SaveException e) {
                System.err.println("[Save] Erro ao guardar: " + e.getMessage());
            }
        }

        if (input != null && input.consumeLoadRequested()) {
            try {
                SaveData data = saveManager.carregarDados();
                Player p = playerAppState.getPlayer();
                saveManager.aplicarAoJogador(p, data);
                playerAppState.teleportTo(new Vector3f(data.getPlayerX(), data.getPlayerY(), data.getPlayerZ()));
                Fase faseCarregada = "NOITE".equalsIgnoreCase(data.getFase()) ? Fase.NOITE : Fase.DIA;
                gestorFases.restaurarEstado(faseCarregada, data.getWave(), data.getTempoFase());
                System.out.println("[Load] Jogo carregado com sucesso (wave " + data.getWave() + ", fase " + faseCarregada + ")");
            } catch (SaveException e) {
                System.err.println("[Load] Erro ao carregar save: " + e.getMessage());
            }
        }
    }

    /**
     * Pausa (ou retoma) o jogo: a lógica dos objetos e das waves, o ciclo dia/noite,
     * o combate e o movimento do jogador. O HUD continua a ser desenhado.
     */
    private void pausarJogo(boolean pausar) {
        gameLogic.setEnabled(!pausar);
        cicloDiaNoite.setEnabled(!pausar);
        combate.setEnabled(!pausar);
        playerAppState.setEnabled(!pausar);
    }
}
