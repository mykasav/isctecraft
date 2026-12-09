package jogo.gameobject.ciclo;

/**
 * Contrato para quem quer ser avisado das mudanças de fase
 * (ex.: o sistema de waves começa uma wave quando a noite começa,
 * o HUD mostra um aviso).
 * <p>
 * Regista-se com {@link GestorFases#adicionarOuvinte(OuvinteFases)}.
 */
public interface OuvinteFases {

    /**
     * Chamado quando a noite começa (por fim do tempo ou porque o jogador saltou o dia).
     *
     * @param noite número da noite que começou (a primeira é a 1)
     */
    void aoComecarNoite(int noite);

    /**
     * Chamado quando amanhece, no fim de uma noite.
     *
     * @param dia número do dia que começou (o primeiro aviso é para o dia 2)
     */
    void aoComecarDia(int dia);
}
