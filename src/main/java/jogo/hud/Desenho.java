package jogo.hud;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState.BlendMode;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Quad;
import com.jme3.texture.Texture;

/**
 * Peças básicas de desenho do HUD: retângulos de cor e imagens.
 * <p>
 * Todas as geometrias usam um quadrado de 1×1 com a origem no canto inferior
 * esquerdo; o tamanho dá-se com {@code setLocalScale(largura, altura, 1)}.
 * Assim uma barra muda de comprimento sem se criar uma malha nova.
 */
public final class Desenho {

    private static final Quad QUADRADO = new Quad(1f, 1f);

    private Desenho() { }

    /** @return cor a partir de um valor 0xRRGGBB, opaca */
    public static ColorRGBA cor(int rgb) {
        return cor(rgb, 1f);
    }

    /**
     * O jogo tem a correção gama ligada e o motor não converte as cores dos materiais
     * nem do texto: sem passar para linear, os escuros ficavam cinzentos e os
     * vermelhos cor-de-rosa. Assim a cor no ecrã é mesmo a do código hexadecimal.
     *
     * @return cor a partir de um valor 0xRRGGBB, com a transparência dada (0 a 1)
     */
    public static ColorRGBA cor(int rgb, float alfa) {
        return new ColorRGBA().setAsSrgb(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f,
                (rgb & 0xFF) / 255f, alfa);
    }

    /** @return um retângulo de 1×1 com a cor dada (pode ser transparente) */
    public static Geometry retangulo(AssetManager assetManager, String nome, ColorRGBA cor) {
        Material m = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        m.setColor("Color", cor.clone());
        m.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
        Geometry g = new Geometry(nome, QUADRADO);
        g.setMaterial(m);
        return g;
    }

    /** @return um retângulo de 1×1 com a imagem dada (sem textura fica invisível até receber uma) */
    public static Geometry imagem(AssetManager assetManager, String nome, Texture textura) {
        Geometry g = retangulo(assetManager, nome, ColorRGBA.White);
        mudarImagem(g, textura);
        return g;
    }

    /** Troca a imagem de uma geometria criada com {@link #imagem}; null esconde-a. */
    public static void mudarImagem(Geometry g, Texture textura) {
        Material m = g.getMaterial();
        if (textura == null) {
            m.clearParam("ColorMap");
            g.setCullHint(Geometry.CullHint.Always);
        } else {
            m.setTexture("ColorMap", textura);
            g.setCullHint(Geometry.CullHint.Inherit);
        }
    }

    /** Muda a cor (e a transparência) de uma geometria criada aqui. */
    public static void mudarCor(Geometry g, ColorRGBA cor) {
        g.getMaterial().setColor("Color", cor.clone());
    }

    /** Põe a geometria em (x, y) com o tamanho dado, na camada z. */
    public static void colocar(Geometry g, float x, float y, float largura, float altura, float z) {
        g.setLocalTranslation(x, y, z);
        g.setLocalScale(Math.max(0.0001f, largura), Math.max(0.0001f, altura), 1f);
    }
}
