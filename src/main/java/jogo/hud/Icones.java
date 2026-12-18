package jogo.hud;

import com.jme3.math.ColorRGBA;
import com.jme3.texture.Image;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.texture.image.ImageRaster;
import jogo.gameobject.item.BarricadeItem;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.MeleeWeapon;
import jogo.gameobject.item.ReinforcedSword;
import jogo.gameobject.item.StoneAxe;
import jogo.gameobject.item.SandItem;
import jogo.gameobject.item.StoneItem;
import jogo.gameobject.item.WoodItem;
import jogo.gameobject.item.WoodenSword;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

/**
 * Ícones do HUD desenhados em pixel-art, sem ficheiros de imagem.
 * <p>
 * Cada desenho é uma lista de linhas em que cada letra é um píxel e a paleta diz
 * a cor de cada letra ({@code .} é transparente). O mesmo desenho pode ter várias
 * paletas: a espada de madeira e a reforçada são a mesma espada com outras cores.
 * As texturas são criadas uma vez e guardadas.
 */
public final class Icones {

    private static final String[] CORACAO = {
            "..KKK.KKK..",
            ".KRRRKRRRK.",
            "KRWWRRRRRDK",
            "KRWRRRRRRDK",
            "KRRRRRRRRDK",
            ".KRRRRRRDK.",
            "..KRRRRDK..",
            "...KRRDK...",
            "....KDK....",
            ".....K.....",
    };

    private static final String[] MOEDA = {
            "..KKKKKK..",
            ".KYYYYYYK.",
            "KYLLYYYYOK",
            "KYLYKKYYOK",
            "KYYYKYYYOK",
            "KYYYKYYYOK",
            "KYYYKKYYOK",
            "KYYYYYYOOK",
            ".KOOOOOOK.",
            "..KKKKKK..",
    };

    private static final String[] CAVEIRA = {
            "..KKKKKK..",
            ".KBBBBBBK.",
            "KBBBBBBBBK",
            "KBKKBBKKSK",
            "KBKKBBKKSK",
            "KBBBKBBBSK",
            ".KBBBBBSK.",
            "..KBKBSK..",
            "..KKKKKK..",
    };

    private static final String[] SOL = {
            ".....O.....",
            "..O..O..O..",
            "...KKKKK...",
            ".OKYYYYYKO.",
            "..KYLLYYK..",
            "OOKYLYYYKOO",
            "..KYYYYYK..",
            ".OKYYYYYKO.",
            "...KKKKK...",
            "..O..O..O..",
            ".....O.....",
    };

    private static final String[] LUA = {
            "...KKKK...",
            ".KKMMMK...",
            ".KMMMK....",
            "KMMMK.....",
            "KMMMK.....",
            "KMMMK.....",
            "KMMMMK....",
            ".KMMMMKKK.",
            ".KKSMMMMK.",
            "...KKKKK..",
    };

    private static final String[] TRONCO = {
            "KKKKKKKKKKKK",
            "KEEEEEEEEEEK",
            "KErrrrrrrrEK",
            "KErEEEEEErEK",
            "KErErrrrErEK",
            "KErErEErErEK",
            "KErErEErErEK",
            "KErErrrrErEK",
            "KErEEEEEErEK",
            "KErrrrrrrrEK",
            "KEEEEEEEEEEK",
            "KKKKKKKKKKKK",
    };

    private static final String[] PEDRA = {
            "....KKKK....",
            "..KKLLGGKK..",
            ".KLLLGGGGDK.",
            ".KLGGGGGGDK.",
            "KLGGGDGGGGDK",
            "KGGGGGGGDGDK",
            "KGGDGGGGGGDK",
            "KGGGGGGGGDDK",
            ".KDDGGGDDDK.",
            "..KKKKKKKK..",
    };

    private static final String[] POCAO = {
            "...KKKK...",
            "...KCCK...",
            "...KKKK...",
            "...KggK...",
            "..KggggK..",
            ".KRRRRRRK.",
            "KRWRRRRRDK",
            "KRWRRRRRDK",
            "KRRRRRRRDK",
            "KRRRRRRDDK",
            ".KDDDDDDK.",
            "..KKKKKK..",
    };

    private static final String[] ESPADA = {
            ".........KKK",
            "........KLLK",
            ".......KLSK.",
            "......KLSK..",
            ".....KLSK...",
            ".KK.KLSK....",
            ".KGKLSK.....",
            "..KGSK......",
            "..KHGK......",
            ".KHKKGK.....",
            "KHK..KK.....",
            "KK..........",
    };

    private static final String[] MACHADO = {
            "...KKK......",
            "..KLSSK.....",
            ".KLSSSSK....",
            ".KSSSSKHK...",
            "..KSSKHHK...",
            "...KKKHHK...",
            "......KHHK..",
            ".......KHHK.",
            "........KHHK",
            ".........KHK",
            "..........K.",
    };

    private static final String[] BARRICADA = {
            ".K...K...K.",
            "KPK.KPK.KPK",
            "KPK.KPK.KPK",
            "KKKKKKKKKKK",
            "KPPPPPPPPPK",
            "KpppppppppK",
            "KKKKKKKKKKK",
            "KPK.KPK.KPK",
            "KPK.KPK.KPK",
            "KPK.KPK.KPK",
            "KpK.KpK.KpK",
            "KKK.KKK.KKK",
    };

