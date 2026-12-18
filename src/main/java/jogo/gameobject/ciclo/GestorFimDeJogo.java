package jogo.gameobject.ciclo;

import jogo.gameobject.Updatable;
import jogo.gameobject.character.Boss;
import jogo.gameobject.character.Player;
import jogo.gameobject.wave.GestorWaves;
import jogo.gameobject.wave.OuvinteWaves;
import jogo.gameobject.wave.Wave;
import jogo.persistence.EntradaHighscore;
import jogo.persistence.GestorHighscores;
import jogo.persistence.SaveException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Decide quando o jogo acaba e o que fica registado.
 * <ul>
 *   <li><b>Derrota:</b> a vida do jogador chega a 0 ({@link #update(float)}).</li>
 *   <li><b>Vitória:</b> o jogador derrota o boss final, na última wave
 *       ({@link #aoDerrotarBoss(Boss)}).</li>
 * </ul>
 * Em qualquer dos casos regista o resultado no highscore (até que wave chegou e a
 * pontuação total) e avisa os {@link OuvinteFimDeJogo}. Depois do fim, {@link #recomecar()}
 * põe o jogador e o ciclo dia/noite como no início de um jogo novo.
 * <p>
 * Ouve as waves ({@link OuvinteWaves}) e é atualizado a cada frame ({@link Updatable}).
 */
public class GestorFimDeJogo implements OuvinteWaves, Updatable {

    /** Nome com que os resultados ficam no highscore. */
    public static final String NOME_JOGADOR = "Jogador";

    private final Player jogador;
    private final GestorFases fases;
    private final GestorHighscores highscores;
    private final List<OuvinteFimDeJogo> ouvintes = new ArrayList<>();

    private int waveMaisAlta = 1;   // a wave mais alta que já começou
    private ResultadoJogo resultado; // null enquanto o jogo decorre

    /**
     * @param jogador    quem pode morrer e cuja pontuação conta
     * @param fases      o ciclo dia/noite (para recomeçar no dia 1)
     * @param highscores onde fica registado o resultado
     * @throws IllegalArgumentException se algum argumento for null
     */
    public GestorFimDeJogo(Player jogador, GestorFases fases, GestorHighscores highscores) {
        if (jogador == null || fases == null || highscores == null) {
            throw new IllegalArgumentException("Nenhum argumento do GestorFimDeJogo pode ser null");
        }
        this.jogador = jogador;
        this.fases = fases;
        this.highscores = highscores;
    }

    /** Com o jogador morto, o jogo acaba em derrota. */
    @Override
    public void update(float tpf) {
        if (resultado == null && !jogador.estaVivo()) {
            acabar(false);
        }
    }

    @Override
    public void aoComecarWave(Wave wave) {
        waveMaisAlta = Math.max(waveMaisAlta, wave.getNumero());
    }

    @Override
    public void aoTerminarWave(Wave wave, boolean limpa, int bonus) {
        // o fim de uma wave não acaba o jogo
    }

    /** O boss da última wave é o boss final: derrotá-lo é ganhar. */
    @Override
    public void aoDerrotarBoss(Boss boss) {
        if (resultado == null && waveMaisAlta >= GestorWaves.TOTAL_WAVES) {
            acabar(true);
        }
    }

    /**
     * Regista o resultado no highscore e avisa os ouvintes. Se não for possível gravar
     * o highscore, o jogo acaba na mesma (só fica sem lugar no top).
     */
    private void acabar(boolean venceu) {
        EntradaHighscore entrada = new EntradaHighscore(NOME_JOGADOR, waveMaisAlta,
                jogador.getTotalScore(), venceu, LocalDate.now().toString());
        int lugar = -1;
        List<EntradaHighscore> top = List.of();
        try {
            lugar = highscores.registar(entrada);
            top = highscores.carregar().getTop();
        } catch (SaveException e) {
            System.err.println("[Highscore] Não foi possível registar o resultado: " + e.getMessage());
        }
        resultado = new ResultadoJogo(venceu, entrada, lugar, top);
        System.out.println("[Fim] " + (venceu ? "Vitória! " : "Morreste. ") + entrada
                + (lugar > 0 ? " - " + lugar + ".º lugar no top" : ""));
        for (OuvinteFimDeJogo o : new ArrayList<>(ouvintes)) {
            o.aoAcabarJogo(resultado);
        }
    }

    /**
     * Começa um jogo novo: vida cheia, sem points nem inventário, de volta ao dia 1
     * (a wave que estivesse a decorrer termina). O mundo fica como estava.
     *
     * @throws IllegalStateException se o jogo ainda não acabou
     */
    public void recomecar() {
        if (resultado == null) {
            throw new IllegalStateException("O jogo ainda não acabou");
        }
        jogador.setHealth(jogador.getMaxHealth());
        jogador.restaurarPontos(0, 0);
        jogador.getInventory().clear();
        fases.restaurarEstado(Fase.DIA, 1, 0f);
        waveMaisAlta = 1;
        resultado = null;
        for (OuvinteFimDeJogo o : new ArrayList<>(ouvintes)) {
            o.aoRecomecarJogo();
        }
    }

    /** @return true depois de o jogo acabar (até {@link #recomecar()}) */
    public boolean isAcabado() {
        return resultado != null;
    }

    /** @return como acabou o jogo, ou null se ainda está a decorrer */
    public ResultadoJogo getResultado() {
        return resultado;
    }

    /** @param ouvinte quem vai ser avisado do fim do jogo e de quando recomeça */
    public void adicionarOuvinte(OuvinteFimDeJogo ouvinte) {
        if (ouvinte != null && !ouvintes.contains(ouvinte)) {
            ouvintes.add(ouvinte);
        }
    }

    /** @param ouvinte quem deixa de ser avisado */
    public void removerOuvinte(OuvinteFimDeJogo ouvinte) {
        ouvintes.remove(ouvinte);
    }
}
