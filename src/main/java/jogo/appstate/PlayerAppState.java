package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.bullet.control.BetterCharacterControl;
import com.jme3.light.PointLight;
import com.jme3.math.FastMath;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import jogo.gameobject.character.Player;
import jogo.voxel.VoxelPalette;
import jogo.voxel.VoxelWorld;

public class PlayerAppState extends BaseAppState {

    private final Node rootNode;
    private final AssetManager assetManager;
    private final Camera cam;
    private final InputAppState input;
    private final PhysicsSpace physicsSpace;
    private final WorldAppState world;

    private Node playerNode;
    private BetterCharacterControl characterControl;
    private final Player player;
    private Vector3f horizontalVelocity = new Vector3f(Vector3f.ZERO);

    // view angles
    private float yaw = 0f;
    private float pitch = 0f;

    // tuning
    private float moveSpeed = 8.0f; // m/s
    private float sprintMultiplier = 1.7f;
    private float mouseSensitivity = 30f; // degrees per mouse analog unit
    private float eyeHeight = 1.7f;

    private Vector3f spawnPosition = new Vector3f(25.5f, 12f, 25.5f);
    private PointLight playerLight;

    public PlayerAppState(Node rootNode, AssetManager assetManager, Camera cam, InputAppState input, PhysicsSpace physicsSpace, WorldAppState world, Player player) {
        this.player = player;
        this.rootNode = rootNode;
        this.assetManager = assetManager;
        this.cam = cam;
        this.input = input;
        this.physicsSpace = physicsSpace;
        this.world = world;
        world.registerPlayerAppState(this);
    }

    private boolean isStandingOnIce() {
        if (world == null || world.getVoxelWorld() == null) {
            return false;
        }

        Vector3f position = playerNode.getWorldTranslation();

        int blockX = (int) FastMath.floor(position.x);
        int blockY = (int) FastMath.floor(position.y - 0.95f);
        int blockZ = (int) FastMath.floor(position.z);

        if (blockX < 0 || blockY < 0 || blockZ < 0) {
            return false;
        }

        return world.getVoxelWorld().getBlock(blockX, blockY, blockZ)
                == VoxelPalette.ICE_ID;
    }

    /**
     * Quanto o chão abranda o jogador: o mais lento entre o bloco onde pisa (ex.: areia)
     * e o bloco onde tem os pés (ex.: água).
     */
    private float fatorVelocidadeDoChao() {
        if (world == null || world.getVoxelWorld() == null) {
            return 1f;
        }
        VoxelWorld vw = world.getVoxelWorld();
        Vector3f position = playerNode.getWorldTranslation();
        int x = (int) FastMath.floor(position.x);
        int z = (int) FastMath.floor(position.z);
        int pes = (int) FastMath.floor(position.y + 0.05f);
        int chao = (int) FastMath.floor(position.y - 0.95f);
        return Math.min(vw.getPalette().get(vw.getBlock(x, pes, z)).getFatorVelocidade(),
                vw.getPalette().get(vw.getBlock(x, chao, z)).getFatorVelocidade());
    }

    @Override
    protected void initialize(Application app) {
        // query world for recommended spawn now that it should be initialized
        if (world != null) {
            spawnPosition = world.getRecommendedSpawnPosition();
        }

        playerNode = new Node("Player");
        rootNode.attachChild(playerNode);

        // BetterCharacterControl(radius, height, mass)
        characterControl = new BetterCharacterControl(0.42f, 1.8f, 80f);
        characterControl.setJumpForce(new Vector3f(0, 400f, 0));
        playerNode.addControl(characterControl);
        physicsSpace.add(characterControl);
        characterControl.setGravity(new Vector3f(0, -24f, 0));

        // Local light source that follows the player's head
        playerLight = new PointLight();
        playerLight.setColor(new com.jme3.math.ColorRGBA(0.6f, 0.55f, 0.5f, 1f));
        playerLight.setRadius(12f);
        rootNode.addLight(playerLight);

        // Spawn at recommended location
        respawn();

        // initialize camera
        cam.setFrustumPerspective(60f, (float) cam.getWidth() / cam.getHeight(), 0.05f, 500f);
        applyViewToCamera();
    }