    private final Map<String, Texture2D> cache = new HashMap<>();

    public Texture2D coracao() {
        return obter("coracao", CORACAO, "K", 0x2a0a0e, "R", 0xe0303c, "W", 0xffb0b0, "D", 0x9a1622);
    }

    public Texture2D moeda() {
        return obter("moeda", MOEDA, "K", 0x3d2a05, "Y", 0xf6c431, "L", 0xfff2a8, "O", 0xc28512);
    }

    public Texture2D caveira() {
        return obter("caveira", CAVEIRA, "K", 0x1a1414, "B", 0xeee6d6, "S", 0xb3a790);
    }

    public Texture2D sol() {
        return obter("sol", SOL, "K", 0x6b3d00, "Y", 0xffd23f, "L", 0xfff5b8, "O", 0xffa436);
    }

    public Texture2D lua() {
        return obter("lua", LUA, "K", 0x141b33, "M", 0xd6e2ff, "S", 0x9fb2e6);
    }

    /** @return o ícone do item, ou null se for um tipo de item sem desenho */
    public Texture2D doItem(Item item) {
        if (item instanceof WoodItem) {
            return obter("madeira", TRONCO, "K", 0x2e1a0b, "E", 0xc79a5b, "r", 0x8a5a2b);
        }
        if (item instanceof SandItem) {
            return obter("areia", PEDRA, "K", 0x5a4a28, "G", 0xd9c38a, "L", 0xf0e0b0, "D", 0xb89c5c);
        }
        if (item instanceof StoneItem) {
            return obter("pedra", PEDRA, "K", 0x1e1e22, "G", 0x8c8c94, "L", 0xc4c4cc, "D", 0x5a5a62);
        }
        if (item instanceof HealthPotion pocao) {
            return pocao.isUsed()
                    ? obter("pocaoVazia", POCAO, "K", 0x1b1b24, "C", 0x7a5230, "g", 0xbfe6ff, "R", 0x9ab4c4, "W", 0xffffff, "D", 0x6f8796)
                    : obter("pocao", POCAO, "K", 0x1b1b24, "C", 0x7a5230, "g", 0xbfe6ff, "R", 0xe2334a, "W", 0xffc2cb, "D", 0x9e1830);
        }
        if (item instanceof WoodenSword) {
            return obter("espadaMadeira", ESPADA, "K", 0x24160a, "L", 0xdcb27a, "S", 0xa8743d, "G", 0x7a4f25, "H", 0x5b3a1c);
        }
        if (item instanceof ReinforcedSword) {
            return obter("espadaReforcada", ESPADA, "K", 0x11131c, "L", 0xffffff, "S", 0x9fd8ff, "G", 0xf6c431, "H", 0x6a3b1d);
        }
        if (item instanceof StoneAxe) {
            return obter("machadoPedra", MACHADO, "K", 0x1e1e22, "L", 0xc4c4cc, "S", 0x8c8c94, "H", 0x8a5a2b);
        }
        if (item instanceof MeleeWeapon) {
            return obter("espada", ESPADA, "K", 0x11131c, "L", 0xffffff, "S", 0xb8c0cc, "G", 0x8c8c94, "H", 0x5b3a1c);
        }
        if (item instanceof BarricadeItem) {
            return obter("barricada", BARRICADA, "K", 0x2e1a0b, "P", 0xb5834a, "p", 0x8a5a2b);
        }
        return null;
    }

    /**
     * @param paleta pares letra, cor (0xRRGGBB), por exemplo {@code "K", 0x000000, "R", 0xff0000}
     */
    private Texture2D obter(String nome, String[] desenho, Object... paleta) {
        return cache.computeIfAbsent(nome, n -> criarTextura(desenho, paleta));
    }

    private static Texture2D criarTextura(String[] desenho, Object[] paleta) {
        Map<Character, ColorRGBA> cores = new HashMap<>();
        for (int i = 0; i < paleta.length; i += 2) {
            int rgb = (Integer) paleta[i + 1];
            // sem Desenho.cor: a textura é sRGB e é a placa gráfica que converte
            cores.put(((String) paleta[i]).charAt(0),
                    new ColorRGBA(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f, 1f));
        }
        int altura = desenho.length;
        int largura = desenho[0].length();
        // sRGB: as cores da paleta são as que se veem no ecrã (o motor tem correção gama ligada)
        Image imagem = new Image(Image.Format.RGBA8, largura, altura,
                ByteBuffer.allocateDirect(largura * altura * 4), ColorSpace.sRGB);
        ImageRaster raster = ImageRaster.create(imagem);
        for (int linha = 0; linha < altura; linha++) {
            if (desenho[linha].length() != largura) {
                throw new IllegalArgumentException("Todas as linhas do desenho têm de ter " + largura + " píxeis");
            }
            for (int x = 0; x < largura; x++) {
                ColorRGBA c = cores.getOrDefault(desenho[linha].charAt(x), ColorRGBA.BlackNoAlpha);
                raster.setPixel(x, altura - 1 - linha, c); // a 1.ª linha do desenho é a de cima
            }
        }
        Texture2D textura = new Texture2D(imagem);
        textura.setMagFilter(Texture.MagFilter.Nearest); // píxeis nítidos ao ampliar
        textura.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
        return textura;
    }
}
