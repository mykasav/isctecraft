package jogo.gameobject;

import jogo.framework.math.Vec3;

/**
 * Engine-neutral base for all game objects used by students.
 * Stores only identity and logical position; rendering/physics is handled by engine AppStates.
 */
public abstract class GameObject {
    protected final String name;
    protected Vec3 position = new Vec3();

    protected GameObject(String name) {
        this.name = name;
    }

    /** @return o nome do objeto (aparece nos avisos e na consola) */
    public String getName() {
        return name;
    }

    /**
     * @return a posição do objeto no mundo. É o próprio vetor guardado (não uma cópia):
     * quem o muda está a mudar a posição
     */
    public Vec3 getPosition() {
        return position;
    }

    /** @param pos nova posição (os valores são copiados; o vetor dado não fica ligado ao objeto) */
    public void setPosition(Vec3 pos) {
        this.position.set(pos);
    }

    /**
     * @param x nova posição em x
     * @param y nova posição em y
     * @param z nova posição em z
     */
    public void setPosition(float x, float y, float z) {
        this.position.set(x, y, z);
    }
}
