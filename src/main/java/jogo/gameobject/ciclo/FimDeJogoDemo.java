package jogo.gameobject.ciclo;

import jogo.gameobject.Terreno;
import jogo.gameobject.character.Brutamontes;
import jogo.gameobject.character.Player;
import jogo.gameobject.character.SenhorDaFloresta;
import jogo.gameobject.item.WoodItem;
import jogo.gameobject.wave.Dificuldade;
import jogo.gameobject.wave.Wave;
import jogo.inventory.InventoryFullException;
import jogo.persistence.GestorHighscores;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Testes (sem o motor) do fim de jogo: derrota quando a vida chega a 0, vitória
 * só com o boss final, registo no highscore e recomeçar.
 * <p>
 * Correr com o método {@code main}: escreve OK/FALHOU em cada verificação e
 * termina com código 1 se alguma falhar. Usa o ficheiro {@code saves/teste/fim_highscores.txt}.
 */
public class FimDeJogoDemo {

    private static int falhas = 0;

    private static final Terreno PLANO = new Terreno() {
        @Override
        public float getAlturaChao(float x, float z) {
            return 0f;
        }

        @Override
        public boolean dentroDosLimites(float x, float z) {
            return true;
        }
    };

    public static void main(String[] args) throws InventoryFullException {
        File ficheiro = new File("saves/teste/fim_highscores.txt");
        ficheiro.delete();
        GestorHighscores highscores = new GestorHighscores(ficheiro.getPath());

        testarDerrota(highscores);
        testarVitoria(highscores);

        System.out.println();
        System.out.println(falhas == 0 ? "Todos os testes passaram." : falhas + " verificação(ões) falharam.");
        if (falhas > 0) {
            System.exit(1);
        }
    }

    private static void testarDerrota(GestorHighscores highscores) throws InventoryFullException {
        System.out.println("== Derrota: a vida chega a 0 ==");
        Player jogador = new Player();
        GestorFases fases = new GestorFases();
        GestorFimDeJogo fim = new GestorFimDeJogo(jogador, fases, highscores);
        List<ResultadoJogo> avisos = new ArrayList<>();
        fim.adicionarOuvinte(avisos::add);

        fim.aoComecarWave(new Wave(7));
        jogador.addPoints(640);
        jogador.getInventory().addItem(new WoodItem(3));
        fim.update(0.1f);
        verificar(!fim.isAcabado(), "com vida, o jogo continua");

        jogador.receberDano(jogador.getMaxHealth());
        fim.update(0.1f);
        fim.update(0.1f);
        ResultadoJogo r = fim.getResultado();
        verificar(fim.isAcabado() && avisos.size() == 1, "morrer acaba o jogo (e avisa uma única vez)");
        verificar(r != null && !r.venceu() && r.entrada().getWave() == 7 && r.entrada().getPontuacao() == 640,
                "fica registado: wave 7, 640 points, derrota");
        verificar(r != null && r.lugar() == 1 && r.top().size() == 1, "primeiro jogo: 1.º lugar no highscore");

        fim.recomecar();
        verificar(!fim.isAcabado() && jogador.estaVivo() && jogador.getHealth() == jogador.getMaxHealth(),
                "recomeçar: vida cheia");
        verificar(jogador.getTotalScore() == 0 && jogador.getInventory().isEmpty(), "recomeçar: sem points nem inventário");
        verificar(fases.getFase() == Fase.DIA && fases.getNumero() == 1, "recomeçar: de volta ao dia 1");
    }

    private static void testarVitoria(GestorHighscores highscores) {
        System.out.println("== Vitória: só o boss final acaba o jogo ==");
        Player jogador = new Player();
        GestorFimDeJogo fim = new GestorFimDeJogo(jogador, new GestorFases(), highscores);

        fim.aoComecarWave(new Wave(5));
        fim.aoDerrotarBoss(new Brutamontes(Dificuldade.daWave(5), jogador, PLANO));
        verificar(!fim.isAcabado(), "derrotar o boss da wave 5 não acaba o jogo");

        fim.aoComecarWave(new Wave(25));
        jogador.addPoints(9000);
        fim.aoDerrotarBoss(new SenhorDaFloresta(Dificuldade.daWave(25), jogador, PLANO));
        ResultadoJogo r = fim.getResultado();
        verificar(fim.isAcabado() && r.venceu(), "derrotar o Senhor da Floresta é vencer");
        verificar(r.lugar() == 1 && r.top().size() == 2 && r.top().get(1).getWave() == 7,
                "a vitória fica à frente da derrota anterior no top");
    }

    private static void verificar(boolean condicao, String descricao) {
        System.out.println((condicao ? "  OK      " : "  FALHOU  ") + descricao);
        if (!condicao) {
            falhas++;
        }
    }
}
