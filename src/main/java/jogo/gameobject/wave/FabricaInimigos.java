package jogo.gameobject.wave;

import jogo.gameobject.Terreno;
import jogo.gameobject.character.Character;
import jogo.gameobject.character.Inimigo;

/**
 * Sabe criar um tipo de inimigo. Exemplo: {@code Zombie::new} ou {@code Aranha::new}.
 * <p>
 * Usada pelo {@link PlanoWaves} para escolher entre os tipos de inimigos normais
 * e pelos bosses para dizer que lacaios invocam, sem terem de saber como se
 * constrói cada tipo.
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
