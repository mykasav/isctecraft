package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.collision.CollisionResults;
import jogo.acoes.GestorAcoes;
import jogo.acoes.SistemaConstrucao;
import jogo.engine.RenderIndex;
import jogo.gameobject.GameObject;
import jogo.gameobject.Interactable;
import jogo.gameobject.item.HealthPotion;
import jogo.voxel.VoxelWorld;

public class InteractionAppState extends BaseAppState {

    private final Node rootNode;
    private final Camera cam;
    private final InputAppState input;
    private final RenderIndex renderIndex;
    private final WorldAppState world;
    private float reach = 5.5f;
    private SistemaConstrucao construcao; // null: o E num bloco não faz nada
    private GestorAcoes gestorAcoes; // null: usa apenas onInteract() nas poções

    public InteractionAppState(Node rootNode, Camera cam, InputAppState input, RenderIndex renderIndex, WorldAppState world) {
        this.rootNode = rootNode;
        this.cam = cam;
        this.input = input;
        this.renderIndex = renderIndex;
        this.world = world;
    }

    /** @param construcao quem decide que bloco se coloca com E (e o gasta do inventário) */
    public void setConstrucao(SistemaConstrucao construcao) {
        this.construcao = construcao;
    }

    /** @param gestorAcoes para beber poções do chão com E sem as desperdiçar */
    public void setGestorAcoes(GestorAcoes gestorAcoes) {
        this.gestorAcoes = gestorAcoes;
    }

    @Override
    protected void initialize(Application app) { }

    @Override
    public void update(float tpf) {
        if (!input.isMouseCaptured()) return;
        if (!input.consumeInteractRequested()) return;

        Vector3f origin = cam.getLocation();
        Vector3f dir = cam.getDirection().normalize();

        // 1) Try to interact with a rendered GameObject (items)
        Ray ray = new Ray(origin, dir);
        ray.setLimit(reach);
        CollisionResults results = new CollisionResults();
        rootNode.collideWith(ray, results);
        if (results.size() > 0) {
            Spatial hit = results.getClosestCollision().getGeometry();
            GameObject obj = renderIndex.findOwner(hit);
            if (obj instanceof HealthPotion pocao && gestorAcoes != null) {
                gestorAcoes.beberPocaoDoChao(pocao);
                return;
            }
            if (obj instanceof Interactable interactable) {
                interactable.onInteract();
                System.out.println("Interacted with: " + obj.getName());
                return; // prefer object interaction if both are hit
            }
        }

        // 2) No object hit: E on a block places the chosen block against the face we look at
        VoxelWorld vw = world != null ? world.getVoxelWorld() : null;
        if (vw != null && construcao != null) {
            vw.pickPlaceCell(cam, reach).ifPresent(cell ->
                    construcao.colocar(tipo -> world.colocarBlocoEm(cell, tipo)));
        }
    }

    @Override
    protected void cleanup(Application app) { }

    @Override
    protected void onEnable() { }

    @Override
    protected void onDisable() { }
}
