package jogo.gameobject.character;

import jogo.gameobject.Interactable;
import jogo.gameobject.Updatable;

/**
 * Classe abstrata base para todos os NPCs aliados do jogo.
 * <p>
 * Estende {@link Character} e implementa {@link Updatable} e {@link Interactable},
 * centralizando o estado comum a aliados (papel e dialogo de interacao) e definindo
 * o metodo abstrato {@link #updateAI(float)} para que cada aliado defina o seu
 * comportamento proprio de forma polimorfica.
 * </p>
 */
public abstract class AllyNpc extends Character implements Updatable, Interactable {

    /** Papel ou profissao do aliado (ex.: "Vendedor", "Curandeiro"). */
    private final String role;

    /** Mensagem base exibida quando o jogador interage com o aliado. */
    private String dialogue;

    /**
     * Constroi um NPC aliado com nome, papel e dialogo inicial.
     *
     * @param name     nome do aliado
     * @param role     papel do aliado no acampamento
     * @param dialogue fala inicial ao interagir
     */
    protected AllyNpc(String name, String role, String dialogue) {
        super(name);
        this.role = role != null ? role : "Aliado";
        this.dialogue = dialogue != null ? dialogue : "Ola, sobrevivente!";
    }

    /** @return papel do aliado */
    public String getRole() {
        return role;
    }

    /** @return mensagem de dialogo atual */
    public String getDialogue() {
        return dialogue;
    }

    /**
     * Atualiza a mensagem de dialogo do aliado.
     *
     * @param dialogue nova fala do aliado
     */
    protected void setDialogue(String dialogue) {
        if (dialogue != null && !dialogue.isBlank()) {
            this.dialogue = dialogue;
        }
    }

    /**
     * Ciclo de atualizacao chamado pelo motor a cada frame, que delega para
     * {@link #updateAI(float)} nas subclasses.
     *
     * @param tpf segundos desde o ultimo frame
     */
    @Override
    public final void update(float tpf) {
        updateAI(tpf);
    }

    /**
     * Logica especifica de comportamento do aliado a cada frame.
     *
     * @param tpf segundos desde o ultimo frame
     */
    protected abstract void updateAI(float tpf);

    /**
     * Executa a interacao padrao com o aliado (tecla E), apresentando o seu nome,
     * papel e fala atual na consola.
     */
    @Override
    public void onInteract() {
        System.out.println("[" + getName() + " - " + role + "] " + dialogue);
    }
}
