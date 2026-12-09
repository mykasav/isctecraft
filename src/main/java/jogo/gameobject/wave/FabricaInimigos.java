package jogo.gameobject.wave;

import jogo.gameobject.Terreno;
import jogo.gameobject.character.Character;
import jogo.gameobject.character.Inimigo;

/**
 * Decide que inimigo o {@link GestorWaves} cria.
 * <p>
 * O gestor só conhece esta interface, por isso um tipo de inimigo novo (ou uma
 * mistura de tipos por wave) entra sem mexer no gestor. Exemplo: {@code Zombie::new}.
 */
@FunctionalInterface
public interface FabricaInimigos {

    /**
     * @param dificuldade dificuldade da wave atual
     * @param alvo        quem o inimigo vai perseguir
     * @param terreno     chão onde o inimigo anda
     * @return um inimigo novo (sem posição definida)
     */
    Inimigo criar(Dificuldade dificuldade, Character alvo, Terreno terreno);
}
