package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.texture.Image;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.texture.image.ImageRaster;
import jogo.acoes.OuvinteMensagens;
import jogo.acoes.SistemaConstrucao;
import jogo.gameobject.character.Boss;
import jogo.gameobject.character.Player;
import jogo.gameobject.ciclo.Fase;
import jogo.gameobject.ciclo.GestorFases;
import jogo.gameobject.ciclo.OuvinteFimDeJogo;
import jogo.gameobject.ciclo.ResultadoJogo;
import jogo.gameobject.ciclo.OuvinteFases;
import jogo.gameobject.combate.AtaqueCorpoACorpo;
import jogo.gameobject.item.Colocavel;
import jogo.gameobject.item.HealthPotion;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.MeleeWeapon;
import jogo.gameobject.item.Stackable;
import jogo.gameobject.wave.GestorWaves;
import jogo.gameobject.wave.OuvinteWaves;
import jogo.gameobject.wave.Wave;
import jogo.hud.BarraHud;
import jogo.hud.Desenho;
import jogo.hud.Icones;
import jogo.hud.PainelHud;
import jogo.hud.SlotHud;
import jogo.hud.TextoHud;
import jogo.inventory.Inventory;
import jogo.persistence.EntradaHighscore;

import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * HUD do jogo: tudo o que está desenhado por cima do mundo.
 * <ul>
 *   <li>em cima à esquerda, a fase (dia/noite) e quanto falta para mudar;</li>
 *   <li>em cima ao centro, a wave e quantos inimigos faltam e, por baixo, a vida do boss;</li>
 *   <li>em cima à direita, os points;</li>
 *   <li>em baixo, a vida, a arma com que o jogador bate e o inventário;</li>
 *   <li>no meio, a mira e os avisos ("A noite 3 chegou!", "Apanhaste Madeira x5");</li>
 *   <li>quando o jogo acaba, o ecrã de fim por cima de tudo: vitória ou derrota,
 *       o lugar no highscore e os melhores resultados.</li>
 * </ul>
 * Só lê o estado da camada de jogo ({@link Player}, {@link GestorFases},
 * {@link GestorWaves}); não muda nada. O HUD é desenhado num espaço de 720 píxeis
 * de altura e depois escalado, para ficar com o mesmo aspeto em qualquer resolução.
 */
