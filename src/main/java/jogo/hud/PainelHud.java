package jogo.hud;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;

/**
 * Fundo escuro e meio transparente dos blocos do HUD, com uma risca de cor no
 * topo que diz de que é o painel (dourado para os points, vermelho para a wave...).
 * A origem do painel é o canto inferior esquerdo.
 */
public class PainelHud extends Node {

    private static final float CONTORNO = 2f;
    private static final float RISCA = 3f;

    private final Geometry contorno;
    private final Geometry fundo;
    private final Geometry risca;
    private float largura;
    private float altura;

    public PainelHud(AssetManager assetManager, ColorRGBA corRisca) {
        super("PainelHud");
        contorno = Desenho.retangulo(assetManager, "contorno", Desenho.cor(0x000000, 0.45f));
        fundo = Desenho.retangulo(assetManager, "fundo", Desenho.cor(0x141824, 0.62f));
        risca = Desenho.retangulo(assetManager, "risca", corRisca);
        attachChild(contorno);
        attachChild(fundo);
        attachChild(risca);
        setTamanho(100f, 50f);
    }

    public void setTamanho(float novaLargura, float novaAltura) {
        largura = novaLargura;
        altura = novaAltura;
        Desenho.colocar(contorno, -CONTORNO, -CONTORNO, largura + 2 * CONTORNO, altura + 2 * CONTORNO, 0f);
        Desenho.colocar(fundo, 0f, 0f, largura, altura, 0.05f);
        Desenho.colocar(risca, 0f, altura - RISCA, largura, RISCA, 0.1f);
    }

    public void setCorRisca(ColorRGBA cor) {
        Desenho.mudarCor(risca, cor);
    }

    public float getLargura() {
        return largura;
    }

    public float getAltura() {
        return altura;
    }
}
