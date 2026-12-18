package jogo.gameobject.character;

import jogo.framework.math.Vec3;
import jogo.gameobject.Terreno;
import jogo.gameobject.Updatable;
import jogo.gameobject.combate.Danificavel;

import java.util.List;

/**
 * Base de todos os inimigos das waves noturnas.
 * <p>
 * Guarda o que todos têm em comum (alvo, dano, velocidade, recompensa em points)
 * e dá às subclasses as ações básicas: andar ({@link #andarAte(Vec3, float)}),
 * afastar-se ({@link #afastarDe(Vec3, float, float)}) e atacar ({@link #atacarAlvo()}).
 * <p>
 * Cada inimigo é uma <b>máquina de estados</b>: está sempre num {@link EstadoInimigo}
 * e muda com {@link #mudarEstado(EstadoInimigo)}. O que faz em cada estado, e quando
 * muda, é decidido por cada tipo de inimigo em {@link #atualizarIA(float)}
 * (polimorfismo). O {@link #update(float)} é igual para todos e não pode ser
 * alterado (template method): conta os tempos e trata das regras comuns
 * (com o alvo morto fica {@link EstadoInimigo#PARADO PARADO}; um golpe acorda-o;
 * os blocos de defesa do {@link Terreno} ferem-no e abrandam-no).
 * <p>
 * A posição de um inimigo é a dos pés: o y é a altura do chão onde está.
 */
public abstract class Inimigo extends Character implements Updatable, Danificavel {

    /** Raio do corpo, em blocos: o inimigo não deixa que uma parede fique mais perto que isto. */
    public static final float RAIO = 0.4f;
    /** Diferença de altura máxima que consegue subir de uma vez (1 bloco). */
    private static final float ALTURA_DEGRAU = 1f;
    /** Segundos em que o inimigo aparece "atingido" depois de levar um golpe. */
    private static final float DURACAO_ATINGIDO = 0.15f;
    /** Até onde olha para trás quando se afasta de um ponto, em blocos. */
    private static final float DISTANCIA_AFASTAR = 3f;

    private final Character alvo;
    private final Terreno terreno;
    private final int dano;
    private final float velocidade;
    private final int pontos;

