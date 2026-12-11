package jogo.hud;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.texture.Texture2D;

/**
 * Um quadrado da barra de inventário: o ícone do item, a quantidade no canto
 * e, nas armas, uma barrinha com a durabilidade. A arma com que o jogador está
 * a bater fica com a moldura dourada.
 */
public class SlotHud extends Node {

    /** Lado do slot, em píxeis do HUD. */
    public static final float TAMANHO = 52f;

    private static final float MOLDURA = 2f;
    private static final float ICONE = 36f;
    private static final ColorRGBA COR_MOLDURA = Desenho.cor(0x000000, 0.6f);
    private static final ColorRGBA COR_MOLDURA_EQUIPADO = Desenho.cor(0xf6c431);
    private static final ColorRGBA COR_FUNDO = Desenho.cor(0x1a1d28, 0.68f);
    private static final ColorRGBA COR_FUNDO_EQUIPADO = Desenho.cor(0x4a3a12, 0.75f);

    private final Geometry moldura;
    private final Geometry fundo;
    private final Geometry luz;    // risca clara em cima: dá relevo
    private final Geometry sombra;  // risca escura em baixo
    private final Geometry icone;
    private final Geometry fundoDurabilidade;
    private final Geometry durabilidade;
    private final TextoHud quantidade;
    private final TextoHud iniciais; // para itens sem desenho

    private Texture2D texturaAtual;
    private Boolean equipadoAtual;

    public SlotHud(AssetManager assetManager, BitmapFont fonte) {
        super("SlotHud");
        moldura = Desenho.retangulo(assetManager, "moldura", COR_MOLDURA);
        fundo = Desenho.retangulo(assetManager, "fundo", COR_FUNDO);
        luz = Desenho.retangulo(assetManager, "luz", Desenho.cor(0xffffff, 0.10f));
        sombra = Desenho.retangulo(assetManager, "sombra", Desenho.cor(0x000000, 0.25f));
        icone = Desenho.imagem(assetManager, "icone", null);
        fundoDurabilidade = Desenho.retangulo(assetManager, "fundoDurabilidade", Desenho.cor(0x000000, 0.8f));
        durabilidade = Desenho.retangulo(assetManager, "durabilidade", ColorRGBA.Green);
        quantidade = new TextoHud(fonte, 0.9f);
        iniciais = new TextoHud(fonte, 1.1f);

        float s = TAMANHO;
        Desenho.colocar(moldura, -MOLDURA, -MOLDURA, s + 2 * MOLDURA, s + 2 * MOLDURA, 0f);
        Desenho.colocar(fundo, 0f, 0f, s, s, 0.1f);
        Desenho.colocar(luz, 0f, s - 3f, s, 3f, 0.2f);
        Desenho.colocar(sombra, 0f, 0f, s, 3f, 0.2f);
        Desenho.colocar(icone, (s - ICONE) / 2f, (s - ICONE) / 2f + 2f, ICONE, ICONE, 0.3f);

        attachChild(moldura);
        attachChild(fundo);
        attachChild(luz);
        attachChild(sombra);
        attachChild(icone);
        attachChild(fundoDurabilidade);
        attachChild(durabilidade);
        attachChild(quantidade);
        attachChild(iniciais);
        mostrarVazio();
    }

    /** Slot sem item. */
    public void mostrarVazio() {
        mudarTextura(null);
        quantidade.setTexto("");
        iniciais.setTexto("");
        esconderDurabilidade();
        marcarEquipado(false);
    }

    /**
     * @param textura       ícone do item (null escreve as iniciais do nome)
     * @param nome          nome do item, para as iniciais
     * @param qtd           quantidade a mostrar no canto (0 ou 1 não mostra nada)
     * @param fracaoDurab   durabilidade de 0 a 1, ou negativo se o item não a tem
     * @param equipado      true se é a arma com que o jogador está a bater
     */
    public void mostrar(Texture2D textura, String nome, int qtd, float fracaoDurab, boolean equipado) {
        mudarTextura(textura);
        iniciais.setTexto(textura == null ? iniciaisDe(nome) : "");
        iniciais.colocarCentrado(TAMANHO / 2f, TAMANHO / 2f + iniciais.getAltura() / 2f, 0.5f);

        quantidade.setTexto(qtd > 1 ? String.valueOf(qtd) : "");
        quantidade.colocarDireita(TAMANHO - 4f, quantidade.getAltura() + 1f, 0.5f);

        if (fracaoDurab >= 0f) {
            float largura = TAMANHO - 10f;
            float f = Math.min(1f, fracaoDurab);
            Desenho.colocar(fundoDurabilidade, 5f, 4f, largura, 4f, 0.4f);
            Desenho.colocar(durabilidade, 5f, 4f, largura * f, 4f, 0.45f);
            // verde quando nova, amarela a meio, vermelha quase a partir
            Desenho.mudarCor(durabilidade, f > 0.5f
                    ? new ColorRGBA(2f * (1f - f), 1f, 0.2f, 1f)
                    : new ColorRGBA(1f, 2f * f, 0.15f, 1f));
            fundoDurabilidade.setCullHint(CullHint.Inherit);
            durabilidade.setCullHint(f > 0f ? CullHint.Inherit : CullHint.Always);
        } else {
            esconderDurabilidade();
        }
        marcarEquipado(equipado);
    }

    private void mudarTextura(Texture2D textura) {
        if (textura != texturaAtual) {
            texturaAtual = textura;
            Desenho.mudarImagem(icone, textura);
        }
    }

    private void esconderDurabilidade() {
        fundoDurabilidade.setCullHint(CullHint.Always);
        durabilidade.setCullHint(CullHint.Always);
    }

    private void marcarEquipado(boolean equipado) {
        if (equipadoAtual == null || equipadoAtual != equipado) {
            equipadoAtual = equipado;
            Desenho.mudarCor(moldura, equipado ? COR_MOLDURA_EQUIPADO : COR_MOLDURA);
            Desenho.mudarCor(fundo, equipado ? COR_FUNDO_EQUIPADO : COR_FUNDO);
        }
    }

    private static String iniciaisDe(String nome) {
        StringBuilder sb = new StringBuilder();
        for (String palavra : nome.trim().split("\\s+")) {
            if (!palavra.isEmpty() && sb.length() < 2 && Character.isLetter(palavra.charAt(0))) {
                sb.append(Character.toUpperCase(palavra.charAt(0)));
            }
        }
        return sb.toString();
    }
}
