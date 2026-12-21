package jogo.gameobject.character;

import jogo.framework.math.Vec3;
import jogo.gameobject.Terreno;

/**
 * Segundo NPC aliado: um curandeiro de acampamento que acompanha o jogador
 * a curta distancia e restaura pontos de vida periodicamente ou ao interagir (tecla E).
 * <p>
 * Demonstra polimorfismo sobre {@link AllyNpc} com uma maquina de estados simples
 * ({@link State#IDLE}, {@link State#FOLLOWING}, {@link State#HEALING}) distinta
 * do comportamento comercial do {@link VendorNpc}.
 * </p>
 */
public class HealerNpc extends AllyNpc {

    /**
     * Estados comportamentais possiveis do curandeiro.
     */
    public enum State {
        /** Aguardar junto ao acampamento sem necessidade de mover ou curar. */
        IDLE,
        /** A aproximar-se do jogador para se manter a curta distancia. */
        FOLLOWING,
        /** A aplicar uma cura ao jogador ferido. */
        HEALING
    }

    /** Cura aplicada por omissao em cada ativacao. */
    public static final int DEFAULT_HEAL_AMOUNT = 25;

    /** Tempo de recarga por omissao entre curas (segundos). */
    public static final float DEFAULT_COOLDOWN = 10f;

    private static final float FOLLOW_SPEED = 2.2f;
    private static final float STOP_DISTANCE = 3.0f;
    private static final float MAX_FOLLOW_RANGE = 16.0f;
    private static final float HEAL_RANGE = 4.5f;
    private static final float BODY_HALF_HEIGHT = 0.7f;

    private final Player target;
    private final Terreno terreno;
    private final int healAmount;
    private final float healCooldownSeconds;

    private float cooldownRemaining = 0f;
    private State state = State.IDLE;

    /**
     * Constroi um curandeiro aliado com valores padrao de cura e recarga.
     *
     * @param target jogador acompanhado e curado pelo aliado
     */
    public HealerNpc(Player target) {
        this("Curandeiro", target, null, DEFAULT_HEAL_AMOUNT, DEFAULT_COOLDOWN);
    }

    /**
     * Constroi um curandeiro aliado ligado ao terreno do mundo.
     *
     * @param target  jogador acompanhado e curado pelo aliado
     * @param terreno terreno opcional para ajustar a altura ao caminhar (pode ser null)
     */
    public HealerNpc(Player target, Terreno terreno) {
        this("Curandeiro", target, terreno, DEFAULT_HEAL_AMOUNT, DEFAULT_COOLDOWN);
    }

    /**
     * Constroi um curandeiro aliado configuravel.
     *
     * @param name                nome do curandeiro
     * @param target              jogador acompanhado (nao pode ser nulo)
     * @param terreno             terreno opcional para seguir sobre o relevo (pode ser null)
     * @param healAmount          pontos de vida restaurados por cura (> 0)
     * @param healCooldownSeconds intervalo minimo em segundos entre curas (> 0)
     * @throws IllegalArgumentException se algum parametro obrigatorio for invalido
     */
    public HealerNpc(String name, Player target, Terreno terreno,
                     int healAmount, float healCooldownSeconds) {
        super(name, "Curandeiro", "Fica perto de mim! Posso tratar das tuas feridas entre as waves.");
        if (target == null) {
            throw new IllegalArgumentException("O curandeiro precisa de um jogador alvo.");
        }
        if (healAmount <= 0 || healCooldownSeconds <= 0f) {
            throw new IllegalArgumentException("A cura e a recarga devem ser positivas.");
        }
        this.target = target;
        this.terreno = terreno;
        this.healAmount = healAmount;
        this.healCooldownSeconds = healCooldownSeconds;
    }

    /**
     * Atualiza a recarga, acompanha o jogador se estiver ao alcance e cura-o
     * quando estiver ferido e proximo.
     *
     * @param tpf segundos desde o ultimo frame
     */
    @Override
    protected void updateAI(float tpf) {
        if (tpf <= 0f) {
            return;
        }
        cooldownRemaining = Math.max(0f, cooldownRemaining - tpf);

        if (!target.estaVivo()) {
            state = State.IDLE;
            return;
        }

        float distXZ = distanceXZ(target.getPosition());
        if (distXZ > STOP_DISTANCE && distXZ <= MAX_FOLLOW_RANGE) {
            moveTowards(target.getPosition(), distXZ, tpf);
            state = State.FOLLOWING;
            return;
        }

        if (distXZ <= HEAL_RANGE && target.getHealth() < target.getMaxHealth() && cooldownRemaining <= 0f) {
            healTarget();
            state = State.HEALING;
            return;
        }

        state = State.IDLE;
    }

    private void moveTowards(Vec3 dest, float distXZ, float tpf) {
        float step = Math.min(FOLLOW_SPEED * tpf, distXZ - STOP_DISTANCE);
        if (step <= 0f) {
            return;
        }
        float dx = dest.x - position.x;
        float dz = dest.z - position.z;
        float nextX = position.x + (dx / distXZ) * step;
        float nextZ = position.z + (dz / distXZ) * step;

        if (terreno != null && !terreno.dentroDosLimites(nextX, nextZ)) {
            return;
        }
        position.x = nextX;
        position.z = nextZ;
        if (terreno != null) {
            position.y = terreno.getAlturaChao(nextX, nextZ) + BODY_HALF_HEIGHT;
        }
    }

    private float distanceXZ(Vec3 p) {
        float dx = p.x - position.x;
        float dz = p.z - position.z;
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    /**
     * Tenta curar o jogador se estiver vivo, ferido e fora de recarga.
     *
     * @return quantidade de vida efetivamente restaurada (0 se nao foi possivel curar)
     */
    public int healTarget() {
        if (!target.estaVivo() || cooldownRemaining > 0f) {
            return 0;
        }
        int before = target.getHealth();
        if (before >= target.getMaxHealth()) {
            return 0;
        }
        target.setHealth(before + healAmount);
        int restored = target.getHealth() - before;
        if (restored > 0) {
            cooldownRemaining = healCooldownSeconds;
            state = State.HEALING;
            System.out.println("[" + getName() + "] Curou " + target.getName()
                    + " em +" + restored + " HP (" + target.getHealth() + "/" + target.getMaxHealth() + ").");
        }
        return restored;
    }

    /**
     * Interacao direta com o curandeiro (tecla E): apresenta a fala e aplica cura se disponivel.
     */
    @Override
    public void onInteract() {
        super.onInteract();
        int healed = healTarget();
        if (healed > 0) {
            return;
        }
        if (target.getHealth() >= target.getMaxHealth()) {
            System.out.println("[" + getName() + "] Ja estas com a vida maxima ("
                    + target.getHealth() + "/" + target.getMaxHealth() + ").");
        } else if (cooldownRemaining > 0f) {
            System.out.printf("[%s] Ainda a recuperar energia... volta dentro de %.1fs.%n",
                    getName(), cooldownRemaining);
        }
    }

    /** @return estado comportamental atual do curandeiro */
    public State getState() {
        return state;
    }

    /** @return pontos de vida restaurados por cada cura */
    public int getHealAmount() {
        return healAmount;
    }

    /** @return segundos restantes ate poder voltar a curar */
    public float getCooldownRemaining() {
        return cooldownRemaining;
    }
}
