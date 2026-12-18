package jogo.voxel;

import jogo.gameobject.item.TipoBloco;
import jogo.voxel.blocks.AirBlockType;
import jogo.voxel.blocks.BarricadeBlockType;
import jogo.voxel.blocks.StoneBlockType;
import jogo.voxel.blocks.DirtBlockType;
import jogo.voxel.blocks.GrassBlockType;
import jogo.voxel.blocks.WoodBlockType;
import jogo.voxel.blocks.LeavesBlockType;
import jogo.voxel.blocks.SandBlockType;
import jogo.voxel.blocks.IceBlockType;
import jogo.voxel.blocks.WaterBlockType;

import java.util.ArrayList;
import java.util.List;

public class VoxelPalette {
    private final List<VoxelBlockType> types = new ArrayList<>();

    public byte register(VoxelBlockType type) {
        types.add(type);
        int id = types.size() - 1;
        if (id > 255) throw new IllegalStateException ("Too many voxel block types (>255)");
        return (byte) id;
    }

    public VoxelBlockType get(byte id) {
        int idx = Byte.toUnsignedInt(id);
        if (idx < 0 || idx >= types.size()) return new AirBlockType();
        return types.get(idx);
    }

    public int size() { return types.size(); }

    public static VoxelPalette defaultPalette() {
        VoxelPalette p = new VoxelPalette();
        p.register(new AirBlockType());   // id 0
        p.register(new StoneBlockType());
        p.register(new DirtBlockType());
        p.register(new GrassBlockType());// id 1
        p.register(new WoodBlockType()); // id 4
        p.register(new LeavesBlockType());
        p.register(new SandBlockType());
        p.register(new IceBlockType());
        p.register(new WaterBlockType());
        p.register(new BarricadeBlockType());
        return p;
    }

    /**
     * O bloco que corresponde a um tipo de bloco da camada de jogo (para o colocar no mundo).
     *
     * @param tipo o tipo de bloco
     * @return o id na paleta
     * @throws IllegalArgumentException se nenhum bloco registado corresponder ao tipo
     */
    public byte idDe(TipoBloco tipo) {
        for (int id = 0; id < types.size(); id++) {
            if (types.get(id).getTipoBloco() == tipo) {
                return (byte) id;
            }
        }
        throw new IllegalArgumentException("Nenhum bloco corresponde a " + tipo);
    }

    public static final byte AIR_ID = 0;
    public static final byte STONE_ID = 1;
    public static final byte DIRT_ID = 2;
    public static final byte GRASS_ID = 3;
    public static final byte WOOD_ID = 4;
    public static final byte LEAVES_ID = 5;
    public static final byte SAND_ID = 6;
    public static final byte ICE_ID = 7;
    public static final byte WATER_ID = 8;
    public static final byte BARRICADE_ID = 9;

}
