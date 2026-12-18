
package jogo.voxel.blocks;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import jogo.voxel.VoxelBlockType;

/**
 * Água dos lagos. Não é sólida (atravessa-se), espalha-se para os lados e para baixo
 * ({@code VoxelWorld.updateWaterPhysics}) e abranda quem anda lá dentro.
 */
public class WaterBlockType extends VoxelBlockType {

    /** Velocidade de quem anda dentro de água, em relação à normal. */
    public static final float FATOR_VELOCIDADE = 0.5f;

    public WaterBlockType() {
        super("water");
    }

    @Override
    public Material getMaterial(AssetManager assetManager) {
        Material material = new Material(
                assetManager,
                "Common/MatDefs/Light/Lighting.j3md"
        );

        material.setBoolean("UseMaterialColors", true);
        material.setColor(
                "Diffuse",
                new ColorRGBA(0.15f, 0.55f, 0.9f, 0.55f)
        );
        material.setColor("Specular", ColorRGBA.White);
        material.setFloat("Shininess", 80f);

        material.getAdditionalRenderState().setBlendMode(
                RenderState.BlendMode.Alpha
        );
        material.getAdditionalRenderState().setDepthWrite(false);

        return material;
    }

    @Override
    public boolean isSolid() {
        return false;
    }

    @Override
    public boolean hasRandomizedUV() {
        return false;
    }

    /** Dentro de água anda-se a metade da velocidade. */
    @Override
    public float getFatorVelocidade() {
        return FATOR_VELOCIDADE;
    }
}
