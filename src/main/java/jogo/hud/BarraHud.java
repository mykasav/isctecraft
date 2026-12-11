package jogo.hud;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;

/**
 * Barra de progresso do HUD (vida, inimigos da wave, tempo da fase).
 * <p>
 * Quando o valor desce, fica por uns instantes um "rasto" claro com o valor
 * antigo que depois encolhe até ao novo: assim vê-se quanto se perdeu de uma vez.
 */
public class BarraHud extends Node {

    private static final float CONTORNO = 2f;
    private static final float ESPERA_RASTO = 0.45f;   // segundos antes de o rasto começar a encolher
    private static final float VELOCIDADE_RASTO = 0.8f; // fração da barra por segundo
    private static final float VELOCIDADE_ENCHER = 4f;  // a barra principal anima depressa

    private final Geometry contorno;
    private final Geometry fundo;
    private final Geometry rasto;
    private final Geometry enchimento;
    private final Geometry brilho;

    private float largura = 100f;
    private float altura = 10f;
    private float alvo = 1f;
    private float mostrado = 1f;
    private float valorRasto = 1f;
    private float esperaRasto = 0f;

    public BarraHud(AssetManager assetManager, ColorRGBA corEnchimento, ColorRGBA corRasto) {
        super("BarraHud");
        contorno = Desenho.retangulo(assetManager, "contorno", Desenho.cor(0x000000, 0.7f));
        fundo = Desenho.retangulo(assetManager, "fundo", Desenho.cor(0x1c1c24, 0.85f));
        rasto = Desenho.retangulo(assetManager, "rasto", corRasto);
        enchimento = Desenho.retangulo(assetManager, "enchimento", corEnchimento);
        brilho = Desenho.retangulo(assetManager, "brilho", Desenho.cor(0xffffff, 0.22f));
        attachChild(contorno);
        attachChild(fundo);
        attachChild(rasto);
        attachChild(enchimento);
        attachChild(brilho);
        desenhar();
    }

    public void setTamanho(float novaLargura, float novaAltura) {
        if (novaLargura != largura || novaAltura != altura) {
            largura = novaLargura;
            altura = novaAltura;
            desenhar();
        }
    }

    public float getLargura() {
        return largura;
    }

    public float getAltura() {
        return altura;
    }

    /** @param fracao quanto da barra está cheio, de 0 a 1 */
    public void setValor(float fracao) {
        float novo = Math.max(0f, Math.min(1f, fracao));
        if (novo < alvo) {
            esperaRasto = ESPERA_RASTO; // perdeu: o rasto fica parado um bocadinho
        }
        alvo = novo;
    }

    /** Salta logo para o valor, sem animação (por exemplo ao começar uma wave nova). */
    public void setValorImediato(float fracao) {
        alvo = Math.max(0f, Math.min(1f, fracao));
        mostrado = alvo;
        valorRasto = alvo;
        esperaRasto = 0f;
        desenhar();
    }

    public void setCorEnchimento(ColorRGBA cor) {
        Desenho.mudarCor(enchimento, cor);
    }

    /** Anima a barra; chamar uma vez por frame. */
    public void atualizar(float tpf) {
        mostrado = aproximar(mostrado, alvo, VELOCIDADE_ENCHER * tpf);
        if (valorRasto < mostrado) {
            valorRasto = mostrado; // a subir (curar) não há rasto
        } else if (esperaRasto > 0f) {
            esperaRasto -= tpf;
        } else {
            valorRasto = aproximar(valorRasto, mostrado, VELOCIDADE_RASTO * tpf);
        }
        desenhar();
    }

    private void desenhar() {
        Desenho.colocar(contorno, -CONTORNO, -CONTORNO, largura + 2 * CONTORNO, altura + 2 * CONTORNO, 0f);
        Desenho.colocar(fundo, 0f, 0f, largura, altura, 0.1f);
        Desenho.colocar(rasto, 0f, 0f, largura * valorRasto, altura, 0.2f);
        Desenho.colocar(enchimento, 0f, 0f, largura * mostrado, altura, 0.3f);
        Desenho.colocar(brilho, 0f, altura * 0.55f, largura * mostrado, altura * 0.3f, 0.4f);
        // com 0 a barra é só fundo: esconde as partes que teriam largura 0
        rasto.setCullHint(valorRasto > 0f ? CullHint.Inherit : CullHint.Always);
        enchimento.setCullHint(mostrado > 0f ? CullHint.Inherit : CullHint.Always);
        brilho.setCullHint(mostrado > 0f ? CullHint.Inherit : CullHint.Always);
    }

    private static float aproximar(float de, float para, float passo) {
        if (de < para) {
            return Math.min(para, de + passo);
        }
        return Math.max(para, de - passo);
    }
}
