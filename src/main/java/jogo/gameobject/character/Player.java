package jogo.gameobject.character;

import jogo.inventory.Inventory;
import jogo.shop.InsufficientPointsException;

/**
 * Representa o jogador controlado pelo utilizador no jogo.
 * <p>
 * O jogador possui um {@link Inventory} para armazenar os recursos recolhidos
 * (madeira, pedra), consumiveis (pocoes) e itens de combate, bem como o registo
 * separado de pontuacao total (highscore) e saldo de points gastavel na shop.
 * </p>
 */
public class Player extends Character {

    /**
     * Inventario de itens do jogador.
     */
    private final Inventory inventory;

    /**
     * Pontuacao total acumulada ao longo da partida (so aumenta, usada para highscore).
     */
    private int totalScore;

    /**
     * Saldo atual de points disponiveis para gastar na loja do vendedor aliado.
     */
    private int pointsBalance;

    /**
     * Constroi um novo jogador com um inventario inicial padrao e 0 points.
     */
    public Player() {
        super("Player");
        this.inventory = new Inventory();
        this.totalScore = 0;
        this.pointsBalance = 0;
    }

    /**
     * Devolve o inventario de itens deste jogador.
     *
     * @return o inventario do jogador
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Devolve a pontuacao total acumulada pelo jogador (nunca diminui ao comprar na loja).
     *
     * @return pontuacao total
     */
    public int getTotalScore() {
        return totalScore;
    }

    /**
     * Devolve o saldo atual de points disponivel para compras na loja.
     *
     * @return saldo de points
     */
    public int getPointsBalance() {
        return pointsBalance;
    }

    /**
     * Adiciona points ganhos (por exemplo, ao derrotar inimigos ou sobreviver a waves).
     * Incrementa tanto a pontuacao total como o saldo gastavel.
     *
     * @param amount quantidade de points a adicionar (> 0)
     * @throws IllegalArgumentException se o valor nao for positivo
     */
    public void addPoints(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Os points a adicionar devem ser positivos: " + amount);
        }
        this.totalScore += amount;
        this.pointsBalance += amount;
    }

    /**
     * Repõe a pontuação total e o saldo de points, por exemplo ao carregar um save.
     *
     * @param totalScore    pontuação total acumulada (>= 0)
     * @param pointsBalance saldo gastável (entre 0 e {@code totalScore})
     * @throws IllegalArgumentException se os valores forem negativos ou o saldo exceder o total
     */
    public void restaurarPontos(int totalScore, int pointsBalance) {
        if (totalScore < 0 || pointsBalance < 0) {
            throw new IllegalArgumentException("Os points nao podem ser negativos.");
        }
        if (pointsBalance > totalScore) {
            throw new IllegalArgumentException("O saldo (" + pointsBalance
                    + ") nao pode ser maior do que a pontuacao total (" + totalScore + ").");
        }
        this.totalScore = totalScore;
        this.pointsBalance = pointsBalance;
    }

    /**
     * Gasta points do saldo atual do jogador para efetuar uma compra na loja.
     * A pontuacao total ({@link #getTotalScore()}) mantem-se inalterada.
     *
     * @param amount quantidade de points a gastar (> 0)
     * @throws InsufficientPointsException se o saldo atual for inferior ao valor pedido
     * @throws IllegalArgumentException se o valor nao for positivo
     */
    public void spendPoints(int amount) throws InsufficientPointsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Os points a gastar devem ser positivos: " + amount);
        }
        if (pointsBalance < amount) {
            throw new InsufficientPointsException("Points insuficientes! Saldo atual: "
                    + pointsBalance + ", necessario: " + amount + ".");
        }
        this.pointsBalance -= amount;
    }
}
