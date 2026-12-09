package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.ViewPort;
import jogo.gameobject.ciclo.Fase;
import jogo.gameobject.ciclo.GestorFases;

/**
 * Liga o {@link GestorFases} (camada de jogo) ao motor: a cada frame avança
 * o tempo, trata da tecla de saltar o dia e ajusta o sol, a luz ambiente e a cor do céu.
 * <p>
 * De dia o sol faz um arco de nascente a poente; ao nascer e ao pôr do sol a luz
 * fica laranja e fraca. À noite a mesma luz passa a ser o luar (azul e fraco) e faz
 * o arco de volta, para amanhecer exatamente onde o dia começa, sem saltos de luz.
 */
public class CicloDiaNoiteAppState extends BaseAppState {

    // Céu
    private static final ColorRGBA CEU_DIA = new ColorRGBA(0.6f, 0.75f, 1f, 1f);
    private static final ColorRGBA CEU_HORIZONTE = new ColorRGBA(0.95f, 0.55f, 0.35f, 1f);
    private static final ColorRGBA CEU_NOITE = new ColorRGBA(0.02f, 0.03f, 0.08f, 1f);

    // Sol / luar
    private static final ColorRGBA SOL_DIA = ColorRGBA.White.mult(0.85f);
    private static final ColorRGBA SOL_HORIZONTE = new ColorRGBA(0.35f, 0.19f, 0.10f, 1f);
    private static final ColorRGBA LUAR = new ColorRGBA(0.10f, 0.12f, 0.22f, 1f);

    // Luz ambiente
    private static final ColorRGBA AMBIENTE_DIA = ColorRGBA.White.mult(0.20f);
    private static final ColorRGBA AMBIENTE_HORIZONTE = new ColorRGBA(0.14f, 0.11f, 0.10f, 1f);
    private static final ColorRGBA AMBIENTE_NOITE = new ColorRGBA(0.05f, 0.06f, 0.10f, 1f);

    /** Altura do sol (0..1) a partir da qual a luz já é a de dia pleno. */
    private static final float ALTURA_DIA_PLENO = 0.35f;
    /** Parte da noite (no início e no fim) usada para passar do crepúsculo ao luar. */
    private static final float CREPUSCULO = 0.15f;

    private final GestorFases gestor;
    private final WorldAppState world;
    private final InputAppState input;
    private ViewPort viewPort;

    // reutilizados a cada frame para não criar objetos novos
    private final ColorRGBA corCeu = new ColorRGBA();
    private final ColorRGBA corSol = new ColorRGBA();
    private final ColorRGBA corAmbiente = new ColorRGBA();
    private final Vector3f direcaoSol = new Vector3f();

    /**
     * @param gestor estado do ciclo dia/noite
     * @param world  dono das luzes do mundo (sol e ambiente)
     * @param input  para ler a tecla de saltar o dia
     */
    public CicloDiaNoiteAppState(GestorFases gestor, WorldAppState world, InputAppState input) {
        this.gestor = gestor;
        this.world = world;
        this.input = input;
    }

    @Override
    protected void initialize(Application app) {
        viewPort = app.getViewPort();
    }

    @Override
    public void update(float tpf) {
        if (input.consumeSkipDayRequested()) {
            gestor.saltarDia();
        }
        gestor.update(tpf);
        aplicarVisuais();
    }

    private void aplicarVisuais() {
        DirectionalLight sol = world.getSun();
        AmbientLight ambiente = world.getAmbientLight();
        if (sol == null || ambiente == null) return; // mundo ainda não inicializado

        float progresso = gestor.getProgresso();
        float angulo; // posição no arco: 0 = nascente, PI = poente

        if (gestor.getFase() == Fase.DIA) {
            angulo = progresso * FastMath.PI;
            // 0 ao nascer/pôr do sol, 1 quando o sol já vai alto
            float dia = suavizar(FastMath.sin(angulo) / ALTURA_DIA_PLENO);
            corCeu.interpolateLocal(CEU_HORIZONTE, CEU_DIA, dia);
            corSol.interpolateLocal(SOL_HORIZONTE, SOL_DIA, dia);
            corAmbiente.interpolateLocal(AMBIENTE_HORIZONTE, AMBIENTE_DIA, dia);
        } else {
            // o luar volta de poente para nascente
            angulo = (1f - progresso) * FastMath.PI;
            // 0 no crepúsculo (início e fim da noite), 1 em plena noite
            float noite = suavizar(Math.min(progresso, 1f - progresso) / CREPUSCULO);
            corCeu.interpolateLocal(CEU_HORIZONTE, CEU_NOITE, noite);
            corSol.interpolateLocal(SOL_HORIZONTE, LUAR, noite);
            corAmbiente.interpolateLocal(AMBIENTE_HORIZONTE, AMBIENTE_NOITE, noite);
        }

        // Posição da luz no céu; um mínimo de altura evita luz rasante sem sombra nenhuma.
        // A direção da luz aponta do céu para o chão, por isso é o simétrico da posição.
        direcaoSol.set(FastMath.cos(angulo), 0.2f + FastMath.sin(angulo), 0.3f)
                .normalizeLocal().negateLocal();

        sol.setDirection(direcaoSol);
        sol.setColor(corSol);
        ambiente.setColor(corAmbiente);
        viewPort.setBackgroundColor(corCeu);
    }

    /** Limita a 0..1 e suaviza as pontas (smoothstep), para as transições não se notarem. */
    private static float suavizar(float x) {
        float t = FastMath.clamp(x, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    @Override protected void cleanup(Application app) { }
    @Override protected void onEnable() { }
    @Override protected void onDisable() { }
}
