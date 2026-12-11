package jogo.hud;

import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;

import java.text.Normalizer;

/**
 * Texto do HUD com uma sombra por baixo, para se ler sobre o céu e sobre a relva.
 * <p>
 * A fonte do motor só tem ASCII, por isso os acentos são tirados antes de
 * escrever ("Poção" aparece "Pocao").
 */
public class TextoHud extends Node {

    private static final float DESVIO_SOMBRA = 1.5f;
    private static final float ALFA_SOMBRA = 0.75f;

    private final BitmapText sombra;
    private final BitmapText texto;
    private ColorRGBA cor = ColorRGBA.White.clone();
    private float alfa = 1f;
    private String atual = "";

    /**
     * @param fonte  fonte do motor
     * @param escala tamanho em relação ao tamanho original da fonte (1 = original)
     */
    public TextoHud(BitmapFont fonte, float escala) {
        super("TextoHud");
        float tamanho = fonte.getCharSet().getRenderedSize() * escala;
        sombra = new BitmapText(fonte);
        sombra.setSize(tamanho);
        sombra.setLocalTranslation(DESVIO_SOMBRA, -DESVIO_SOMBRA, 0f);
        texto = new BitmapText(fonte);
        texto.setSize(tamanho);
        texto.setLocalTranslation(0f, 0f, 0.01f); // à frente da sombra
        attachChild(sombra);
        attachChild(texto);
        aplicarCores();
    }

    /** Muda o texto (só refaz as letras se mudou mesmo). */
    public void setTexto(String novo) {
        String limpo = semAcentos(novo == null ? "" : novo);
        if (!limpo.equals(atual)) {
            atual = limpo;
            texto.setText(limpo);
            sombra.setText(limpo);
        }
    }

    public void setCor(ColorRGBA novaCor) {
        if (!novaCor.equals(cor)) {
            cor = novaCor.clone();
            aplicarCores();
        }
    }

    /** @param novoAlfa transparência de 0 (invisível) a 1, multiplicada pela da cor */
    public void setAlfa(float novoAlfa) {
        float a = Math.max(0f, Math.min(1f, novoAlfa));
        if (a != alfa) {
            alfa = a;
            aplicarCores();
        }
    }

    public float getLargura() {
        return texto.getLineWidth();
    }

    public float getAltura() {
        return texto.getLineHeight();
    }

    /** Põe o texto com o canto superior esquerdo em (x, y). */
    public void colocar(float x, float y, float z) {
        setLocalTranslation(x, y, z);
    }

    /** Põe o texto centrado na horizontal em x, com o topo em y. */
    public void colocarCentrado(float x, float y, float z) {
        setLocalTranslation(x - getLargura() / 2f, y, z);
    }

    /** Põe o texto com o fim em x (alinhado à direita), com o topo em y. */
    public void colocarDireita(float x, float y, float z) {
        setLocalTranslation(x - getLargura(), y, z);
    }

    private void aplicarCores() {
        texto.setColor(new ColorRGBA(cor.r, cor.g, cor.b, cor.a * alfa));
        sombra.setColor(new ColorRGBA(0f, 0f, 0f, ALFA_SOMBRA * cor.a * alfa));
    }

    private static String semAcentos(String s) {
        if (s.chars().allMatch(c -> c < 128)) {
            return s; // o caso normal: não há nada a tirar
        }
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
