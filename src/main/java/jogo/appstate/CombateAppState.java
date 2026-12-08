package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.collision.CollisionResults;
import com.jme3.math.Ray;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import jogo.engine.RenderIndex;
import jogo.gameobject.GameObject;
import jogo.gameobject.combate.AtaqueCorpoACorpo;
import jogo.gameobject.combate.Danificavel;

/**
 * Liga o {@link AtaqueCorpoACorpo} (camada de jogo) ao motor: lê o clique
 * esquerdo e procura, com um raio a partir da câmara, o que está na mira.
 * <p>
 * Se houver um alvo {@link Danificavel} ao alcance o clique é um ataque e o
 * pedido de partir bloco é consumido aqui, para não partir o bloco que está atrás
 * do inimigo. Se não houver, o clique fica para o {@link WorldAppState}.
 * Por isso este AppState tem de ser anexado <b>antes</b> do {@link WorldAppState}.
 */
public class CombateAppState extends BaseAppState {

    private final Node rootNode;
    private final Camera cam;
    private final InputAppState input;
    private final RenderIndex renderIndex;
    private final AtaqueCorpoACorpo ataque;

    /**
     * @param rootNode    cena onde estão os objetos que se podem atingir
     * @param cam         câmara do jogador (origem e direção do golpe)
     * @param input       para ler o clique
     * @param renderIndex para saber a que objeto de jogo pertence o que o raio atingiu
     * @param ataque      regras do ataque (dano, arma, intervalo)
     */
    public CombateAppState(Node rootNode, Camera cam, InputAppState input,
                           RenderIndex renderIndex, AtaqueCorpoACorpo ataque) {
        this.rootNode = rootNode;
        this.cam = cam;
        this.input = input;
        this.renderIndex = renderIndex;
        this.ataque = ataque;
    }

    @Override
    public void update(float tpf) {
        ataque.update(tpf);
        if (!input.consumeAttackRequested()) {
            return;
        }
        GameObject naMira = objetoNaMira();
        if (!(naMira instanceof Danificavel alvo) || !alvo.estaVivo()) {
            return; // nada para atingir: o clique serve para partir um bloco
        }
        input.consumeBreakRequested();

        int dano = ataque.atacar(alvo);
        if (dano > 0) {
            System.out.println("[Combate] Acertaste em " + naMira.getName()
                    + " (-" + dano + ")" + (alvo.estaVivo() ? "" : " e mataste-o!"));
        }
    }

    /** @return o objeto de jogo mais próximo na mira e ao alcance, ou null (um bloco à frente tapa-o) */
    private GameObject objetoNaMira() {
        Ray raio = new Ray(cam.getLocation(), cam.getDirection().normalize());
        raio.setLimit(AtaqueCorpoACorpo.ALCANCE);
        CollisionResults resultados = new CollisionResults();
        rootNode.collideWith(raio, resultados);
        if (resultados.size() == 0) {
            return null;
        }
        return renderIndex.findOwner(resultados.getClosestCollision().getGeometry());
    }

    @Override protected void initialize(Application app) { }
    @Override protected void cleanup(Application app) { }
    @Override protected void onEnable() { }
    @Override protected void onDisable() { }
}
