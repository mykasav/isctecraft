package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;
import jogo.gameobject.ciclo.Fase;
import jogo.gameobject.ciclo.GestorFases;
import jogo.gameobject.ciclo.OuvinteFases;

public class HudAppState extends BaseAppState implements OuvinteFases {

    private static final float DURACAO_AVISO = 4f; // segundos que o aviso fica no ecrã
    private static final float MARGEM = 10f;

    private final Node guiNode;
    private final AssetManager assetManager;
    private final GestorFases gestorFases;
    private BitmapText crosshair;
    private BitmapText textoFase;   // canto superior esquerdo: "Dia 3 - Noite em 1:24"
    private BitmapText textoAviso;  // centro: "A noite 3 chegou!"
    // a fonte Default.fnt é só ASCII: os textos no ecrã não podem ter acentos
    private float tempoAviso = 0f;

    public HudAppState(Node guiNode, AssetManager assetManager, GestorFases gestorFases) {
        this.guiNode = guiNode;
        this.assetManager = assetManager;
        this.gestorFases = gestorFases;
    }

    @Override
    protected void initialize(Application app) {
        BitmapFont font = assetManager.loadFont("Interface/Fonts/Default.fnt");
        crosshair = new BitmapText(font);
        crosshair.setText("+");
        crosshair.setSize(font.getCharSet().getRenderedSize() * 2f);
        guiNode.attachChild(crosshair);
        centerCrosshair();

        textoFase = new BitmapText(font);
        textoFase.setSize(font.getCharSet().getRenderedSize() * 1.5f);
        guiNode.attachChild(textoFase);

        textoAviso = new BitmapText(font);
        textoAviso.setSize(font.getCharSet().getRenderedSize() * 2.5f);
        guiNode.attachChild(textoAviso);

        gestorFases.adicionarOuvinte(this);
        System.out.println("HudAppState initialized: crosshair attached");
    }

    private void centerCrosshair() {
        SimpleApplication sapp = (SimpleApplication) getApplication();
        int w = sapp.getCamera().getWidth();
        int h = sapp.getCamera().getHeight();
        float x = (w - crosshair.getLineWidth()) / 2f;
        float y = (h + crosshair.getLineHeight()) / 2f;
        crosshair.setLocalTranslation(x, y, 0);
    }

    @Override
    public void update(float tpf) {
        // keep centered (cheap)
        centerCrosshair();
        atualizarTextoFase();

        if (tempoAviso > 0f) {
            tempoAviso -= tpf;
            if (tempoAviso <= 0f) textoAviso.setText("");
        }
        posicionarAviso();
    }

    private void atualizarTextoFase() {
        int n = gestorFases.getNumero();
        String tempo = formatarTempo(gestorFases.getTempoRestante());
        if (gestorFases.getFase() == Fase.DIA) {
            textoFase.setText("Dia " + n + " - Noite em " + tempo + "  (N: saltar o dia)");
            textoFase.setColor(ColorRGBA.White);
        } else {
            textoFase.setText("Noite " + n + " - Amanhece em " + tempo);
            textoFase.setColor(new ColorRGBA(0.6f, 0.7f, 1f, 1f));
        }
        float h = getApplication().getCamera().getHeight();
        textoFase.setLocalTranslation(MARGEM, h - MARGEM, 0);
    }

    /** Segundos para "m:ss", arredondado para cima (só mostra 0:00 quando acaba mesmo). */
    private static String formatarTempo(float segundos) {
        int total = (int) Math.ceil(segundos);
        return String.format("%d:%02d", total / 60, total % 60);
    }

    private void mostrarAviso(String texto, ColorRGBA cor) {
        textoAviso.setText(texto);
        textoAviso.setColor(cor);
        tempoAviso = DURACAO_AVISO;
    }

    private void posicionarAviso() {
        SimpleApplication sapp = (SimpleApplication) getApplication();
        int w = sapp.getCamera().getWidth();
        int h = sapp.getCamera().getHeight();
        float x = (w - textoAviso.getLineWidth()) / 2f;
        textoAviso.setLocalTranslation(x, h * 0.75f, 0);
    }

    @Override
    public void aoComecarNoite(int noite) {
        mostrarAviso("A noite " + noite + " chegou!", new ColorRGBA(1f, 0.35f, 0.3f, 1f));
    }

    @Override
    public void aoComecarDia(int dia) {
        mostrarAviso("Amanheceu - Dia " + dia, new ColorRGBA(1f, 0.85f, 0.4f, 1f));
    }

    @Override
    protected void cleanup(Application app) {
        if (crosshair != null) crosshair.removeFromParent();
        if (textoFase != null) textoFase.removeFromParent();
        if (textoAviso != null) textoAviso.removeFromParent();
        gestorFases.removerOuvinte(this);
    }

    @Override
    protected void onEnable() { }

    @Override
    protected void onDisable() { }
}

