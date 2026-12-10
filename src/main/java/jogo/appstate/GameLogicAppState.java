package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import jogo.engine.GameRegistry;
import jogo.gameobject.GameObject;
import jogo.gameobject.Updatable;

import java.util.ArrayList;
import java.util.List;

/**
 * Ciclo de lógica do jogo: a cada frame, chama {@link Updatable#update(float)}
 * nos sistemas de jogo (ex.: waves) e em todos os objetos registados que tenham
 * lógica própria.
 * <p>
 * Ponte entre o motor (que conta os frames) e a camada de jogo
 * (que decide o que cada objeto faz).
 */
public class GameLogicAppState extends BaseAppState {

    private final GameRegistry registry;
    private final List<Updatable> sistemas = new ArrayList<>();

    /**
     * @param registry registo com todos os objetos de jogo ativos
     */
    public GameLogicAppState(GameRegistry registry) {
        this.registry = registry;
    }

    /**
     * Junta um sistema que não é um objeto do mundo mas precisa de correr a cada frame.
     * Os sistemas correm antes dos objetos, pela ordem em que foram adicionados.
     *
     * @param sistema o sistema a atualizar
     */
    public void adicionarSistema(Updatable sistema) {
        if (sistema != null && !sistemas.contains(sistema)) {
            sistemas.add(sistema);
        }
    }

    @Override
    public void update(float tpf) {
        for (Updatable sistema : sistemas) {
            sistema.update(tpf);
        }
        for (GameObject obj : registry.getAll()) {
            if (obj instanceof Updatable u) {
                u.update(tpf);
            }
        }
    }

    // Métodos obrigatórios do BaseAppState (aqui não precisamos deles)
    @Override protected void initialize(Application app) { }
    @Override protected void cleanup(Application app) { }
    @Override protected void onEnable() { }
    @Override protected void onDisable() { }
}