package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import jogo.acoes.SistemaConstrucao;
import jogo.gameobject.item.TipoBloco;
import jogo.voxel.VoxelWorld;

import java.util.Random;

public class WorldAppState extends BaseAppState {

    private final Node rootNode;
    private final AssetManager assetManager;
    private final PhysicsSpace physicsSpace;
    private final Camera cam;
    private final InputAppState input;
    private PlayerAppState playerAppState;
    private float sandUpdateTimer = 0f;
    private static final float SAND_UPDATE_INTERVAL = 0.2f;

    // world root for easy cleanup
    private Node worldNode;
    private VoxelWorld voxelWorld;
    private com.jme3.math.Vector3f spawnPosition;
    private float waterTimer = 0f;
    private AmbientLight ambient;
    private DirectionalLight sun;
    private SistemaConstrucao construcao;      // camada de jogo: materiais largados e blocos colocados
    private final Random randomRelva = new Random();
    /** Raio e altura do corpo do jogador (os do BetterCharacterControl): não se coloca um bloco lá dentro. */
    private static final float RAIO_JOGADOR = 0.42f;
    private static final float ALTURA_JOGADOR = 1.8f;

    public WorldAppState(Node rootNode, AssetManager assetManager, PhysicsSpace physicsSpace, Camera cam, InputAppState input) {
        this.rootNode = rootNode;
        this.assetManager = assetManager;
        this.physicsSpace = physicsSpace;
        this.cam = cam;
        this.input = input;
    }

    public void registerPlayerAppState(PlayerAppState playerAppState) {
        this.playerAppState = playerAppState;
    }

    /** @param construcao quem recebe o material dos blocos partidos (pode ser null: não larga nada) */
    public void setConstrucao(SistemaConstrucao construcao) {
        this.construcao = construcao;
    }

    @Override
    protected void initialize(Application app) {
        worldNode = new Node("World");
        rootNode.attachChild(worldNode);

        // Lighting
        ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.White.mult(0.20f)); // slightly increased ambient
        worldNode.addLight(ambient);

        sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-0.35f, -1.3f, -0.25f).normalizeLocal()); // more top-down to reduce harsh contrast
        sun.setColor(ColorRGBA.White.mult(0.85f)); // slightly dimmer sun
        worldNode.addLight(sun);

        // Voxel world 16x16x16 (reduced size for simplicity)
        voxelWorld = new VoxelWorld(assetManager, 320, 32, 320);
        voxelWorld.generateLayers();
        voxelWorld.buildMeshes();
        voxelWorld.clearAllDirtyFlags();
        worldNode.attachChild(voxelWorld.getNode());
        voxelWorld.buildPhysics(physicsSpace);

        // compute recommended spawn
        spawnPosition = voxelWorld.getRecommendedSpawn();
    }

    public com.jme3.math.Vector3f getRecommendedSpawnPosition() {
        return spawnPosition != null ? spawnPosition.clone() : new com.jme3.math.Vector3f(25.5f, 12f, 25.5f);
    }

    public VoxelWorld getVoxelWorld() {
        return voxelWorld;
    }

    /** Sun light, driven by the day/night cycle (null before initialize). */
    public DirectionalLight getSun() {
        return sun;
    }

    /** Ambient light, driven by the day/night cycle (null before initialize). */
    public AmbientLight getAmbientLight() {
        return ambient;
    }

    @Override
    public void update(float tpf) {
        if (input != null && input.isMouseCaptured() && input.consumeBreakRequested()) {
            var hit = voxelWorld.pickFirstSolid(cam, 6f); // reach distance ~6
            hit.ifPresent(cell -> {
                TipoBloco material = voxelWorld.getPalette().get(voxelWorld.getBlock(cell.x, cell.y, cell.z)).getTipoBloco();
                if (voxelWorld.breakAt(cell.x, cell.y, cell.z)) {
                    voxelWorld.rebuildDirtyChunks(physicsSpace);
                    playerAppState.refreshPhysics();
                    largarMaterial(material, cell.x, cell.z);
                }
            });
        }
        if (input != null && input.consumeToggleShadingRequested()) {
            voxelWorld.toggleRenderDebug();
        }

        sandUpdateTimer += tpf;

        if (sandUpdateTimer >= SAND_UPDATE_INTERVAL) {
            sandUpdateTimer = 0f;

            voxelWorld.updateSandPhysics();
            voxelWorld.atualizarRelva(randomRelva);
            voxelWorld.rebuildDirtyChunks(physicsSpace);
            playerAppState.refreshPhysics();
        }



        waterTimer += tpf;

        if (waterTimer >= 0.35f) {

            voxelWorld.rebuildDirtyChunks(physicsSpace);
            voxelWorld.updateWaterPhysics();

            waterTimer = 0f;
        }
    }

    /** O material de um bloco partido cai no chão da coluna, para o jogador o apanhar. */
    private void largarMaterial(TipoBloco material, int x, int z) {
        if (material == null || construcao == null) {
            return;
        }
        int chao = voxelWorld.getTopGroundY(x, z);
        construcao.largarMaterial(material, x + 0.5f, chao + 1.2f, z + 0.5f);
    }

    /**
     * Põe um bloco na célula dada, se ela não estiver ocupada pelo jogador.
     *
     * @param cell onde pôr o bloco
     * @param tipo que bloco pôr
     * @return true se o pôs
     */
    public boolean colocarBlocoEm(VoxelWorld.Vector3i cell, TipoBloco tipo) {
        if (playerAppState != null && ocupadaPeloJogador(cell)) {
            return false;
        }
        voxelWorld.setBlock(cell.x, cell.y, cell.z, voxelWorld.getPalette().idDe(tipo));
        voxelWorld.rebuildDirtyChunks(physicsSpace);
        if (playerAppState != null) playerAppState.refreshPhysics();
        return true;
    }

    /** @return true se a caixa do bloco se cruza com o corpo do jogador */
    private boolean ocupadaPeloJogador(VoxelWorld.Vector3i cell) {
        Vector3f pes = playerAppState.getPlayerWorldPosition();
        return cell.x < pes.x + RAIO_JOGADOR && cell.x + 1 > pes.x - RAIO_JOGADOR
                && cell.z < pes.z + RAIO_JOGADOR && cell.z + 1 > pes.z - RAIO_JOGADOR
                && cell.y < pes.y + ALTURA_JOGADOR && cell.y + 1 > pes.y;
    }

    @Override
    protected void cleanup(Application app) {
        if (worldNode != null) {
            // Remove all physics controls under worldNode
            worldNode.depthFirstTraversal(spatial -> {
                RigidBodyControl rbc = spatial.getControl(RigidBodyControl.class);
                if (rbc != null) {
                    physicsSpace.remove(rbc);
                    spatial.removeControl(rbc);
                }
            });
            worldNode.removeFromParent();
            worldNode = null;
        }
    }

    @Override
    protected void onEnable() { }

    @Override
    protected void onDisable() { }
}
