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

    private int topoSolido(float x, float z) {
        VoxelWorld vw = mundo.get();
        if (vw == null) {
            return -1;
        }
        // ignora as folhas: os inimigos andam por baixo das copas, os troncos é que são parede
        return vw.getTopGroundY((int) Math.floor(x), (int) Math.floor(z));
    }
}
