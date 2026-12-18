package jogo.gameobject.character;

/**
 * Como um inimigo é desenhado, descrito sem nada do motor: um corpo em forma de
 * caixa e dois olhos na frente. O {@code RenderAppState} é que o transforma em
 * geometria.
 *
 * @param corCorpo    cor do corpo, em 0xRRGGBB
 * @param corOlhos    cor dos olhos, em 0xRRGGBB (os olhos brilham, não levam sombra)
 * @param largura     largura do corpo, em blocos
 * @param altura      altura do corpo, em blocos
 * @param comprimento comprimento do corpo (da frente para trás), em blocos
 */
public record Aparencia(int corCorpo, int corOlhos, float largura, float altura, float comprimento) {

    /**
     * @throws IllegalArgumentException se alguma medida não for positiva
     */
    public Aparencia {
        if (largura <= 0 || altura <= 0 || comprimento <= 0) {
            throw new IllegalArgumentException("As medidas do corpo têm de ser positivas");
        }
    }
}
