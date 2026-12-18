package jogo.voxel.blocks;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.texture.Texture2D;
import jogo.gameobject.item.TipoBloco;
import jogo.util.ProcTextures;
import jogo.voxel.VoxelBlockType;

/**
 * Barricada de espinhos: bloco de defesa que o jogador coloca a partir das
 * barricadas que fabrica. É sólida (os inimigos têm de a contornar ou subir) e fere
 * os inimigos que lhe tocam ({@link #getDanoPorSegundo()}).
 */
public class BarricadeBlockType extends VoxelBlockType {

    /** Vida por segundo que tira a um inimigo encostado a ela. */
    public static final float DANO_POR_SEGUNDO = 10f;

    private Texture2D textura;

    public BarricadeBlockType() {
        super("barricade");
    }

    /** Tábuas na vertical, com os espinhos escuros entre elas. */
    @Override
    public Material getMaterial(AssetManager assetManager) {
        if (textura == null) {
            textura = ProcTextures.stripes(128, 128, 5,
                    new ColorRGBA(0.55f, 0.36f, 0.18f, 1f),
                    new ColorRGBA(0.18f, 0.1f, 0.05f, 1f), true);
        }
        Material m = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        m.setTexture("DiffuseMap", textura);
        m.setBoolean("UseMaterialColors", true);
        m.setColor("Diffuse", ColorRGBA.White);
        m.setColor("Specular", ColorRGBA.White.mult(0.05f));
        m.setFloat("Shininess", 8f);
        return m;
    }

    @Override
    public float getDanoPorSegundo() {
        return DANO_POR_SEGUNDO;
    }

    @Override
    public TipoBloco getTipoBloco() {
        return TipoBloco.BARRICADA;
    }

    @Override
    public boolean hasRandomizedUV() {
        return false;
    }
}