public class HudAppState extends BaseAppState
        implements OuvinteFases, OuvinteWaves, OuvinteMensagens, OuvinteFimDeJogo {

    private static final float ALTURA_REFERENCIA = 720f;
    private static final float MARGEM = 14f;
    private static final float ESPACO_SLOTS = 6f;
    private static final float LARGURA_VIDA = 220f;

    private static final float DURACAO_AVISO = 4f;
    /** Os avisos das ações (apanhar, fabricar, comprar) duram menos, para não taparem os da noite. */
    private static final float DURACAO_AVISO_ACAO = 2.2f;
    private static final float ENTRADA_AVISO = 0.3f;
    private static final float SAIDA_AVISO = 0.7f;
    private static final float DURACAO_POPUP = 1.4f;
    private static final float VIDA_BAIXA = 0.3f;
    private static final float LARGURA_BOSS = 420f;
    /** Avisos à espera de vez; se houver mais do que estes, os mais antigos perdem-se. */
    private static final int MAXIMO_AVISOS_EM_FILA = 3;
    private static final float LARGURA_FIM = 560f;
    /** Quantos resultados do top aparecem no ecrã de fim. */
    private static final int LINHAS_TOP = 5;

    private static final ColorRGBA BRANCO = Desenho.cor(0xffffff);
    private static final ColorRGBA CINZENTO = Desenho.cor(0xb8bfcf);
    private static final ColorRGBA DOURADO = Desenho.cor(0xffd24a);
    private static final ColorRGBA VERMELHO = Desenho.cor(0xff5a5a);
    private static final ColorRGBA VERDE = Desenho.cor(0x6ee26e);
    private static final ColorRGBA AZUL_NOITE = Desenho.cor(0x9fb8ff);
    private static final ColorRGBA AMARELO_DIA = Desenho.cor(0xffd23f);
    private static final ColorRGBA COR_VIDA = Desenho.cor(0xe0303c);
    private static final ColorRGBA COR_VIDA_BAIXA = Desenho.cor(0xff6060);
    private static final ColorRGBA ROXO_BOSS = Desenho.cor(0xc060ff);

    private final Node guiNode;
    private final AssetManager assetManager;
    private final GestorFases gestorFases;
    private final GestorWaves gestorWaves;
    private final Player jogador;
    private final AtaqueCorpoACorpo ataque;
    private final Icones icones = new Icones();
    /** Durabilidade com que cada arma apareceu (a máxima): as armas não guardam o valor inicial. */
    private final Map<MeleeWeapon, Integer> durabilidadeInicial = new WeakHashMap<>();

    private final Node raiz = new Node("HUD");
    private float largura;  // tamanho do ecrã em píxeis do HUD
    private float altura;
    private float tempo = 0f;

    // efeitos de ecrã inteiro
    private Geometry clarao;   // pisca a vermelho ao levar dano
    private Geometry vinheta;  // bordas vermelhas com pouca vida
    private float alfaClarao = 0f;
    private ColorRGBA corClarao = ColorRGBA.Red;

    // mira
    private Geometry[] mira;

    // fase (em cima à esquerda)
    private PainelHud painelFase;
    private Geometry iconeFase;
    private TextoHud tituloFase;
    private TextoHud subFase;
    private BarraHud barraFase;
    private TextoHud dicaFase;

    // wave (em cima ao centro)
    private PainelHud painelWave;
    private Geometry iconeWave;
    private TextoHud tituloWave;
    private TextoHud subWave;
    private BarraHud barraWave;
    private Wave waveMostrada;

    // boss (por baixo da wave)
    private PainelHud painelBoss;
    private TextoHud nomeBoss;
    private TextoHud subBoss;
    private BarraHud barraBoss;
    private Boss bossMostrado;

    // points (em cima à direita)
    private PainelHud painelPoints;
    private Geometry iconeMoeda;
    private TextoHud textoPoints;
    private TextoHud subPoints;
    private TextoHud popupPoints;
    private float pointsMostrados;
    private int pointsAnteriores;
    private int popupValor = 0;
    private float tempoPopup = 0f;

    // vida, arma e inventário (em baixo)
    private Geometry iconeCoracao;
    private BarraHud barraVida;
    private TextoHud textoVida;
    private TextoHud textoPocao;
    private TextoHud textoArma;
    private TextoHud textoBloco;
    private SistemaConstrucao construcao; // null: não mostra o bloco a colocar
    private SlotHud[] slots;
    private int vidaAnterior;

    // aviso (no meio)
    private Node aviso;
    private TextoHud tituloAviso;
    private TextoHud subAviso;
    private float tempoAviso = 0f;
    private float duracaoAviso = DURACAO_AVISO;
    private final Deque<Aviso> avisosEmFila = new ArrayDeque<>();

    // ecrã de fim de jogo (por cima de tudo)
    private Node ecraFim;
    private Geometry fundoFim;
    private PainelHud painelFim;
    private TextoHud tituloFim;
    private TextoHud resumoFim;
    private TextoHud lugarFim;
    private TextoHud cabecalhoTop;
    private TextoHud[] linhasTop;
    private TextoHud rodapeFim;
    private ResultadoJogo resultadoFim; // null enquanto o jogo decorre
    private float tempoFim = 0f;

    /** Um aviso no meio do ecrã: título grande, subtítulo, a cor do título e quanto tempo fica. */
    private record Aviso(String titulo, String sub, ColorRGBA cor, float duracao) { }

    /**
     * @param guiNode       nó do motor onde se desenha a interface
     * @param assetManager  para a fonte e os materiais
     * @param gestorFases   dia/noite e tempo que falta
     * @param gestorWaves   wave atual e inimigos que faltam
     * @param jogador       vida, points e inventário
     * @param ataque        para saber com que arma o jogador está a bater
     */
    public HudAppState(Node guiNode, AssetManager assetManager, GestorFases gestorFases,
                       GestorWaves gestorWaves, Player jogador, AtaqueCorpoACorpo ataque) {
        this.guiNode = guiNode;
        this.assetManager = assetManager;
        this.gestorFases = gestorFases;
        this.gestorWaves = gestorWaves;
        this.jogador = jogador;
        this.ataque = ataque;
    }

    @Override
    protected void initialize(Application app) {
        BitmapFont fonte = assetManager.loadFont("Interface/Fonts/Default.fnt");

        clarao = Desenho.retangulo(assetManager, "clarao", ColorRGBA.BlackNoAlpha);
        vinheta = Desenho.imagem(assetManager, "vinheta", criarTexturaVinheta());
        Desenho.mudarCor(vinheta, ColorRGBA.BlackNoAlpha);
        raiz.attachChild(clarao);
        raiz.attachChild(vinheta);

        criarMira();
        criarPainelFase(fonte);
        criarPainelWave(fonte);
        criarPainelBoss(fonte);
        criarPainelPoints(fonte);
        criarVidaEInventario(fonte);

        aviso = new Node("aviso");
        tituloAviso = new TextoHud(fonte, 2.2f);
        subAviso = new TextoHud(fonte, 1.1f);
        aviso.attachChild(tituloAviso);
        aviso.attachChild(subAviso);
        raiz.attachChild(aviso);

        criarEcraFim(fonte);

        pointsAnteriores = jogador.getPointsBalance();
        pointsMostrados = pointsAnteriores;
        vidaAnterior = jogador.getHealth();
        barraVida.setValorImediato(fracaoVida());

        guiNode.attachChild(raiz);
        gestorFases.adicionarOuvinte(this);
        gestorWaves.adicionarOuvinte(this);
    }

    private void criarMira() {
        mira = new Geometry[]{
                Desenho.retangulo(assetManager, "miraSombraH", Desenho.cor(0x000000, 0.5f)),
                Desenho.retangulo(assetManager, "miraSombraV", Desenho.cor(0x000000, 0.5f)),
                Desenho.retangulo(assetManager, "miraH", Desenho.cor(0xffffff, 0.9f)),
                Desenho.retangulo(assetManager, "miraV", Desenho.cor(0xffffff, 0.9f)),
        };
        for (Geometry g : mira) {
            raiz.attachChild(g);
        }
    }

    private void criarPainelFase(BitmapFont fonte) {
        painelFase = new PainelHud(assetManager, AMARELO_DIA);
        iconeFase = Desenho.imagem(assetManager, "iconeFase", icones.sol());
        tituloFase = new TextoHud(fonte, 1.2f);
        subFase = new TextoHud(fonte, 0.9f);
        barraFase = new BarraHud(assetManager, AMARELO_DIA, AMARELO_DIA);
        dicaFase = new TextoHud(fonte, 0.8f);
        dicaFase.setTexto("[N] saltar o dia");
        dicaFase.setCor(CINZENTO);
        painelFase.attachChild(iconeFase);
        painelFase.attachChild(tituloFase);
        painelFase.attachChild(subFase);
        painelFase.attachChild(barraFase);
        raiz.attachChild(painelFase);
        raiz.attachChild(dicaFase);
    }

    private void criarPainelWave(BitmapFont fonte) {
        painelWave = new PainelHud(assetManager, VERMELHO);
        iconeWave = Desenho.imagem(assetManager, "iconeWave", icones.caveira());
        tituloWave = new TextoHud(fonte, 1.2f);
        subWave = new TextoHud(fonte, 0.9f);
        barraWave = new BarraHud(assetManager, Desenho.cor(0xc0283a), Desenho.cor(0xf0904a));
        painelWave.attachChild(iconeWave);
        painelWave.attachChild(tituloWave);
        painelWave.attachChild(subWave);
        painelWave.attachChild(barraWave);
        raiz.attachChild(painelWave);
    }

    private void criarEcraFim(BitmapFont fonte) {
        ecraFim = new Node("fimDeJogo");
        fundoFim = Desenho.retangulo(assetManager, "fundoFim", Desenho.cor(0x000000, 0.8f));
        painelFim = new PainelHud(assetManager, DOURADO);
        tituloFim = new TextoHud(fonte, 2.6f);
        resumoFim = new TextoHud(fonte, 1.05f);
        lugarFim = new TextoHud(fonte, 1f);
        cabecalhoTop = new TextoHud(fonte, 0.85f);
        cabecalhoTop.setTexto("MELHORES RESULTADOS");
        cabecalhoTop.setCor(CINZENTO);
        rodapeFim = new TextoHud(fonte, 0.95f);
        rodapeFim.setTexto("[R] jogar outra vez      [Esc] sair");
        rodapeFim.setCor(BRANCO);
        painelFim.attachChild(tituloFim);
        painelFim.attachChild(resumoFim);
        painelFim.attachChild(lugarFim);
        painelFim.attachChild(cabecalhoTop);
        painelFim.attachChild(rodapeFim);
        linhasTop = new TextoHud[LINHAS_TOP];
        for (int i = 0; i < linhasTop.length; i++) {
            linhasTop[i] = new TextoHud(fonte, 0.9f);
            painelFim.attachChild(linhasTop[i]);
        }
        ecraFim.attachChild(fundoFim);
        ecraFim.attachChild(painelFim);
        raiz.attachChild(ecraFim);
        ecraFim.setCullHint(Node.CullHint.Always);
    }

    private void criarPainelBoss(BitmapFont fonte) {
        painelBoss = new PainelHud(assetManager, ROXO_BOSS);
        nomeBoss = new TextoHud(fonte, 1.1f);
        subBoss = new TextoHud(fonte, 0.85f);
        barraBoss = new BarraHud(assetManager, Desenho.cor(0x9a2ad0), Desenho.cor(0xf0904a));
        painelBoss.attachChild(nomeBoss);
        painelBoss.attachChild(subBoss);
        painelBoss.attachChild(barraBoss);
        raiz.attachChild(painelBoss);
    }

    private void criarPainelPoints(BitmapFont fonte) {
        painelPoints = new PainelHud(assetManager, DOURADO);
        iconeMoeda = Desenho.imagem(assetManager, "iconeMoeda", icones.moeda());
        textoPoints = new TextoHud(fonte, 1.5f);
        textoPoints.setCor(DOURADO);
        subPoints = new TextoHud(fonte, 0.85f);
        subPoints.setCor(CINZENTO);
        popupPoints = new TextoHud(fonte, 1.2f);
        painelPoints.attachChild(iconeMoeda);
        painelPoints.attachChild(textoPoints);
        painelPoints.attachChild(subPoints);
        raiz.attachChild(painelPoints);
        raiz.attachChild(popupPoints);
    }

    private void criarVidaEInventario(BitmapFont fonte) {
        iconeCoracao = Desenho.imagem(assetManager, "iconeCoracao", icones.coracao());
        barraVida = new BarraHud(assetManager, COR_VIDA, Desenho.cor(0xf0904a));
        textoVida = new TextoHud(fonte, 0.9f);
        textoPocao = new TextoHud(fonte, 0.8f);
        textoArma = new TextoHud(fonte, 0.85f);
        textoBloco = new TextoHud(fonte, 0.8f);
        raiz.attachChild(textoBloco);
        raiz.attachChild(textoPocao);
        raiz.attachChild(iconeCoracao);
        raiz.attachChild(barraVida);
        raiz.attachChild(textoVida);
        raiz.attachChild(textoArma);

        slots = new SlotHud[jogador.getInventory().getCapacity()];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = new SlotHud(assetManager, fonte);
            raiz.attachChild(slots[i]);
        }
    }

    @Override
    public void update(float tpf) {
        tempo += tpf;
        ajustarEscala();
        atualizarEfeitos(tpf);
        atualizarMira();
        atualizarFase(tpf);
        atualizarWave(tpf);
        atualizarBoss(tpf);
        atualizarPoints(tpf);
        atualizarVida(tpf);
        atualizarInventario();
        atualizarAviso(tpf);
        atualizarEcraFim(tpf);
    }

    /** O HUD é desenhado para 720 de altura; noutras resoluções escala-se tudo de uma vez. */
    private void ajustarEscala() {
        float w = getApplication().getCamera().getWidth();
        float h = getApplication().getCamera().getHeight();
        float escala = Math.max(0.75f, h / ALTURA_REFERENCIA);
        raiz.setLocalScale(escala, escala, 1f);
        largura = w / escala;
        altura = h / escala;
    }

    // ---------------------------------------------------------------- efeitos

    private void atualizarEfeitos(float tpf) {
        Desenho.colocar(clarao, 0f, 0f, largura, altura, -2f);
        Desenho.colocar(vinheta, 0f, 0f, largura, altura, -1.9f);

        alfaClarao = Math.max(0f, alfaClarao - tpf * 1.6f);
        Desenho.mudarCor(clarao, new ColorRGBA(corClarao.r, corClarao.g, corClarao.b, alfaClarao));

        // com pouca vida as bordas do ecrã pulsam a vermelho, mais forte quanto menos vida
        float vida = fracaoVida();
        float alfaVinheta = 0f;
        if (jogador.estaVivo() && vida <= VIDA_BAIXA) {
            float gravidade = 1f - vida / VIDA_BAIXA;
            alfaVinheta = (0.35f + 0.4f * gravidade) * (0.75f + 0.25f * FastMath.sin(tempo * 5f));
        } else if (!jogador.estaVivo()) {
            alfaVinheta = 0.85f;
        }
        Desenho.mudarCor(vinheta, new ColorRGBA(0.75f, 0f, 0.02f, alfaVinheta));
    }

    /** Textura branca, transparente no meio e cada vez mais opaca para as bordas. */
    private static Texture2D criarTexturaVinheta() {
        int n = 64;
        Image imagem = new Image(Image.Format.RGBA8, n, n, ByteBuffer.allocateDirect(n * n * 4), ColorSpace.Linear);
        ImageRaster raster = ImageRaster.create(imagem);
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                float dx = (x + 0.5f) / n * 2f - 1f;
                float dy = (y + 0.5f) / n * 2f - 1f;
                float d = FastMath.sqrt(dx * dx + dy * dy) / FastMath.sqrt(2f);
                float t = FastMath.clamp((d - 0.45f) / 0.55f, 0f, 1f);
                raster.setPixel(x, y, new ColorRGBA(1f, 1f, 1f, t * t * (3f - 2f * t)));
            }
        }
        Texture2D textura = new Texture2D(imagem);
        textura.setMagFilter(Texture.MagFilter.Bilinear);
        textura.setWrap(Texture.WrapMode.EdgeClamp);
        return textura;
    }

    private void atualizarMira() {
        float cx = largura / 2f;
        float cy = altura / 2f;
        float tam = 16f;
        float esp = 2f;
        Desenho.colocar(mira[0], cx - tam / 2f - 1f, cy - esp / 2f - 1f, tam + 2f, esp + 2f, 3f);
        Desenho.colocar(mira[1], cx - esp / 2f - 1f, cy - tam / 2f - 1f, esp + 2f, tam + 2f, 3f);
        Desenho.colocar(mira[2], cx - tam / 2f, cy - esp / 2f, tam, esp, 3.1f);
        Desenho.colocar(mira[3], cx - esp / 2f, cy - tam / 2f, esp, tam, 3.1f);
    }

    // ---------------------------------------------------------------- fase

    private void atualizarFase(float tpf) {
        boolean dia = gestorFases.getFase() == Fase.DIA;
        int n = gestorFases.getNumero();
        float restante = gestorFases.getTempoRestante();

        Desenho.mudarImagem(iconeFase, dia ? icones.sol() : icones.lua());
        painelFase.setCorRisca(dia ? AMARELO_DIA : AZUL_NOITE);
        barraFase.setCorEnchimento(dia ? AMARELO_DIA : AZUL_NOITE);
        tituloFase.setTexto((dia ? "DIA " : "NOITE ") + n);
        tituloFase.setCor(dia ? BRANCO : AZUL_NOITE);
        subFase.setTexto((dia ? "Noite em " : "Amanhece em ") + formatarTempo(restante));
        // nos últimos 10 s do dia o aviso fica a piscar
        boolean quaseNoite = dia && restante <= 10f;
        subFase.setCor(quaseNoite && FastMath.sin(tempo * 8f) > 0f ? VERMELHO : CINZENTO);
        barraFase.setValorImediato(1f - gestorFases.getProgresso());

        float w = 236f;
        float h = alturaPainel(tituloFase, subFase);
        painelFase.setTamanho(w, h);
        painelFase.setLocalTranslation(MARGEM, altura - MARGEM - h, 0f);
        Desenho.colocar(iconeFase, 12f, (h - 33f) / 2f + 2f, 33f, 33f, 1f);
        colocarTitulos(tituloFase, subFase, 58f, h);
        barraFase.setTamanho(w - 58f - 14f, 4f);
        barraFase.setLocalTranslation(58f, 10f, 1f);

        dicaFase.setCullHint(dia ? Node.CullHint.Inherit : Node.CullHint.Always);
        dicaFase.colocar(MARGEM + 4f, altura - MARGEM - h - 6f, 1f);
    }

    // ---------------------------------------------------------------- wave

    private void atualizarWave(float tpf) {
        Wave wave = gestorWaves.getWaveAtual();
        int n = gestorFases.getNumero();
        boolean dia = gestorFases.getFase() == Fase.DIA;
        boolean acabaram = n > GestorWaves.TOTAL_WAVES;

        if (wave != null) {
            if (wave != waveMostrada) {
                barraWave.setValorImediato(1f); // wave nova: barra cheia sem animar
                waveMostrada = wave;
            }
            int restantes = wave.getRestantes();
            tituloWave.setTexto("WAVE " + wave.getNumero() + " / " + GestorWaves.TOTAL_WAVES);
            tituloWave.setCor(BRANCO);
            subWave.setTexto(restantes + (restantes == 1 ? " inimigo restante" : " inimigos restantes"));
            barraWave.setValor((float) restantes / wave.getTotalInimigos());
            painelWave.setCorRisca(VERMELHO);
        } else if (acabaram) {
            tituloWave.setTexto("TODAS AS WAVES VENCIDAS");
            tituloWave.setCor(DOURADO);
            subWave.setTexto("Sobreviveste a " + GestorWaves.TOTAL_WAVES + " noites!");
            barraWave.setValor(0f);
            painelWave.setCorRisca(DOURADO);
        } else if (dia) {
            tituloWave.setTexto("PROXIMA: WAVE " + n + " / " + GestorWaves.TOTAL_WAVES);
            tituloWave.setCor(CINZENTO);
            subWave.setTexto("Chega ao anoitecer");
            barraWave.setValor(0f);
            painelWave.setCorRisca(Desenho.cor(0x6a7088));
        } else {
            tituloWave.setTexto("WAVE " + n + " LIMPA");
            tituloWave.setCor(VERDE);
            subWave.setTexto("Aguenta ate amanhecer");
            barraWave.setValor(0f);
            painelWave.setCorRisca(VERDE);
        }
        if (wave == null) {
            waveMostrada = null;
        }
        barraWave.setCullHint(wave != null ? Node.CullHint.Inherit : Node.CullHint.Always);
        barraWave.atualizar(tpf);

        float w = Math.max(300f, 58f + tituloWave.getLargura() + 18f);
        float h = alturaPainel(tituloWave, subWave);
        painelWave.setTamanho(w, h);
        painelWave.setLocalTranslation((largura - w) / 2f, altura - MARGEM - h, 0f);
        Desenho.colocar(iconeWave, 14f, (h - 27f) / 2f + 2f, 30f, 27f, 1f);
        colocarTitulos(tituloWave, subWave, 58f, h);
        barraWave.setTamanho(w - 58f - 14f, 5f);
        barraWave.setLocalTranslation(58f, 10f, 1f);
    }

    // ---------------------------------------------------------------- boss

    /** Nome, fase e vida do boss vivo, logo por baixo do painel da wave. */
    private void atualizarBoss(float tpf) {
        Boss boss = gestorWaves.getBossAtual();
        if (boss == null) {
            painelBoss.setCullHint(Node.CullHint.Always);
            bossMostrado = null;
            return;
        }
        painelBoss.setCullHint(Node.CullHint.Inherit);
        if (boss != bossMostrado) {
            barraBoss.setValorImediato(1f); // boss novo: barra cheia sem animar
            bossMostrado = boss;
        }
        boolean furioso = boss.isEnfurecido();
        nomeBoss.setTexto(boss.getName().toUpperCase(Locale.ROOT));
        nomeBoss.setCor(furioso && FastMath.sin(tempo * 8f) > 0f ? VERMELHO : BRANCO);
        subBoss.setTexto((furioso ? "ENFURECIDO  -  " : "") + "fase " + boss.getFase() + " / "
                + boss.getNumeroFases() + "  -  " + boss.getHealth() + " / " + boss.getMaxHealth());
        subBoss.setCor(furioso ? VERMELHO : CINZENTO);
        barraBoss.setValor((float) boss.getHealth() / boss.getMaxHealth());
        barraBoss.atualizar(tpf);

        float w = Math.max(LARGURA_BOSS, 28f + Math.max(nomeBoss.getLargura(), subBoss.getLargura()));
        float h = alturaPainel(nomeBoss, subBoss);
        float yWave = painelWave.getLocalTranslation().y;
        painelBoss.setTamanho(w, h);
        painelBoss.setLocalTranslation((largura - w) / 2f, yWave - 8f - h, 0f);
        colocarTitulos(nomeBoss, subBoss, 14f, h);
        barraBoss.setTamanho(w - 28f, 6f);
        barraBoss.setLocalTranslation(14f, 9f, 1f);
    }

    // ---------------------------------------------------------------- points

    private void atualizarPoints(float tpf) {
        int points = jogador.getPointsBalance();
        int diferenca = points - pointsAnteriores;
        if (diferenca != 0) {
            // se ainda há um "+N" no ecrã do mesmo sinal, soma-se em vez de aparecer outro
            popupValor = tempoPopup > 0f && Integer.signum(popupValor) == Integer.signum(diferenca)
                    ? popupValor + diferenca : diferenca;
            tempoPopup = DURACAO_POPUP;
            pointsAnteriores = points;
        }
        // o número sobe a contar em vez de saltar
        pointsMostrados += (points - pointsMostrados) * Math.min(1f, tpf * 6f);
        if (Math.abs(points - pointsMostrados) < 0.5f) {
            pointsMostrados = points;
        }
        textoPoints.setTexto(String.valueOf(Math.round(pointsMostrados)));
        subPoints.setTexto("points  -  total " + jogador.getTotalScore());

        float h = alturaPainel(textoPoints, subPoints);
        float w = Math.max(190f, 56f + Math.max(textoPoints.getLargura(), subPoints.getLargura()) + 16f);
        float x = largura - MARGEM - w;
        float y = altura - MARGEM - h;
        painelPoints.setTamanho(w, h);
        painelPoints.setLocalTranslation(x, y, 0f);
        Desenho.colocar(iconeMoeda, 14f, (h - 30f) / 2f, 30f, 30f, 1f);
        colocarTitulos(textoPoints, subPoints, 56f, h);

        if (tempoPopup > 0f) {
            tempoPopup -= tpf;
            float t = 1f - tempoPopup / DURACAO_POPUP; // 0 a 1
            popupPoints.setTexto((popupValor > 0 ? "+" : "") + popupValor);
            popupPoints.setCor(popupValor > 0 ? DOURADO : VERMELHO);
            popupPoints.setAlfa(Math.min(1f, (1f - t) * 3f));
            popupPoints.colocarDireita(x + w - 8f, y - 8f - 18f * t, 2f);
        } else {
            popupPoints.setTexto("");
        }
    }

    // ---------------------------------------------------------------- vida e inventário

    private void atualizarVida(float tpf) {
        int vida = jogador.getHealth();
        if (vida < vidaAnterior) {
            alfaClarao = Math.min(0.45f, 0.15f + 0.6f * (vidaAnterior - vida) / jogador.getMaxHealth());
            corClarao = ColorRGBA.Red;
        } else if (vida > vidaAnterior) {
            alfaClarao = 0.12f;
            corClarao = ColorRGBA.Green;
        }
        vidaAnterior = vida;

        float fracao = fracaoVida();
        barraVida.setValor(fracao);
        boolean baixa = fracao <= VIDA_BAIXA;
        barraVida.setCorEnchimento(baixa && FastMath.sin(tempo * 8f) > 0f ? COR_VIDA_BAIXA : COR_VIDA);
        barraVida.atualizar(tpf);
        textoVida.setTexto(vida + " / " + jogador.getMaxHealth());

        float larguraHotbar = larguraHotbar();
        float x0 = (largura - larguraHotbar) / 2f;
        float yLinha = MARGEM + 4f + SlotHud.TAMANHO + 16f;
        float alturaBarra = 18f;
        // o coração bate mais depressa com pouca vida
        float batida = baixa ? 1f + 0.12f * Math.max(0f, FastMath.sin(tempo * 9f)) : 1f;
        float lc = 22f * batida;
        float ac = 20f * batida;
        Desenho.colocar(iconeCoracao, x0 + 11f - lc / 2f, yLinha + alturaBarra / 2f - ac / 2f, lc, ac, 1f);
        barraVida.setTamanho(LARGURA_VIDA, alturaBarra);
        barraVida.setLocalTranslation(x0 + 30f, yLinha, 0f);
        textoVida.colocarCentrado(x0 + 30f + LARGURA_VIDA / 2f, yLinha + alturaBarra / 2f + textoVida.getAltura() / 2f, 1f);
    }

    private void atualizarInventario() {
        Inventory inventario = jogador.getInventory();
        List<Item> itens = inventario.getItems();
        MeleeWeapon arma = ataque.getArmaAtual();

        float x0 = (largura - larguraHotbar()) / 2f;
        for (int i = 0; i < slots.length; i++) {
            slots[i].setLocalTranslation(x0 + i * (SlotHud.TAMANHO + ESPACO_SLOTS), MARGEM + 4f, 0f);
            if (i >= itens.size()) {
                slots[i].mostrarVazio();
                continue;
            }
            Item item = itens.get(i);
            int quantidade = item instanceof Stackable pilha ? pilha.getQuantity() : 1;
            float durabilidade = -1f;
            if (item instanceof MeleeWeapon m) {
                int inicial = durabilidadeInicial.merge(m, m.getDurability(), Math::max);
                durabilidade = (float) m.getDurability() / inicial;
            }
            slots[i].mostrar(icones.doItem(item), item.getName(), quantidade, durabilidade, item == arma);
        }

        textoArma.setTexto(arma != null
                ? arma.getName() + "  -  dano " + arma.getDamage()
                : "Punhos  -  dano " + AtaqueCorpoACorpo.DANO_PUNHO);
        textoArma.setCor(arma != null ? DOURADO : CINZENTO);
        float yLinha = MARGEM + 4f + SlotHud.TAMANHO + 16f;
        textoArma.colocarDireita(x0 + larguraHotbar(), yLinha + 9f + textoArma.getAltura() / 2f, 1f);

        // por cima da arma: o bloco que o E coloca (escolhido com Q)
        Colocavel bloco = construcao != null ? construcao.getItemEscolhido() : null;
        textoBloco.setTexto(bloco == null ? "" : "Bloco: " + bloco.getTipoBloco().getNome()
                + " x" + bloco.getQuantity() + "  [Q] muda  [E] coloca");
        textoBloco.setCor(CINZENTO);
        textoBloco.colocarDireita(x0 + larguraHotbar(),
                yLinha + 9f + textoArma.getAltura() / 2f + textoBloco.getAltura() + 2f, 1f);

        int pocoes = 0;
        for (Item item : itens) {
            if (item instanceof HealthPotion p && !p.isUsed()) {
                pocoes++;
            }
        }
        textoPocao.setTexto(pocoes == 0 ? "" : "Pocao x" + pocoes + "  [H] beber");
        textoPocao.setCor(VERDE);
        textoPocao.colocar(x0, yLinha + 18f + textoPocao.getAltura() + 2f, 1f);
    }

    /** @param construcao para mostrar o bloco que a tecla E coloca (null para não mostrar) */
    public void setConstrucao(SistemaConstrucao construcao) {
        this.construcao = construcao;
    }

    private float larguraHotbar() {
        return slots.length * SlotHud.TAMANHO + (slots.length - 1) * ESPACO_SLOTS;
    }

    private float fracaoVida() {
        return (float) jogador.getHealth() / jogador.getMaxHealth();
    }

    // ---------------------------------------------------------------- avisos

    /** Põe um aviso na fila: aparece quando os anteriores acabarem. */
    private void mostrarAviso(String titulo, String sub, ColorRGBA cor) {
        mostrarAviso(titulo, sub, cor, DURACAO_AVISO);
    }

    /** Põe um aviso na fila, com a duração dada: aparece quando os anteriores acabarem. */
    private void mostrarAviso(String titulo, String sub, ColorRGBA cor, float duracao) {
        if (resultadoFim != null) {
            return; // com o ecrã de fim à frente, os avisos já não interessam
        }
        if (avisosEmFila.size() >= MAXIMO_AVISOS_EM_FILA) {
            avisosEmFila.removeFirst();
        }
        avisosEmFila.addLast(new Aviso(titulo, sub, cor, duracao));
    }

    private void atualizarAviso(float tpf) {
        if (tempoAviso <= 0f && !avisosEmFila.isEmpty()) {
            Aviso proximo = avisosEmFila.removeFirst();
            tituloAviso.setTexto(proximo.titulo());
            tituloAviso.setCor(proximo.cor());
            subAviso.setTexto(proximo.sub());
            subAviso.setCor(BRANCO);
            tempoAviso = proximo.duracao();
            duracaoAviso = proximo.duracao();
        }
        if (tempoAviso <= 0f) {
            aviso.setCullHint(Node.CullHint.Always);
            return;
        }
        tempoAviso -= tpf;
        float passou = duracaoAviso - tempoAviso;
        float entrada = Math.min(1f, passou / ENTRADA_AVISO);
        float alfa = Math.min(entrada, Math.max(0f, tempoAviso / SAIDA_AVISO));
        // entra um pouco maior e encolhe para o tamanho normal
        float escala = 1f + 0.25f * (1f - entrada) * (1f - entrada);

        aviso.setCullHint(Node.CullHint.Inherit);
        aviso.setLocalTranslation(largura / 2f, altura * 0.7f, 4f);
        aviso.setLocalScale(escala, escala, 1f);
        tituloAviso.setAlfa(alfa);
        subAviso.setAlfa(alfa);
        tituloAviso.colocarCentrado(0f, tituloAviso.getAltura() / 2f, 0f);
        subAviso.colocarCentrado(0f, -tituloAviso.getAltura() / 2f, 0f);
    }

    @Override
    public void aoComecarNoite(int noite) {
        Wave wave = gestorWaves.getWaveAtual(); // o gestor de waves é avisado antes do HUD
        String sub;
        if (wave == null) {
            sub = "Uma noite calma...";
        } else if (wave.temBoss()) {
            sub = "Wave " + wave.getNumero() + ": " + wave.getTotalInimigos() + " inimigos, com um BOSS!";
        } else {
            sub = "Wave " + wave.getNumero() + ": " + wave.getTotalInimigos() + " inimigos a caminho";
        }
        mostrarAviso("A noite " + noite + " chegou!", sub, Desenho.cor(0xff5a4d));
    }

    @Override
    public void aoComecarDia(int dia) {
        mostrarAviso("Amanheceu - Dia " + dia,
                "Tens " + formatarTempo(gestorFases.getTempoRestante()) + " para te preparares",
                Desenho.cor(0xffd966));
    }

    @Override
    public void aoMostrarMensagem(String titulo, String detalhe, boolean sucesso) {
        mostrarAviso(titulo, detalhe, sucesso ? VERDE : VERMELHO, DURACAO_AVISO_ACAO);
    }

    @Override
    public void aoComecarWave(Wave wave) {
        // o aviso da noite já anuncia a wave
    }

    @Override
    public void aoTerminarWave(Wave wave, boolean limpa, int bonus) {
        // se não foi limpa é porque amanheceu, e o aviso do dia já aparece
        if (limpa) {
            mostrarAviso("Wave " + wave.getNumero() + " limpa!", "+" + bonus + " points de bonus", VERDE);
        }
    }

    @Override
    public void aoAparecerBoss(Boss boss) {
        mostrarAviso("BOSS: " + boss.getName(), boss.getDica(), ROXO_BOSS);
    }

    @Override
    public void aoDerrotarBoss(Boss boss) {
        Wave wave = gestorWaves.getWaveAtual();
        if (wave != null && wave.getNumero() >= GestorWaves.TOTAL_WAVES) {
            mostrarAviso("VITORIA!", "Derrotaste o " + boss.getName() + " e salvaste a floresta!", DOURADO);
        } else {
            mostrarAviso(boss.getName() + " derrotado!", "+" + boss.getPontos() + " points", DOURADO);
        }
    }

    // ---------------------------------------------------------------- fim de jogo

    /** Ecrã de fim: escurece o jogo e mostra o resultado e o top, a aparecer devagar. */
    private void atualizarEcraFim(float tpf) {
        if (resultadoFim == null) {
            ecraFim.setCullHint(Node.CullHint.Always);
            return;
        }
        ecraFim.setCullHint(Node.CullHint.Inherit);
        tempoFim += tpf;
        float alfa = Math.min(1f, tempoFim / 0.6f);
        Desenho.colocar(fundoFim, 0f, 0f, largura, altura, 10f);
        Desenho.mudarCor(fundoFim, Desenho.cor(0x000000, 0.8f * alfa));
        for (TextoHud t : new TextoHud[]{tituloFim, resumoFim, lugarFim, cabecalhoTop, rodapeFim}) {
            t.setAlfa(alfa);
        }
        for (TextoHud t : linhasTop) {
            t.setAlfa(alfa);
        }
        // o rodapé pisca devagar, para se ver que se pode recomeçar
        rodapeFim.setAlfa(alfa * (0.65f + 0.35f * FastMath.sin(tempo * 3f)));

        // de cima para baixo, centrado no painel
        float w = LARGURA_FIM;
        float y = 0f;
        float[] posicoes = new float[5 + linhasTop.length];
        TextoHud[] ordem = new TextoHud[]{tituloFim, resumoFim, lugarFim, cabecalhoTop};
        float[] espacoDepois = {6f, 2f, 18f, 4f};
        int k = 0;
        for (int i = 0; i < ordem.length; i++) {
            posicoes[k++] = y;
            y += ordem[i].getAltura() + espacoDepois[i];
        }
        for (TextoHud linha : linhasTop) {
            posicoes[k++] = y;
            y += linha.getAltura() + 1f;
        }
        y += 16f;
        posicoes[k] = y;
        y += rodapeFim.getAltura();
        float h = y + 44f;

        painelFim.setTamanho(w, h);
        painelFim.setLocalTranslation((largura - w) / 2f, (altura - h) / 2f, 11f);
        float topo = h - 22f;
        k = 0;
        for (TextoHud t : ordem) {
            t.colocarCentrado(w / 2f, topo - posicoes[k++], 1f);
        }
        for (TextoHud linha : linhasTop) {
            linha.colocarCentrado(w / 2f, topo - posicoes[k++], 1f);
        }
        rodapeFim.colocarCentrado(w / 2f, topo - posicoes[k], 1f);
    }

    @Override
    public void aoAcabarJogo(ResultadoJogo resultado) {
        resultadoFim = resultado;
        tempoFim = 0f;
        avisosEmFila.clear();
        tempoAviso = 0f;

        EntradaHighscore e = resultado.entrada();
        boolean venceu = resultado.venceu();
        tituloFim.setTexto(venceu ? "VITORIA!" : "MORRESTE");
        tituloFim.setCor(venceu ? DOURADO : VERMELHO);
        painelFim.setCorRisca(venceu ? DOURADO : VERMELHO);
        resumoFim.setTexto((venceu ? "Salvaste a floresta" : "Chegaste a wave " + e.getWave())
                + "  -  " + e.getPontuacao() + " points");
        resumoFim.setCor(BRANCO);
        if (resultado.lugar() == 1) {
            lugarFim.setTexto("NOVO RECORDE! 1.o lugar no top");
            lugarFim.setCor(DOURADO);
        } else if (resultado.entrouNoTop()) {
            lugarFim.setTexto(resultado.lugar() + ".o lugar no top");
            lugarFim.setCor(VERDE);
        } else {
            lugarFim.setTexto("Nao entrou no top");
            lugarFim.setCor(CINZENTO);
        }
        for (int i = 0; i < linhasTop.length; i++) {
            if (i < resultado.top().size()) {
                linhasTop[i].setTexto((i + 1) + ".  " + resultado.top().get(i));
                linhasTop[i].setCor(i + 1 == resultado.lugar() ? DOURADO : BRANCO);
            } else {
                linhasTop[i].setTexto(i == 0 ? "(sem resultados)" : "");
                linhasTop[i].setCor(CINZENTO);
            }
        }
    }

    @Override
    public void aoRecomecarJogo() {
        resultadoFim = null;
        mostrarAviso("Novo jogo", "Prepara-te: a primeira noite chega daqui a pouco", AMARELO_DIA);
    }

    // ---------------------------------------------------------------- ajudas

    /** Altura de um painel com um título, um subtítulo e espaço para uma barra por baixo. */
    private static float alturaPainel(TextoHud titulo, TextoHud sub) {
        return 8f + titulo.getAltura() + sub.getAltura() + 12f;
    }

    /** Título e subtítulo, um por baixo do outro, a começar no topo do painel. */
    private static void colocarTitulos(TextoHud titulo, TextoHud sub, float x, float alturaPainel) {
        float topo = alturaPainel - 7f;
        titulo.colocar(x, topo, 1f);
        sub.colocar(x, topo - titulo.getAltura() + 1f, 1f);
    }

    /** Segundos para "m:ss", arredondado para cima (só mostra 0:00 quando acaba mesmo). */
    private static String formatarTempo(float segundos) {
        int total = (int) Math.ceil(segundos);
        return String.format("%d:%02d", total / 60, total % 60);
    }

    @Override
    protected void cleanup(Application app) {
        raiz.removeFromParent();
        gestorFases.removerOuvinte(this);
        gestorWaves.removerOuvinte(this);
    }

    @Override
    protected void onEnable() {
        raiz.setCullHint(Node.CullHint.Inherit);
    }

    @Override
    protected void onDisable() {
        raiz.setCullHint(Node.CullHint.Always);
    }
}
