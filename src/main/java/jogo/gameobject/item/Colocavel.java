package jogo.gameobject.item;

/**
 * Item que pode ser colocado no mundo como um bloco (tecla E apontada a um bloco).
 * <p>
 * Os itens colocáveis são sempre {@link Stackable}: cada bloco colocado gasta uma unidade.
 */
public interface Colocavel extends Stackable {

    /** @return o bloco em que este item se transforma quando é colocado */
    TipoBloco getTipoBloco();
}
