
package jogo.voxel;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import jogo.framework.math.Vec3;

public abstract class VoxelBlockType {

    public boolean isVisible() {
        return true;
    }

    private final String name;

    protected VoxelBlockType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /**
     * Indica se este bloco é fisicamente sólido.
     */
    public boolean isSolid() {
        return true;
    }

    /**
     * Devolve o material padrão deste bloco.
     */
    public abstract Material getMaterial(AssetManager assetManager);

    /**
     * Devolve o material com base na posição do bloco.
     */
    public Material getMaterial(AssetManager assetManager, Vec3 blockPos) {
        return getMaterial(assetManager);
    }

    /**
     * Devolve o material de uma face específica.
     */
    public Material getMaterial(
            AssetManager assetManager,
            MeshBuilder.Face face
    ) {
        return getMaterial(assetManager);
    }

    /**
     * Devolve o material com base na face e na posição.
     */
    public Material getMaterial(
            AssetManager assetManager,
            MeshBuilder.Face face,
            Vec3 blockPos
    ) {
        return getMaterial(assetManager, face);
    }

    /**
     * Indica se a textura utiliza deslocamento aleatório de UV.
     */
    public boolean hasRandomizedUV() {
        return true;
    }
}

