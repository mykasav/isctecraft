package jogo.gameobject.item;

/**
 * Contrato para itens que podem ser empilhados com uma quantidade associada
 * (por exemplo, madeira, pedra ou barricadas defensivas).
 * <p>
 * Permite ao inventario e ao sistema de crafting consultar e consumir unidades
 * de forma uniforme sem depender de classes concretas.
 * </p>
 */
public interface Stackable {

    /**
     * Devolve a quantidade atual de unidades nesta pilha.
     *
     * @return numero de unidades (>= 0)
     */
    int getQuantity();

    /**
     * Define a quantidade de unidades desta pilha.
     *
     * @param quantity nova quantidade (valores negativos sao ajustados para 0)
     */
    void setQuantity(int quantity);

    /**
     * Soma unidades a esta pilha.
     *
     * @param amount quantidade positiva a adicionar
     */
    void add(int amount);
}
