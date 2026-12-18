package jogo.voxel;

import jogo.gameobject.Terreno;

import java.util.function.Supplier;

/**
 * Implementa o {@link Terreno} da camada de jogo com o mundo de voxels.
 * <p>
 * Recebe o mundo através de um {@link Supplier} porque o {@link VoxelWorld} só é
 * criado quando o {@code WorldAppState} inicializa, depois de este objeto existir.
 * Antes disso não há terreno nenhum (nada está dentro dos limites).
 */
public class TerrenoVoxel implements Terreno {

    /** Um bloco a menos desta distância (em blocos) do centro do corpo conta como "a tocar". */
    private static final float ALCANCE_TOQUE = 0.9f;

    private final Supplier<VoxelWorld> mundo;

    /** @param mundo dá o mundo de voxels atual (pode dar null antes de ele existir) */
    public TerrenoVoxel(Supplier<VoxelWorld> mundo) {
        this.mundo = mundo;
    }

    /** O topo de um bloco em y fica em y + 1. Numa coluna sem chão devolve 0. */
    @Override
    public float getAlturaChao(float x, float z) {
        int topo = topoSolido(x, z);
        return topo < 0 ? 0f : topo + 1f;
    }

    /** Só há terreno onde a coluna tem pelo menos um bloco de chão. */
    @Override
    public boolean dentroDosLimites(float x, float z) {
        return topoSolido(x, z) >= 0;
    }

    /** O mais lento entre o bloco onde pisa (ex.: areia) e o bloco onde tem os pés (ex.: água). */
    @Override
    public float getFatorVelocidade(float x, float z) {
        VoxelWorld vw = mundo.get();
        int topo = topoSolido(x, z);
        if (vw == null || topo < 0) {
            return 1f;
        }
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        return Math.min(fator(vw, bx, topo, bz), fator(vw, bx, topo + 1, bz));
    }

    /**
     * O maior dano dos blocos encostados ao corpo: os da coluna onde está e os das
     * colunas ao lado, desde o chão onde pisa até à altura da cabeça.
     */
    @Override
    public float getDanoPorSegundo(float x, float z) {
        VoxelWorld vw = mundo.get();
        int topo = topoSolido(x, z);
        if (vw == null || topo < 0) {
            return 0f;
        }
        float dano = 0f;
        for (int bx = (int) Math.floor(x - ALCANCE_TOQUE); bx <= (int) Math.floor(x + ALCANCE_TOQUE); bx++) {
            for (int bz = (int) Math.floor(z - ALCANCE_TOQUE); bz <= (int) Math.floor(z + ALCANCE_TOQUE); bz++) {
                for (int y = topo; y <= topo + 2; y++) {
                    dano = Math.max(dano, vw.getPalette().get(vw.getBlock(bx, y, bz)).getDanoPorSegundo());
                }
            }
        }
        return dano;
    }

    private static float fator(VoxelWorld vw, int x, int y, int z) {
        return vw.getPalette().get(vw.getBlock(x, y, z)).getFatorVelocidade();
    }

    private int topoSolido(float x, float z) {
        VoxelWorld vw = mundo.get();
        if (vw == null) {
            return -1;
        }
        // ignora as folhas: os inimigos andam por baixo das copas, os troncos é que são parede
        return vw.getTopGroundY((int) Math.floor(x), (int) Math.floor(z));
    }
}
