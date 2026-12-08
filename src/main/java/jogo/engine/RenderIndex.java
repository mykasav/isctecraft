package jogo.engine;

import com.jme3.scene.Spatial;
import jogo.gameobject.GameObject;

import java.util.Map;
import java.util.WeakHashMap;

public class RenderIndex {
    private final Map<Spatial, GameObject> bySpatial = new WeakHashMap<>();

    public synchronized void register(Spatial spatial, GameObject obj) {
        if (spatial != null && obj != null) bySpatial.put(spatial, obj);
    }

    public synchronized void unregister(Spatial spatial) {
        if (spatial != null) bySpatial.remove(spatial);
    }

    public synchronized GameObject lookup(Spatial spatial) {
        return bySpatial.get(spatial);
    }

    /**
     * Finds the GameObject a spatial belongs to, walking up its parents
     * (a ray usually hits a child Geometry, not the registered Node).
     */
    public GameObject findOwner(Spatial spatial) {
        Spatial cur = spatial;
        while (cur != null) {
            GameObject obj = lookup(cur);
            if (obj != null) return obj;
            cur = cur.getParent();
        }
        return null;
    }
}

