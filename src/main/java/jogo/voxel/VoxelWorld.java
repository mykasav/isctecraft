package jogo.voxel;

import com.jme3.asset.AssetManager;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.texture.Texture2D;
import jogo.util.ProcTextures;
import java.util.ArrayList;
import java.util.List;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class VoxelWorld {
    private final AssetManager assetManager;
    private final int sizeX, sizeY, sizeZ;
    private final VoxelPalette palette;

    private final Node node = new Node("VoxelWorld");
    private final Map<Byte, Geometry> geoms = new HashMap<>();
    private final Map<Byte, Material> materials = new HashMap<>();

    private boolean lit = true;       // Shading: On by default
    private boolean wireframe = false; // Wireframe: Off by default
    private boolean culling = true;   // Culling: On by default
    private int groundHeight = 8; // baseline Y level

    private final Map<Long, Integer> waterDistances = new HashMap<>();
    private static final int MAX_WATER_SPREAD = 5;
    private int waterDirection = 0;

    // Geração do terreno
    /** Lado (em blocos) da zona quadrada de terreno gerada no centro do mundo. */
    public static final int TAMANHO_TERRENO = 128;
    /** Quantos blocos de terra ficam entre a relva e a pedra. */
    public static final int CAMADAS_TERRA = 3;
    /** Blocos livres de copas entre o spawn e a árvore mais próxima. */
    public static final int ZONA_LIVRE_SPAWN = 3;

    // Geração v2 (ver docs/GERACAO.md)
    /** Até esta altura (y) as depressões do terreno enchem-se de água: são os lagos. */
    public static final int NIVEL_AGUA = GeradorTerreno.ALTURA_BASE - 2;
    /** As colunas até este número de blocos acima da água, perto de um lago, têm areia no topo: são as praias. */
    public static final int ALTURA_PRAIA = 1;
    /** Até que distância (em blocos) de um lago chega a praia. */
    public static final int LARGURA_PRAIA = 3;
    /** As colunas a partir desta altura ficam com a pedra à mostra: são os picos. */
    public static final int ALTURA_PICOS = GeradorTerreno.ALTURA_BASE + GeradorTerreno.AMPLITUDE - 2;
    /** A partir deste frio (0 a 1) a água à superfície dos lagos gela. */
    public static final double LIMIAR_GELO = 0.62;
    /** Raio da clareira seca à volta do spawn, onde fica o acampamento. */
    public static final int RAIO_ACAMPAMENTO = 6;
    /** Largura da borda da zona sem lagos (a água escorria para fora do terreno). */
    public static final int BORDA_SECA = 2;
    /** Colunas sorteadas de cada vez para a relva crescer ou morrer ({@link #atualizarRelva}). */
    public static final int AMOSTRAS_RELVA = 64;
    private long seed = 12345L;

    // Chunked world data
    private final int chunkSize = Chunk.SIZE;
    private final int chunkCountX, chunkCountY, chunkCountZ;
    private final Chunk[][][] chunks;

    public VoxelWorld(AssetManager assetManager, int sizeX, int sizeY, int sizeZ) {
        this.assetManager = assetManager;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.palette = VoxelPalette.defaultPalette();
        // Remove old vox array
        // this.vox = new byte[sizeX][sizeY][sizeZ];
        this.chunkCountX = (int)Math.ceil(sizeX / (float)chunkSize);
        this.chunkCountY = (int)Math.ceil(sizeY / (float)chunkSize);
        this.chunkCountZ = (int)Math.ceil(sizeZ / (float)chunkSize);
        this.chunks = new Chunk[chunkCountX][chunkCountY][chunkCountZ];
        for (int cx = 0; cx < chunkCountX; cx++)
            for (int cy = 0; cy < chunkCountY; cy++)
                for (int cz = 0; cz < chunkCountZ; cz++)
                    chunks[cx][cy][cz] = new Chunk(cx, cy, cz);
        initMaterials();
    }

    private long getWaterKey(int x, int y, int z) {
        return (((long) x) << 40)
                | (((long) y) << 20)
                | (long) z;
    }

    public void updateWaterPhysics() {
        List<int[]> waterBlocks = new ArrayList<>();

        // só se procura água na zona do terreno (mais a distância que a água consegue escorrer):
        // percorrer o mundo todo (320x32x320) a cada 0,35 s fazia o jogo engasgar
        int margem = MAX_WATER_SPREAD + 1;
        int x0 = Math.max(0, inicioZona(sizeX) - margem), x1 = Math.min(sizeX, inicioZona(sizeX) + TAMANHO_TERRENO + margem);
        int z0 = Math.max(0, inicioZona(sizeZ) - margem), z1 = Math.min(sizeZ, inicioZona(sizeZ) + TAMANHO_TERRENO + margem);
        for (int x = x0; x < x1; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = z0; z < z1; z++) {
                    if (getBlock(x, y, z) == VoxelPalette.WATER_ID) {
                        waterBlocks.add(new int[]{x, y, z});
                    }
                }
            }
        }

        int[][] directions = {
                {1, 0},
                {0, 1},
                {-1, 0},
                {0, -1}
        };

        for (int[] position : waterBlocks) {
            int x = position[0];
            int y = position[1];
            int z = position[2];

            if (getBlock(x, y, z) != VoxelPalette.WATER_ID) {
                continue;
            }

            long key = getWaterKey(x, y, z);
            int distance = waterDistances.getOrDefault(key, 0);

            // Prioridade 1: descer.
            if (y > 0 && getBlock(x, y - 1, z) == VoxelPalette.AIR_ID) {
                setBlock(x, y - 1, z, VoxelPalette.WATER_ID);
                waterDistances.put(getWaterKey(x, y - 1, z), distance);
                continue;
            }

            // Limite da propagação horizontal.
            if (distance >= MAX_WATER_SPREAD) {
                continue;
            }

            // Prioridade 2: propagar horizontalmente.
            for (int i = 0; i < 4; i++) {
                int directionIndex = (waterDirection + i) % 4;

                int nx = x + directions[directionIndex][0];
                int nz = z + directions[directionIndex][1];

                if (nx < 0 || nx >= sizeX || nz < 0 || nz >= sizeZ) {
                    continue;
                }

                if (getBlock(nx, y, nz) == VoxelPalette.AIR_ID) {
                    setBlock(nx, y, nz, VoxelPalette.WATER_ID);
                    waterDistances.put(getWaterKey(nx, y, nz), distance + 1);
                    break;
                }
            }
        }

        waterDirection = (waterDirection + 1) % 4;
    }

    // Helper to get chunk and local coordinates
    private Chunk getChunk(int x, int y, int z) {
        int cx = x / chunkSize;
        int cy = y / chunkSize;
        int cz = z / chunkSize;
        if (cx < 0 || cy < 0 || cz < 0 || cx >= chunkCountX || cy >= chunkCountY || cz >= chunkCountZ) return null;
        return chunks[cx][cy][cz];
    }
    private int lx(int x) { return x % chunkSize; }
    private int ly(int y) { return y % chunkSize; }
    private int lz(int z) { return z % chunkSize; }

    // Block access
    public byte getBlock(int x, int y, int z) {
        // fora do mundo é ar (com coordenadas negativas a divisão inteira dava o chunk 0 e um índice -1)
        if (!inBounds(x, y, z)) return VoxelPalette.AIR_ID;
        Chunk c = getChunk(x, y, z);
        if (c == null) return VoxelPalette.AIR_ID;
        return c.get(lx(x), ly(y), lz(z));
    }
    public void setBlock(int x, int y, int z, byte id) {
        if (!inBounds(x, y, z)) return;
        Chunk c = getChunk(x, y, z);
        if (c != null) {
            c.set(lx(x), ly(y), lz(z), id);
            c.markDirty();
            // If on chunk edge, mark neighbor dirty
            if (lx(x) == 0) markNeighborChunkDirty(x-1, y, z);
            if (lx(x) == chunkSize-1) markNeighborChunkDirty(x+1, y, z);
            if (ly(y) == 0) markNeighborChunkDirty(x, y-1, z);
            if (ly(y) == chunkSize-1) markNeighborChunkDirty(x, y+1, z);
            if (lz(z) == 0) markNeighborChunkDirty(x, y, z-1);
            if (lz(z) == chunkSize-1) markNeighborChunkDirty(x, y, z+1);
        }
    }

    private void markNeighborChunkDirty(int x, int y, int z) {
        Chunk n = getChunk(x, y, z);
        if (n != null) n.markDirty();
    }

    public boolean breakAt(int x, int y, int z) {
        if (!inBounds(x,y,z)) return false;
        setBlock(x, y, z, VoxelPalette.AIR_ID);
        return true;
    }

    public Node getNode() { return node; }

    /**
     * Gera o mundo a partir da seed (geração v2). Só se gera uma zona de
     * {@link #TAMANHO_TERRENO} x {@link #TAMANHO_TERRENO} no centro do mundo.
     * <ol>
     *   <li>Relevo: heightmap do {@link GeradorTerreno}, em camadas (bloco do topo,
     *       {@link #CAMADAS_TERRA} de terra e pedra até ao fundo).</li>
     *   <li>O bloco do topo depende da altura: areia nas praias e no fundo dos lagos,
     *       pedra nos picos, relva no resto.</li>
     *   <li>Lagos: as colunas abaixo de {@link #NIVEL_AGUA} enchem-se de água; nas zonas
     *       frias a camada de cima gela.</li>
     *   <li>Árvores ({@link GeradorArvores}) com mais ou menos densidade conforme a zona.</li>
     * </ol>
     * À volta do spawn e na borda da zona o chão nunca fica abaixo da água.
     */
    public void generateLayers() {
        GeradorTerreno gerador = new GeradorTerreno(seed, sizeX, sizeZ);

        int inicioX = inicioZona(sizeX);
        int inicioZ = inicioZona(sizeZ);
        for (int x = inicioX; x < inicioX + TAMANHO_TERRENO; x++) {
            for (int z = inicioZ; z < inicioZ + TAMANHO_TERRENO; z++) {
                int topo = alturaDaColuna(gerador, x, z);
                byte superficie = blocoDaSuperficie(gerador, x, z, topo);
                for (int y = 0; y <= topo; y++) {
                    if (y == topo) {
                        setBlock(x, y, z, superficie);
                    } else if (y >= topo - CAMADAS_TERRA) {
                        setBlock(x, y, z, VoxelPalette.DIRT_ID);
                    } else {
                        setBlock(x, y, z, VoxelPalette.STONE_ID);
                    }
                }
                encherLago(gerador, x, z, topo);
            }
        }

        plantarArvores(gerador, inicioX, inicioZ);
    }

    /** Primeira coordenada da zona de terreno num eixo com {@code tamanhoMundo} blocos. */
    private static int inicioZona(int tamanhoMundo) {
        return tamanhoMundo / 2 - TAMANHO_TERRENO / 2;
    }

    /**
     * Altura do topo da coluna: a do relevo, mas nunca dentro de água perto do spawn
     * (acampamento seco) nem na borda da zona (a água não pode ter ar ao lado).
     */
    private int alturaDaColuna(GeradorTerreno gerador, int x, int z) {
        int topo = Math.min(gerador.alturaEm(x, z), sizeY - 1);
        int dx = x - sizeX / 2;
        int dz = z - sizeZ / 2;
        if (dx * dx + dz * dz <= RAIO_ACAMPAMENTO * RAIO_ACAMPAMENTO) {
            topo = Math.max(topo, NIVEL_AGUA + ALTURA_PRAIA + 1);
        }
        int inicioX = inicioZona(sizeX);
        int inicioZ = inicioZona(sizeZ);
        boolean naBorda = x < inicioX + BORDA_SECA || x >= inicioX + TAMANHO_TERRENO - BORDA_SECA
                || z < inicioZ + BORDA_SECA || z >= inicioZ + TAMANHO_TERRENO - BORDA_SECA;
        if (naBorda) {
            topo = Math.max(topo, NIVEL_AGUA + 1);
        }
        return topo;
    }

    /** Areia no fundo dos lagos e nas praias, pedra nos picos, relva no resto. */
    private byte blocoDaSuperficie(GeradorTerreno gerador, int x, int z, int topo) {
        if (topo < NIVEL_AGUA || (topo <= NIVEL_AGUA + ALTURA_PRAIA && pertoDeUmLago(gerador, x, z))) {
            return VoxelPalette.SAND_ID;
        }
        if (topo >= ALTURA_PICOS) {
            return VoxelPalette.STONE_ID;
        }
        return VoxelPalette.GRASS_ID;
    }

    /** @return true se alguma coluna a menos de {@link #LARGURA_PRAIA} blocos fica debaixo de água */
    private boolean pertoDeUmLago(GeradorTerreno gerador, int x, int z) {
        for (int dx = -LARGURA_PRAIA; dx <= LARGURA_PRAIA; dx++) {
            for (int dz = -LARGURA_PRAIA; dz <= LARGURA_PRAIA; dz++) {
                if (alturaDaColuna(gerador, x + dx, z + dz) < NIVEL_AGUA) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Enche de água a coluna, do topo até {@link #NIVEL_AGUA}. Como todas as colunas
     * abaixo desse nível ficam cheias, a água de um lago só tem água ou chão à volta
     * e não escorre. Nas zonas frias o bloco de cima é gelo.
     */
    private void encherLago(GeradorTerreno gerador, int x, int z, int topo) {
        for (int y = topo + 1; y <= NIVEL_AGUA; y++) {
            setBlock(x, y, z, VoxelPalette.WATER_ID);
        }
        if (topo < NIVEL_AGUA && gerador.frioEm(x, z) >= LIMIAR_GELO) {
            setBlock(x, NIVEL_AGUA, z, VoxelPalette.ICE_ID);
        }
    }

    /**
     * Planta as árvores por cima do relevo já gerado. As posições vêm do {@link GeradorArvores}
     * (mesma seed = mesmas árvores); aqui só se transformam em blocos.
     * Não se plantam árvores perto do spawn, para o jogador não nascer em cima de uma copa.
     */
    private void plantarArvores(GeradorTerreno relevo, int inicioX, int inicioZ) {
        GeradorArvores gerador = new GeradorArvores(seed);
        int spawnX = sizeX / 2;
        int spawnZ = sizeZ / 2;
        int distanciaMinima = GeradorArvores.RAIO_COPA + ZONA_LIVRE_SPAWN;

        // v2: a densidade da floresta muda de zona para zona (clareiras e matas cerradas)
        GeradorArvores.ProbabilidadeArvore probabilidade =
                (x, z) -> GeradorArvores.probabilidadeParaDensidade(relevo.densidadeFlorestaEm(x, z));
        for (GeradorArvores.Arvore arvore : gerador.arvoresNaZona(inicioX, inicioZ, TAMANHO_TERRENO, probabilidade)) {
            if (Math.abs(arvore.x() - spawnX) <= distanciaMinima && Math.abs(arvore.z() - spawnZ) <= distanciaMinima) {
                continue;
            }
            int chao = alturaDaColuna(relevo, arvore.x(), arvore.z());
            // a copa sobe 2 blocos acima do tronco; tem de caber no mundo
            if (chao + arvore.alturaTronco() + 2 >= sizeY) continue;
            if (getBlock(arvore.x(), chao, arvore.z()) != VoxelPalette.GRASS_ID) continue;
            construirArvore(arvore.x(), chao + 1, arvore.z(), arvore.alturaTronco());
        }
    }

    /**
     * Constrói uma árvore com o tronco a começar em (x, base, z).
     * A copa tem duas camadas largas (5×5 sem os cantos) à volta do topo do tronco,
     * uma camada 3×3 por cima e uma cruz no topo.
     */
    private void construirArvore(int x, int base, int z, int alturaTronco) {
        int topoTronco = base + alturaTronco - 1;
        int r = GeradorArvores.RAIO_COPA;

        camadaDeFolhas(x, topoTronco - 1, z, r, true);
        camadaDeFolhas(x, topoTronco, z, r, true);
        camadaDeFolhas(x, topoTronco + 1, z, r - 1, false);
        camadaDeFolhas(x, topoTronco + 2, z, r - 1, true);

        // o tronco por último, para substituir as folhas que ficaram no seu lugar
        for (int y = base; y <= topoTronco; y++) {
            setBlock(x, y, z, VoxelPalette.WOOD_ID);
        }
    }

    /** Um quadrado de folhas de raio {@code raio} à volta de (x, z), só onde houver ar. */
    private void camadaDeFolhas(int x, int y, int z, int raio, boolean semCantos) {
        for (int dx = -raio; dx <= raio; dx++) {
            for (int dz = -raio; dz <= raio; dz++) {
                boolean canto = Math.abs(dx) == raio && Math.abs(dz) == raio;
                if (semCantos && canto) continue;
                if (getBlock(x + dx, y, z + dz) == VoxelPalette.AIR_ID) {
                    setBlock(x + dx, y, z + dz, VoxelPalette.LEAVES_ID);
                }
            }
        }
    }

    /** @return a seed usada para gerar o terreno */
    public long getSeed() { return seed; }

    /** Muda a seed. Só tem efeito se for chamado antes de {@link #generateLayers()}. */
    public void setSeed(long seed) { this.seed = seed; }

    public int getTopSolidY(int x, int z) {
        if (x < 0 || z < 0 || x >= sizeX || z >= sizeZ) return -1;
        for (int y = sizeY - 1; y >= 0; y--) {
            if (palette.get(getBlock(x, y, z)).isSolid()) return y;
        }
        return -1;
    }

    /**
     * Como {@link #getTopSolidY}, mas ignora os blocos que não servem de chão
     * ({@link VoxelBlockType#isGround()}), como as folhas das árvores.
     *
     * @return y do bloco de chão mais alto da coluna, ou -1 se não houver
     */
    public int getTopGroundY(int x, int z) {
        if (x < 0 || z < 0 || x >= sizeX || z >= sizeZ) return -1;
        for (int y = sizeY - 1; y >= 0; y--) {
            if (palette.get(getBlock(x, y, z)).isGround()) return y;
        }
        return -1;
    }

    public Vector3f getRecommendedSpawn() {
        int cx = sizeX / 2;
        int cz = sizeZ / 2;
        int ty = getTopSolidY(cx, cz);
        if (ty < 0) ty = groundHeight;
        return new Vector3f(cx + 0.5f, ty + 3.0f, cz + 0.5f);
    }

    private void initMaterials() {
        // Single material for STONE blocks
        Texture2D tex = ProcTextures.checker(128, 4, ColorRGBA.Gray, ColorRGBA.DarkGray);
        materials.put(VoxelPalette.STONE_ID, makeLitTex(tex, 0.08f, 16f));
    }

    private Material makeLitTex(Texture2D tex, float spec, float shininess) {
        Material m = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        m.setTexture("DiffuseMap", tex);
        m.setBoolean("UseMaterialColors", true);
        m.setColor("Diffuse", ColorRGBA.White);
        m.setColor("Specular", ColorRGBA.White.mult(spec));
        m.setFloat("Shininess", shininess);
        applyRenderFlags(m);
        return m;
    }

    private void applyRenderFlags(Material m) {
        m.getAdditionalRenderState().setFaceCullMode(culling ? RenderState.FaceCullMode.Back : RenderState.FaceCullMode.Off);
        m.getAdditionalRenderState().setWireframe(wireframe);
    }

    public void buildMeshes() {
        node.detachAllChildren();
        for (int cx = 0; cx < chunkCountX; cx++) {
            for (int cy = 0; cy < chunkCountY; cy++) {
                for (int cz = 0; cz < chunkCountZ; cz++) {
                    Chunk chunk = chunks[cx][cy][cz];
                    chunk.buildMesh(assetManager, palette, this);
                    node.attachChild(chunk.getNode());
                }
            }
        }
    }

    public void buildPhysics(PhysicsSpace space) {
        // Build per-chunk static rigid bodies instead of a single world body
        if (space == null) return;
        for (int cx = 0; cx < chunkCountX; cx++) {
            for (int cy = 0; cy < chunkCountY; cy++) {
                for (int cz = 0; cz < chunkCountZ; cz++) {
                    Chunk chunk = chunks[cx][cy][cz];
                    chunk.updatePhysics(space);
                }
            }
        }
    }

    public Optional<Vector3i> pickFirstSolid(Camera cam, float maxDistance) {
        // DDA grid traversal
        Vector3f origin = cam.getLocation();
        Vector3f dir = cam.getDirection().normalize();

        // start cell
        int x = (int) Math.floor(origin.x);
        int y = (int) Math.floor(origin.y);
        int z = (int) Math.floor(origin.z);

        float tMaxX, tMaxY, tMaxZ;
        float tDeltaX, tDeltaY, tDeltaZ;
        int stepX = dir.x > 0 ? 1 : -1;
        int stepY = dir.y > 0 ? 1 : -1;
        int stepZ = dir.z > 0 ? 1 : -1;

        float nextVoxelBoundaryX = x + (stepX > 0 ? 1 : 0);
        float nextVoxelBoundaryY = y + (stepY > 0 ? 1 : 0);
        float nextVoxelBoundaryZ = z + (stepZ > 0 ? 1 : 0);

        tMaxX = (dir.x != 0) ? (nextVoxelBoundaryX - origin.x) / dir.x : Float.POSITIVE_INFINITY;
        tMaxY = (dir.y != 0) ? (nextVoxelBoundaryY - origin.y) / dir.y : Float.POSITIVE_INFINITY;
        tMaxZ = (dir.z != 0) ? (nextVoxelBoundaryZ - origin.z) / dir.z : Float.POSITIVE_INFINITY;

        tDeltaX = (dir.x != 0) ? stepX / dir.x : Float.POSITIVE_INFINITY;
        tDeltaY = (dir.y != 0) ? stepY / dir.y : Float.POSITIVE_INFINITY;
        tDeltaZ = (dir.z != 0) ? stepZ / dir.z : Float.POSITIVE_INFINITY;

        float t = 0f;
        if (inBounds(x,y,z) && isSolid(x,y,z)) return Optional.of(new Vector3i(x,y,z));

        while (t <= maxDistance) {
            if (tMaxX < tMaxY) {
                if (tMaxX < tMaxZ) { x += stepX; t = tMaxX; tMaxX += tDeltaX; }
                else { z += stepZ; t = tMaxZ; tMaxZ += tDeltaZ; }
            } else {
                if (tMaxY < tMaxZ) { y += stepY; t = tMaxY; tMaxY += tDeltaY; }
                else { z += stepZ; t = tMaxZ; tMaxZ += tDeltaZ; }
            }
            if (!inBounds(x,y,z)) { if (t > maxDistance) break; continue; }
            if (isSolid(x,y,z)) return Optional.of(new Vector3i(x,y,z));
        }
        return Optional.empty();
    }

    /**
     * Onde se coloca um bloco: a célula vazia (ar ou água) imediatamente antes do primeiro
     * bloco sólido na direção para onde a câmara olha, ou seja, encostada à face apontada.
     *
     * @param cam         câmara do jogador
     * @param maxDistance alcance, em blocos
     * @return a célula onde o bloco ficaria, ou vazio se não se aponta para nenhum bloco ao alcance
     */
    public Optional<Vector3i> pickPlaceCell(Camera cam, float maxDistance) {
        Vector3f origin = cam.getLocation();
        Vector3f dir = cam.getDirection().normalize();
        int x = (int) Math.floor(origin.x);
        int y = (int) Math.floor(origin.y);
        int z = (int) Math.floor(origin.z);
        int stepX = dir.x > 0 ? 1 : -1;
        int stepY = dir.y > 0 ? 1 : -1;
        int stepZ = dir.z > 0 ? 1 : -1;
        float tMaxX = (dir.x != 0) ? (x + (stepX > 0 ? 1 : 0) - origin.x) / dir.x : Float.POSITIVE_INFINITY;
        float tMaxY = (dir.y != 0) ? (y + (stepY > 0 ? 1 : 0) - origin.y) / dir.y : Float.POSITIVE_INFINITY;
        float tMaxZ = (dir.z != 0) ? (z + (stepZ > 0 ? 1 : 0) - origin.z) / dir.z : Float.POSITIVE_INFINITY;
        float tDeltaX = (dir.x != 0) ? stepX / dir.x : Float.POSITIVE_INFINITY;
        float tDeltaY = (dir.y != 0) ? stepY / dir.y : Float.POSITIVE_INFINITY;
        float tDeltaZ = (dir.z != 0) ? stepZ / dir.z : Float.POSITIVE_INFINITY;
        if (isSolid(x, y, z)) {
            return Optional.empty(); // a câmara está dentro de um bloco
        }
        int antesX = x, antesY = y, antesZ = z;
        float t = 0f;
        while (t <= maxDistance) {
            antesX = x;
            antesY = y;
            antesZ = z;
            if (tMaxX < tMaxY && tMaxX < tMaxZ) { x += stepX; t = tMaxX; tMaxX += tDeltaX; }
            else if (tMaxY < tMaxZ) { y += stepY; t = tMaxY; tMaxY += tDeltaY; }
            else { z += stepZ; t = tMaxZ; tMaxZ += tDeltaZ; }
            if (t > maxDistance) break;
            if (isSolid(x, y, z)) {
                return inBounds(antesX, antesY, antesZ)
                        ? Optional.of(new Vector3i(antesX, antesY, antesZ)) : Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * Relva e terra mudam com o tempo: a terra à superfície (com ar por cima) ganha relva
     * e a relva tapada por um bloco morre e passa a terra. Em cada chamada só se olha
     * para {@link #AMOSTRAS_RELVA} colunas ao acaso da zona do terreno.
     *
     * @param random gerador para escolher as colunas
     */
    public void atualizarRelva(Random random) {
        int x0 = inicioZona(sizeX), z0 = inicioZona(sizeZ);
        for (int i = 0; i < AMOSTRAS_RELVA; i++) {
            int x = x0 + random.nextInt(TAMANHO_TERRENO);
            int z = z0 + random.nextInt(TAMANHO_TERRENO);
            for (int y = sizeY - 2; y >= 0; y--) {
                byte bloco = getBlock(x, y, z);
                if (bloco != VoxelPalette.GRASS_ID && bloco != VoxelPalette.DIRT_ID) {
                    continue;
                }
                byte acima = getBlock(x, y + 1, z);
                if (bloco == VoxelPalette.DIRT_ID && acima == VoxelPalette.AIR_ID) {
                    setBlock(x, y, z, VoxelPalette.GRASS_ID);
                } else if (bloco == VoxelPalette.GRASS_ID && palette.get(acima).isSolid()
                        && acima != VoxelPalette.LEAVES_ID) {
                    setBlock(x, y, z, VoxelPalette.DIRT_ID);
                }
                break; // só conta a relva/terra mais alta da coluna
            }
        }
    }

    public boolean isSolid(int x, int y, int z) {
        if (!inBounds(x,y,z)) return false;
        return palette.get(getBlock(x, y, z)).isSolid();
    }

    private boolean inBounds(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < sizeX && y < sizeY && z < sizeZ;
    }

    public void setLit(boolean lit) {
        if (this.lit == lit) return;
        this.lit = lit;
        for (var e : geoms.entrySet()) {
            Geometry g = e.getValue();
            var oldMat = g.getMaterial();
            com.jme3.texture.Texture tex = oldMat.getTextureParam("DiffuseMap") != null
                    ? oldMat.getTextureParam("DiffuseMap").getTextureValue()
                    : (oldMat.getTextureParam("ColorMap") != null ? oldMat.getTextureParam("ColorMap").getTextureValue() : null);
            Material newMat;
            if (this.lit) {
                newMat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
                if (tex != null) newMat.setTexture("DiffuseMap", tex);
                newMat.setBoolean("UseMaterialColors", true);
                newMat.setColor("Diffuse", ColorRGBA.White);
                newMat.setColor("Specular", ColorRGBA.White.mult(0.08f));
                newMat.setFloat("Shininess", 16f);
            } else {
                newMat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
                if (tex != null) newMat.setTexture("ColorMap", tex);
            }
            applyRenderFlags(newMat);
            g.setMaterial(newMat);
        }
    }

    public void setWireframe(boolean wireframe) {
        if (this.wireframe == wireframe) return;
        this.wireframe = wireframe;

        for (Geometry g : geoms.values()) applyRenderFlags(g.getMaterial());
    }

    public void setCulling(boolean culling) {
        if (this.culling == culling) return;
        this.culling = culling;
        for (Geometry g : geoms.values()) applyRenderFlags(g.getMaterial());
    }

    public boolean isLit() { return lit; }
    public boolean isWireframe() { return wireframe; }
    public boolean isCulling() { return culling; }

    public void toggleRenderDebug() {
        System.out.println("Toggled render debug");
        setLit(!isLit());
        setWireframe(!isWireframe());
        setCulling(!isCulling());
    }

    public int getGroundHeight() { return groundHeight; }

    public VoxelPalette getPalette() {
        return palette;
    }

    /**
     * Rebuilds meshes only for dirty chunks. Call this once per frame in your update loop.
     */
    public void rebuildDirtyChunks(PhysicsSpace physicsSpace) {
        int rebuilt = 0;
        for (int cx = 0; cx < chunkCountX; cx++) {
            for (int cy = 0; cy < chunkCountY; cy++) {
                for (int cz = 0; cz < chunkCountZ; cz++) {
                    Chunk chunk = chunks[cx][cy][cz];
                    if (chunk.isDirty()) {
                        System.out.println("Rebuilding chunk: " + cx + "," + cy + "," + cz);
                        chunk.buildMesh(assetManager, palette, this);
                        chunk.updatePhysics(physicsSpace);
                        chunk.clearDirty();
                        rebuilt++;
                    }
                }
            }
        }
        if (rebuilt > 0) System.out.println("Chunks rebuilt this frame: " + rebuilt);
        if (rebuilt > 0 && physicsSpace != null) {
            physicsSpace.update(0); // Force physics space to process changes
            System.out.println("Physics space forced update after chunk physics changes.");
        }
    }

    /**
     * Clears the dirty flag on all chunks. Call after initial buildMeshes().
     */
    public void clearAllDirtyFlags() {
        for (int cx = 0; cx < chunkCountX; cx++)
            for (int cy = 0; cy < chunkCountY; cy++)
                for (int cz = 0; cz < chunkCountZ; cz++)
                    chunks[cx][cy][cz].clearDirty();
    }

    // simple int3
    public static class Vector3i {
        public final int x, y, z;
        public Vector3i(int x, int y, int z) { this.x=x; this.y=y; this.z=z; }

        public Vector3i(Vector3f vec3f) {
            this.x = (int) vec3f.x;
            this.y = (int) vec3f.y;
            this.z = (int) vec3f.z;
        }
    }

    public void updateSandPhysics() {
        // a areia só existe na zona do terreno (ver updateWaterPhysics)
        int x0 = inicioZona(sizeX), z0 = inicioZona(sizeZ);
        for (int x = x0; x < x0 + TAMANHO_TERRENO; x++) {
            for (int z = z0; z < z0 + TAMANHO_TERRENO; z++) {
                for (int y = 1; y < sizeY; y++) {
                    if (getBlock(x, y, z) == VoxelPalette.SAND_ID) {
                        if (getBlock(x, y - 1, z) == VoxelPalette.AIR_ID) {
                            setBlock(x, y, z, VoxelPalette.AIR_ID);
                            setBlock(x, y - 1, z, VoxelPalette.SAND_ID);
                        }
                    }
                }
            }
        }
    }
}