    @Override
    public void update(float tpf) {
        // the engine-neutral Player follows the physics body (feet position), so enemies can chase it
        Vector3f feet = playerNode.getWorldTranslation();
        player.setPosition(feet.x, feet.y, feet.z);

        // morrer acaba o jogo (GestorFimDeJogo): o jogo é pausado e o jogador só renasce num jogo novo
        // respawn on request
        if (input.consumeRespawnRequested()) {
            // refresh spawn from world in case terrain changed
            if (world != null) spawnPosition = world.getRecommendedSpawnPosition();
            respawn();
        }

        // pause controls if mouse not captured
        if (!input.isMouseCaptured()) {
            characterControl.setWalkDirection(Vector3f.ZERO);
            // keep light with player even when paused
            if (playerLight != null) playerLight.setPosition(playerNode.getWorldTranslation().add(0, eyeHeight, 0));
            applyViewToCamera();
            return;
        }

        // handle mouse look
        Vector2f md = input.consumeMouseDelta();
        if (md.lengthSquared() != 0f) {
            float degX = md.x * mouseSensitivity;
            float degY = md.y * mouseSensitivity;
            yaw -= degX * FastMath.DEG_TO_RAD;
            pitch += degY * FastMath.DEG_TO_RAD;
            pitch = FastMath.clamp(pitch, -FastMath.HALF_PI * 0.99f, FastMath.HALF_PI * 0.99f);
        }

        Vector3f wish = input.getMovementXZ();
        Vector3f dir = Vector3f.ZERO;

        if (wish.lengthSquared() > 0f) {
            dir = computeWorldMove(wish).normalizeLocal();
        }

        float speed = moveSpeed * (input.isSprinting() ? sprintMultiplier : 1f) * fatorVelocidadeDoChao();

        Vector3f targetVelocity = dir.mult(speed);

        if (isStandingOnIce()) {
            // No gelo, a velocidade muda gradualmente.
            float interpolation = FastMath.clamp(tpf * 2.5f, 0f, 1f);
            horizontalVelocity.interpolateLocal(targetVelocity, interpolation);
        } else {
            // No terreno normal, mantém-se o comportamento habitual.
            horizontalVelocity.set(targetVelocity);
        }

        characterControl.setWalkDirection(horizontalVelocity);

        // jump
        if (input.consumeJumpRequested() && characterControl.isOnGround()) {
            characterControl.jump();
        }

        // place camera at eye height above physics location
        applyViewToCamera();

        // update light to follow head
        if (playerLight != null) playerLight.setPosition(playerNode.getWorldTranslation().add(0, eyeHeight, 0));
    }

    private void respawn() {
        characterControl.setWalkDirection(Vector3f.ZERO);
        characterControl.warp(spawnPosition);
        // Look down at the single block directly beneath the spawn point.
        this.yaw = 0f;
        this.pitch = -1.4f;
        applyViewToCamera();
        horizontalVelocity.set(Vector3f.ZERO);
    }

    private Vector3f computeWorldMove(Vector3f inputXZ) {
        // Match movement to the horizontal camera axes; input -Z means forward.
        Vector3f forward = new Vector3f(-FastMath.sin(yaw), 0, -FastMath.cos(yaw));
        Vector3f right = new Vector3f(FastMath.cos(yaw), 0, -FastMath.sin(yaw));
        return right.mult(inputXZ.x).addLocal(forward.mult(-inputXZ.z));
    }

    private void applyViewToCamera() {
        // Character world location (spatial is synced by control)
        Vector3f loc = playerNode.getWorldTranslation().add(0, eyeHeight, 0);
        cam.setLocation(loc);
        float cosPitch = FastMath.cos(pitch);
        Vector3f direction = new Vector3f(
                -FastMath.sin(yaw) * cosPitch,
                FastMath.sin(pitch),
                -FastMath.cos(yaw) * cosPitch);
        cam.lookAtDirection(direction, Vector3f.UNIT_Y);
    }

    @Override
    protected void cleanup(Application app) {
        if (playerNode != null) {
            if (characterControl != null) {
                physicsSpace.remove(characterControl);
                playerNode.removeControl(characterControl);
                characterControl = null;
            }
            playerNode.removeFromParent();
            playerNode = null;
        }
        if (playerLight != null) {
            rootNode.removeLight(playerLight);
            playerLight = null;
        }
    }

    @Override
    protected void onEnable() { }

    /** Com o jogo pausado (fim de jogo) o corpo deixa de andar na última direção. */
    @Override
    protected void onDisable() {
        if (characterControl != null) {
            characterControl.setWalkDirection(Vector3f.ZERO);
        }
        horizontalVelocity.set(Vector3f.ZERO);
    }

    /** Volta ao spawn (num jogo novo), a olhar para o chão como no início. */
    public void renascer() {
        if (world != null) spawnPosition = world.getRecommendedSpawnPosition();
        if (characterControl != null) respawn();
    }

    public void refreshPhysics() {
        if (characterControl != null) {
            physicsSpace.remove(characterControl);
            physicsSpace.add(characterControl);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public Vector3f getPlayerWorldPosition() {
        return playerNode != null ? playerNode.getWorldTranslation().clone() : spawnPosition.clone();
    }

    public void teleportTo(Vector3f pos) {
        if (characterControl != null && pos != null) {
            characterControl.setWalkDirection(Vector3f.ZERO);
            characterControl.warp(pos);
            applyViewToCamera();
            horizontalVelocity.set(Vector3f.ZERO);
        }
    }
}