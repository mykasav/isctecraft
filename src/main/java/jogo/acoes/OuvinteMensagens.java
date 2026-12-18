package jogo.acoes;

/**
 * Quem quer ser avisado das mensagens das ações do jogador (apanhar itens,
 * fabricar, comprar). O HUD implementa esta interface para as mostrar no ecrã.
 */
public interface OuvinteMensagens {

    /**
     * Chamado quando há uma mensagem para mostrar ao jogador.
     *
     * @param titulo  frase principal (ex.: "Apanhaste Madeira x5")
     * @param detalhe linha secundária com mais informação (pode ser vazia)
     * @param sucesso true se a ação correu bem, false se falhou
     */
    void aoMostrarMensagem(String titulo, String detalhe, boolean sucesso);
}
