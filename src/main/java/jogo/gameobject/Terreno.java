package jogo.gameobject;

/**
 * O que a camada de jogo precisa de saber do terreno, sem depender do motor:
 * a que altura está o chão e onde acaba o mundo.
 * <p>
 * Usado pelos inimigos para andarem em cima do relevo e não atravessarem paredes
 * (e para sentirem os blocos de defesa: areia que abranda, espinhos que ferem),
 * e pelo sistema de waves para escolher onde os criar.
 * A implementação com o mundo de voxels fica no motor ({@code jogo.engine.TerrenoVoxel}).
 */
public interface Terreno {

    /**
     * @param x coordenada x do mundo
     * @param z coordenada z do mundo
     * @return a altura (y) onde se pisa nessa coluna, ou seja o topo do bloco sólido mais alto
     */
    float getAlturaChao(float x, float z);

    /**
     * @param x coordenada x do mundo
     * @param z coordenada z do mundo
     * @return true se a posição tem terreno onde andar
     */
    boolean dentroDosLimites(float x, float z);

    /**
     * Quanto o chão abranda (ou acelera) quem anda nesta coluna. Por omissão não muda nada.
     *
     * @param x coordenada x do mundo
     * @param z coordenada z do mundo
     * @return fator a multiplicar pela velocidade (1 = normal, 0.5 = metade)
     */
    default float getFatorVelocidade(float x, float z) {
        return 1f;
    }

    /**
     * Dano que os blocos à volta desta posição fazem a quem lá está (ex.: uma barricada
     * de espinhos). Por omissão o terreno não fere ninguém.
     *
     * @param x coordenada x do mundo
     * @param z coordenada z do mundo
     * @return vida perdida por segundo (0 se nada fere)
     */
    default float getDanoPorSegundo(float x, float z) {
        return 0f;
    }
}
