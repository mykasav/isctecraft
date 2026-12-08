package jogo.gameobject.character;

import jogo.framework.math.Vec3;
import jogo.gameobject.Terreno;
import jogo.gameobject.Updatable;
import jogo.gameobject.combate.Danificavel;

/**
 * Base de todos os inimigos das waves noturnas.
 * <p>
 * Guarda o que todos têm em comum (alvo, dano, velocidade, recompensa em points)
 * e dá às subclasses as ações básicas: {@link #andarAte(Vec3, float)} e
 * {@link #atacarAlvo()}. Cada tipo de inimigo decide <b>quando</b> as usa em
 * {@link #atualizarIA(float)} (polimorfismo); o {@link #update(float)} é igual
 * para todos e não pode ser alterado (template method).
 * <p>
 * A posição de um inimigo é a dos pés: o y é a altura do chão onde está.
 */
public abstract class Inimigo extends Character implements Updatable, Danificavel {

    /** Altura do corpo, em blocos (usada também para o desenhar). */
    public static final float ALTURA = 1.8f;
    /** Raio do corpo, em blocos: o inimigo não deixa que uma parede fique mais perto que isto. */
    public static final float RAIO = 0.4f;
    /** Diferença de altura máxima que consegue subir de uma vez (1 bloco). */
    private static final float ALTURA_DEGRAU = 1f;
    /** Segundos em que o inimigo aparece "atingido" depois de levar um golpe. */
    private static final float DURACAO_ATINGIDO = 0.15f;

    private final Character alvo;
    private final Terreno terreno;
    private final int dano;
    private final float velocidade;
    private final int pontos;

    private float recargaAtaque = 0f;                // segundos até poder atacar outra vez
    private float tempoDesdeDano = DURACAO_ATINGIDO; // começa como "não atingido"

    /**
     * @param nome       nome do inimigo
     * @param vidaMaxima vida inicial (> 0)
     * @param dano       vida que tira ao alvo em cada ataque (> 0)
     * @param velocidade blocos por segundo (> 0)
     * @param pontos     points que o jogador ganha ao matá-lo (> 0)
     * @param alvo       quem persegue e ataca
     * @param terreno    chão onde anda
     * @throws IllegalArgumentException se algum valor não for válido
     */
    protected Inimigo(String nome, int vidaMaxima, int dano, float velocidade, int pontos,
                      Character alvo, Terreno terreno) {
        super(nome, vidaMaxima);
        if (dano <= 0 || velocidade <= 0 || pontos <= 0) {
            throw new IllegalArgumentException("Dano, velocidade e pontos têm de ser positivos");
        }
        if (alvo == null || terreno == null) {
            throw new IllegalArgumentException("O inimigo precisa de um alvo e de um terreno");
        }
        this.dano = dano;
        this.velocidade = velocidade;
        this.pontos = pontos;
        this.alvo = alvo;
        this.terreno = terreno;
    }

    /**
     * Chamado pelo motor a cada frame: atualiza os temporizadores e deixa a
     * subclasse decidir o que fazer. Um inimigo morto não faz nada.
     *
     * @param tpf segundos desde o último frame
     */
    @Override
    public final void update(float tpf) {
        if (!estaVivo()) {
            return;
        }
        recargaAtaque = Math.max(0f, recargaAtaque - tpf);
        tempoDesdeDano += tpf;
        atualizarIA(tpf);
    }

    /**
     * Comportamento próprio de cada tipo de inimigo (perseguir, atacar, fugir...).
     *
     * @param tpf segundos desde o último frame
     */
    protected abstract void atualizarIA(float tpf);

    /** @return distância (em blocos) a que o alvo tem de estar para o conseguir atacar */
    protected abstract float getAlcanceAtaque();

    /** @return segundos entre dois ataques seguidos */
    protected abstract float getIntervaloAtaque();

    @Override
    public void receberDano(int dano) {
        super.receberDano(dano);
        tempoDesdeDano = 0f;
    }

    /** @return true logo a seguir a levar um golpe (para o motor o mostrar) */
    public boolean acabouDeSerAtingido() {
        return tempoDesdeDano < DURACAO_ATINGIDO;
    }

    /** @return true se o alvo está vivo e perto o suficiente para ser atacado */
    protected boolean alvoAoAlcance() {
        return alvo.estaVivo() && distanciaA(alvo.getPosition()) <= getAlcanceAtaque();
    }

    /**
     * Ataca o alvo, se já tiver passado o intervalo desde o último ataque.
     *
     * @return true se atacou
     */
    protected boolean atacarAlvo() {
        if (recargaAtaque > 0f || !alvo.estaVivo()) {
            return false;
        }
        alvo.receberDano(dano);
        recargaAtaque = getIntervaloAtaque();
        return true;
    }

    /**
     * Anda em direção a um ponto, em cima do terreno. Sobe degraus de 1 bloco;
     * se der com uma parede, tenta deslizar ao longo dela (só em x ou só em z).
     *
     * @param destino para onde quer ir
     * @param tpf     segundos desde o último frame
     */
    protected void andarAte(Vec3 destino, float tpf) {
        float dx = destino.x - position.x;
        float dz = destino.z - position.z;
        float distancia = (float) Math.sqrt(dx * dx + dz * dz);
        if (distancia < 0.01f) {
            return;
        }
        float passo = Math.min(velocidade * tpf, distancia);
        float mx = dx / distancia * passo;
        float mz = dz / distancia * passo;

        if (!tentarMover(mx, mz) && !tentarMover(mx, 0f)) {
            tentarMover(0f, mz);
        }
    }

    /** Move-se (mx, mz) se não houver parede nem fim do mundo; o y passa a ser o chão novo. */
    private boolean tentarMover(float mx, float mz) {
        float comprimento = (float) Math.sqrt(mx * mx + mz * mz);
        if (comprimento == 0f) {
            return false;
        }
        float novoX = position.x + mx;
        float novoZ = position.z + mz;
        // a frente do corpo (um raio mais à frente) também não pode entrar numa parede
        float frenteX = novoX + mx / comprimento * RAIO;
        float frenteZ = novoZ + mz / comprimento * RAIO;
        if (!terreno.dentroDosLimites(frenteX, frenteZ) || eParede(frenteX, frenteZ) || eParede(novoX, novoZ)) {
            return false;
        }
        position.x = novoX;
        position.z = novoZ;
        position.y = terreno.getAlturaChao(novoX, novoZ);
        return true;
    }

    private boolean eParede(float x, float z) {
        return terreno.getAlturaChao(x, z) - position.y > ALTURA_DEGRAU;
    }

    private float distanciaA(Vec3 p) {
        float dx = p.x - position.x;
        float dy = p.y - position.y;
        float dz = p.z - position.z;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** @return quem este inimigo persegue */
    protected Character getAlvo() {
        return alvo;
    }

    /** @return vida que tira em cada ataque */
    public int getDano() {
        return dano;
    }

    /** @return velocidade em blocos por segundo */
    public float getVelocidade() {
        return velocidade;
    }

    /** @return points que o jogador ganha ao matar este inimigo */
    public int getPontos() {
        return pontos;
    }
}
