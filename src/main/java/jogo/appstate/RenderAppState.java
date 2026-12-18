package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import jogo.engine.GameRegistry;
import jogo.engine.RenderIndex;
import jogo.framework.math.Vec3;
import jogo.gameobject.GameObject;
import jogo.gameobject.character.Aparencia;
import jogo.gameobject.character.Boss;
import jogo.gameobject.character.Inimigo;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.Item;
import jogo.hud.Desenho;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RenderAppState extends BaseAppState {

    // cores dos inimigos conforme o que estão a fazer (avisos para o jogador)
    private static final ColorRGBA COR_INIMIGO_ATINGIDO = Desenho.cor(0xff4040);
    private static final ColorRGBA COR_A_PREPARAR = Desenho.cor(0xfff2a0);
    private static final ColorRGBA COR_A_INVOCAR = Desenho.cor(0xc060ff);
    private static final ColorRGBA COR_INVESTIDA = Desenho.cor(0xff7a30);
    private static final ColorRGBA COR_OLHOS_FURIA = Desenho.cor(0xff1a1a);

    private final Node rootNode;
    private final AssetManager assetManager;
    private final GameRegistry registry;
    private final RenderIndex renderIndex;

    private Node gameNode;
    private final Map<GameObject, Spatial> instances = new HashMap<>();
    private float tempo = 0f; // para as cores que piscam

    public RenderAppState(Node rootNode, AssetManager assetManager, GameRegistry registry, RenderIndex renderIndex) {
        this.rootNode = rootNode;
        this.assetManager = assetManager;
        this.registry = registry;
        this.renderIndex = renderIndex;
    }

    @Override
    protected void initialize(Application app) {
        gameNode = new Node("GameObjects");
        rootNode.attachChild(gameNode);
    }

    @Override
    public void update(float tpf) {
        tempo += tpf;
        // Ensure each registered object has a spatial and sync position
        var current = registry.getAll();
        Set<GameObject> alive = new HashSet<>(current);

        for (GameObject obj : current) {
            Spatial s = instances.get(obj);
            if (s == null) {
                s = createSpatialFor(obj);
                if (s != null) {
                    gameNode.attachChild(s);
                    instances.put(obj, s);
                    renderIndex.register(s, obj);
                }
            }
            if (s != null) {
                Vec3 p = obj.getPosition();
                s.setLocalTranslation(new Vector3f(p.x, p.y, p.z));
                if (obj instanceof Inimigo inimigo) {
                    s.setLocalRotation(new Quaternion().fromAngleAxis(inimigo.getDirecao(), Vector3f.UNIT_Y));
                    atualizarCorInimigo(s, inimigo);
                }
            }
        }

        // Cleanup: remove spatials for objects no longer in registry
        var it = instances.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            if (!alive.contains(e.getKey())) {
                Spatial s = e.getValue();
                renderIndex.unregister(s);
                if (s.getParent() != null) s.removeFromParent();
                it.remove();
            }
        }
    }

    private Spatial createSpatialFor(GameObject obj) {
        //TODO This could be set inside each GameObject!
        if (obj instanceof Player) {
            Geometry g = new Geometry(obj.getName(), new Cylinder(16, 16, 0.35f, 1.4f, true));
            g.setMaterial(colored(ColorRGBA.Green));
            return g;
        } else if (obj instanceof Inimigo inimigo) {
            return criarInimigo(inimigo);
        } else if (obj instanceof Item) {
            Geometry g = new Geometry(obj.getName(), new Box(0.3f, 0.3f, 0.3f));
            g.setMaterial(colored(ColorRGBA.Yellow));
            return g;
        } else if (obj instanceof jogo.gameobject.character.Character) {
            Geometry g = new Geometry(obj.getName(), new Cylinder(16, 16, 0.35f, 1.4f, true));
            g.setMaterial(colored(ColorRGBA.Red));
            return g;
        }
        return null;
    }

    /**
     * Um inimigo é desenhado a partir da sua {@link Aparencia}: um corpo em caixa e
     * dois olhos que brilham na frente (para se ver para onde está virado).
     * A posição do inimigo é a dos pés, por isso o corpo sobe metade da altura dentro do nó.
     * Filhos do nó: 0 = corpo, 1 e 2 = olhos (com o mesmo material).
     */
    private Spatial criarInimigo(Inimigo inimigo) {
        Aparencia a = inimigo.getAparencia();
        Node n = new Node(inimigo.getName());

        Geometry corpo = new Geometry(inimigo.getName(), new Box(a.largura() / 2f, a.altura() / 2f, a.comprimento() / 2f));
        corpo.setMaterial(colored(Desenho.cor(a.corCorpo())));
        corpo.setLocalTranslation(0, a.altura() / 2f, 0);
        n.attachChild(corpo);

        Material materialOlhos = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        materialOlhos.setColor("Color", Desenho.cor(a.corOlhos()));
        float tamanho = Math.max(0.06f, Math.min(a.largura(), a.altura()) * 0.08f);
        for (int lado = -1; lado <= 1; lado += 2) {
            Geometry olho = new Geometry(inimigo.getName() + " (olho)", new Box(tamanho, tamanho, 0.02f));
            olho.setMaterial(materialOlhos);
            olho.setLocalTranslation(lado * a.largura() * 0.22f, a.altura() * 0.8f, a.comprimento() / 2f + 0.01f);
            n.attachChild(olho);
        }
        return n;
    }

    /**
     * Pinta o inimigo conforme o estado, para o jogador perceber o que vem aí:
     * vermelho logo depois de levar um golpe, a piscar a claro enquanto prepara um
     * golpe forte, a roxo enquanto invoca e a laranja numa investida.
     * Um boss enfurecido fica com os olhos vermelhos.
     */
    private void atualizarCorInimigo(Spatial s, Inimigo inimigo) {
        if (!(s instanceof Node n) || !(n.getChild(0) instanceof Geometry corpo)
                || !(n.getChild(1) instanceof Geometry olho)) {
            return;
        }
        ColorRGBA base = Desenho.cor(inimigo.getAparencia().corCorpo());
        float pulso = 0.5f + 0.5f * FastMath.sin(tempo * 14f); // 0 a 1, rápido
        ColorRGBA cor = switch (inimigo.getEstado()) {
            case PREPARAR -> base.clone().interpolateLocal(COR_A_PREPARAR, 0.3f + 0.6f * pulso);
            case INVOCAR -> base.clone().interpolateLocal(COR_A_INVOCAR, 0.3f + 0.5f * pulso);
            case INVESTIDA -> base.clone().interpolateLocal(COR_INVESTIDA, 0.7f);
            case DESCANSAR -> base.clone().interpolateLocal(ColorRGBA.Black, 0.4f);
            default -> base;
        };
        if (inimigo.acabouDeSerAtingido()) {
            cor = COR_INIMIGO_ATINGIDO;
        }
        corpo.getMaterial().setColor("Diffuse", cor);

        boolean furioso = inimigo instanceof Boss boss && boss.isEnfurecido();
        olho.getMaterial().setColor("Color", furioso ? COR_OLHOS_FURIA : Desenho.cor(inimigo.getAparencia().corOlhos()));
    }

    private Material colored(ColorRGBA color) {
        Material m = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        m.setBoolean("UseMaterialColors", true);
        m.setColor("Diffuse", color.clone());
        m.setColor("Specular", ColorRGBA.White.mult(0.1f));
        m.setFloat("Shininess", 8f);
        return m;
    }

    @Override
    protected void cleanup(Application app) {
        if (gameNode != null) {
            gameNode.removeFromParent();
            gameNode = null;
        }
        instances.clear();
    }

    @Override
    protected void onEnable() { }

    @Override
    protected void onDisable() { }
}
