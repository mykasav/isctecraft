package jogo.acoes;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe base dos sistemas que enviam mensagens ao jogador: guarda os ouvintes
 * e avisa-os a todos (padrão Observer). Também escreve a mensagem na consola.
 */
public abstract class Mensageiro {

    private final List<OuvinteMensagens> ouvintes = new ArrayList<>();

    /**
     * Regista um ouvinte que passa a receber as mensagens deste sistema.
     *
     * @param ouvinte quem quer ser avisado (ignorado se for null ou se já estiver registado)
     */
    public void adicionarOuvinte(OuvinteMensagens ouvinte) {
        if (ouvinte != null && !ouvintes.contains(ouvinte)) {
            ouvintes.add(ouvinte);
        }
    }

    /**
     * Envia uma mensagem a todos os ouvintes e à consola.
     *
     * @param titulo  frase principal
     * @param detalhe linha secundária (pode ser vazia)
     * @param sucesso true se a ação correu bem
     */
    protected void avisar(String titulo, String detalhe, boolean sucesso) {
        System.out.println("[" + (sucesso ? "OK" : "Falhou") + "] " + titulo
                + (detalhe == null || detalhe.isEmpty() ? "" : " - " + detalhe));
        for (OuvinteMensagens o : new ArrayList<>(ouvintes)) {
            o.aoMostrarMensagem(titulo, detalhe == null ? "" : detalhe, sucesso);
        }
    }
}