    private EstadoInimigo estado = EstadoInimigo.PARADO;
    private float tempoNoEstado = 0f;
    private float direcao = 0f;                      // para onde está virado (ângulo em radianos)
    private float recargaAtaque = 0f;                // segundos até poder atacar outra vez
    private float tempoDesdeDano = DURACAO_ATINGIDO; // começa como "não atingido"
    private float danoDoChao = 0f;                   // dano das barricadas ainda por aplicar (fração)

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
     * subclasse decidir o que fazer. Um inimigo morto não faz nada; com o alvo
     * morto fica parado.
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
        tempoNoEstado += tpf;
        sofrerDanoDoChao(tpf);
        if (!estaVivo()) {
            return;
        }
        if (!alvo.estaVivo()) {
            mudarEstado(EstadoInimigo.PARADO);
            return;
        }
        atualizarIA(tpf);
    }

    /**
     * Comportamento próprio de cada tipo de inimigo: o que faz no estado atual e
     * quando passa para outro. Só é chamado com o inimigo e o alvo vivos.
     *
     * @param tpf segundos desde o último frame
     */
    protected abstract void atualizarIA(float tpf);

    /** @return distância (em blocos) a que o alvo tem de estar para o conseguir atacar */
    protected abstract float getAlcanceAtaque();

    /** @return segundos entre dois ataques seguidos */
    protected abstract float getIntervaloAtaque();

    /** @return como este inimigo é desenhado */
    public abstract Aparencia getAparencia();

    // ---------------------------------------------------------------- estados

    /** @return o estado em que o inimigo está agora */
    public EstadoInimigo getEstado() {
        return estado;
    }

    /** @return segundos desde a última mudança de estado */
    protected float getTempoNoEstado() {
        return tempoNoEstado;
    }

    /**
     * Passa para outro estado e volta a contar o tempo nesse estado.
     * Mudar para o estado em que já está não faz nada.
     *
     * @param novo o estado seguinte
     */
    protected void mudarEstado(EstadoInimigo novo) {
        if (novo == null) {
            throw new IllegalArgumentException("O estado não pode ser null");
        }
        if (novo != estado) {
            estado = novo;
            tempoNoEstado = 0f;
        }
    }

    // ---------------------------------------------------------------- vida

    /** Leva o golpe e, se estava parado, acorda e vai atrás do alvo. */
    @Override
    public void receberDano(int dano) {
        super.receberDano(dano);
        tempoDesdeDano = 0f;
        if (estaVivo() && estado == EstadoInimigo.PARADO && alvo.estaVivo()) {
            mudarEstado(EstadoInimigo.PERSEGUIR);
        }
    }

    /**
     * Os blocos de defesa (ex.: barricada de espinhos) ferem um pouco a cada segundo.
     * O dano vem em frações por frame e só se aplica quando junta pelo menos 1 de vida.
     */
    private void sofrerDanoDoChao(float tpf) {
        danoDoChao += terreno.getDanoPorSegundo(position.x, position.z) * tpf;
        if (danoDoChao >= 1f) {
            int dano = (int) danoDoChao;
            danoDoChao -= dano;
            receberDano(dano);
        }
    }

    /** @return true logo a seguir a levar um golpe (para o motor o mostrar) */
    public boolean acabouDeSerAtingido() {
        return tempoDesdeDano < DURACAO_ATINGIDO;
    }

    /**
     * Inimigos novos que este inimigo chamou desde a última vez que foi perguntado.
     * O {@code GestorWaves} pergunta a cada frame e põe-nos no mundo.
     * Por omissão um inimigo não chama ninguém; os bosses que invocam lacaios redefinem isto.
     *
     * @return os inimigos novos (lista vazia se não há)
     */
    public List<Inimigo> recolherInvocados() {
        return List.of();
    }

    // ---------------------------------------------------------------- alvo

    /** @return true se o alvo está vivo e perto o suficiente para ser atacado */
    protected boolean alvoAoAlcance() {
        return alvoAoAlcance(getAlcanceAtaque());
    }

    /** @return true se o alvo está vivo e a menos de {@code distancia} blocos */
    protected boolean alvoAoAlcance(float distancia) {
        return alvo.estaVivo() && distanciaAoAlvo() <= distancia;
    }

    /** @return distância (em blocos) até ao alvo */
    protected float distanciaAoAlvo() {
        return distanciaA(alvo.getPosition());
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

    // ---------------------------------------------------------------- movimento

    /**
     * Anda em direção a um ponto, à velocidade normal.
     *
     * @param destino para onde quer ir
     * @param tpf     segundos desde o último frame
     * @return true se conseguiu andar
     * @see #andarAte(Vec3, float, float)
     */
    protected boolean andarAte(Vec3 destino, float tpf) {
        return andarAte(destino, tpf, 1f);
    }

    /**
     * Anda em direção a um ponto, em cima do terreno, e fica virado para onde anda.
     * Sobe degraus de 1 bloco; se der com uma parede, tenta deslizar ao longo dela
     * (só em x ou só em z).
     *
     * @param destino         para onde quer ir
     * @param tpf             segundos desde o último frame
     * @param fatorVelocidade quantas vezes a velocidade normal (ex.: 2 numa corrida)
     * @return true se conseguiu andar (false se já lá está ou está encurralado)
     */
    protected boolean andarAte(Vec3 destino, float tpf, float fatorVelocidade) {
        float dx = destino.x - position.x;
        float dz = destino.z - position.z;
        float distancia = (float) Math.sqrt(dx * dx + dz * dz);
        if (distancia < 0.01f) {
            return false;
        }
        direcao = (float) Math.atan2(dx, dz);
        float fatorChao = terreno.getFatorVelocidade(position.x, position.z); // ex.: a areia abranda
        float passo = Math.min(velocidade * fatorVelocidade * fatorChao * tpf, distancia);
        float mx = dx / distancia * passo;
        float mz = dz / distancia * passo;

        return tentarMover(mx, mz) || tentarMover(mx, 0f) || tentarMover(0f, mz);
    }

    /**
     * Afasta-se de um ponto (anda na direção contrária).
     *
     * @param ponto           de onde foge
     * @param tpf             segundos desde o último frame
     * @param fatorVelocidade quantas vezes a velocidade normal
     * @return true se conseguiu andar
     */
    protected boolean afastarDe(Vec3 ponto, float tpf, float fatorVelocidade) {
        float dx = position.x - ponto.x;
        float dz = position.z - ponto.z;
        float distancia = (float) Math.sqrt(dx * dx + dz * dz);
        if (distancia < 0.01f) {
            dx = (float) Math.sin(direcao + Math.PI); // em cima do ponto: recua para trás
            dz = (float) Math.cos(direcao + Math.PI);
            distancia = 1f;
        }
        Vec3 destino = new Vec3(position.x + dx / distancia * DISTANCIA_AFASTAR, position.y,
                position.z + dz / distancia * DISTANCIA_AFASTAR);
        return andarAte(destino, tpf, fatorVelocidade);
    }

    /** Fica virado para um ponto, sem sair do sítio. */
    protected void virarPara(Vec3 ponto) {
        float dx = ponto.x - position.x;
        float dz = ponto.z - position.z;
        if (dx * dx + dz * dz > 0.0001f) {
            direcao = (float) Math.atan2(dx, dz);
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

    // ---------------------------------------------------------------- getters

    /** @return quem este inimigo persegue */
    protected Character getAlvo() {
        return alvo;
    }

    /** @return o chão onde este inimigo anda */
    protected Terreno getTerreno() {
        return terreno;
    }

    /**
     * @return para onde o inimigo está virado: ângulo em radianos à volta do eixo y,
     * 0 a olhar para +z e PI/2 a olhar para +x
     */
    public float getDirecao() {
        return direcao;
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
