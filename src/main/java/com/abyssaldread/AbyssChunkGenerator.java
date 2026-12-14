package com.abyssaldread;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Custom world: a small beach island at spawn, scattered islands, then open black ocean that
 * drops to y=-40, until a mainland coast about 2000 blocks from spawn.
 */
public class AbyssChunkGenerator extends ChunkGenerator {
    public static final Codec<AbyssChunkGenerator> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.getBiomeSource())
    ).apply(inst, AbyssChunkGenerator::new));

    public static final int SEA_LEVEL = 63;
    public static final int MIN_Y = -64;
    public static final int GEN_DEPTH = 384;
    private static final int CELL = 192;
    private static final SimplexNoise NOISE = new SimplexNoise(RandomSource.create(48151623L));

    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState STONE = Blocks.STONE.defaultBlockState();
    private static final BlockState DEEPSLATE = Blocks.DEEPSLATE.defaultBlockState();
    private static final BlockState SAND = Blocks.SAND.defaultBlockState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
    private static final BlockState TUFF = Blocks.TUFF.defaultBlockState();
    private static final BlockState SCULK = Blocks.SCULK.defaultBlockState();
    private static final BlockState DIRT = Blocks.DIRT.defaultBlockState();
    private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
    private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();
    private static final BlockState BONE = Blocks.BONE_BLOCK.defaultBlockState();

    public AbyssChunkGenerator(BiomeSource source) {
        super(source);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    // ---------------------------------------------------------------- height function

    private static double n(double x, double z) {
        return NOISE.getValue(x, z);
    }

    private static long hash(int i, int j) {
        long h = i * 341873128712L ^ j * 132897987541L ^ 0x9E3779B97F4A7C15L;
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return h;
    }

    private static double islandHeight(int x, int z, double cx, double cz, double r, double peak) {
        double dx = x - cx;
        double dz = z - cz;
        double dd = Math.sqrt(dx * dx + dz * dz);
        double rr = r * (1.0D + 0.3D * n(x * 0.015D + cx * 0.37D, z * 0.015D + cz * 0.37D));
        double e = (rr - dd) / rr;
        if (e > 0.0D) {
            return 63.2D + peak * Math.pow(e, 1.3D) + 2.0D * e * n(x * 0.06D, z * 0.06D);
        }
        return 63.2D + (rr - dd) * 0.6D;
    }

    public int heightAt(int x, int z) {
        double d = Math.sqrt((double) x * x + (double) z * z);
        double h = -34.0D + n(x * 0.008D, z * 0.008D) * 5.0D + n(x * 0.04D, z * 0.04D) * 1.5D;
        double t = n(x * 0.004D + 100.0D, z * 0.004D - 50.0D);
        if (t > 0.35D) {
            h -= (t - 0.35D) * 14.0D;
        }
        h = Math.max(-40.0D, Math.min(-20.0D, h));

        h = Math.max(h, islandHeight(x, z, 0.0D, 0.0D, 78.0D, 13.0D));

        int ci = Math.floorDiv(x, CELL);
        int cj = Math.floorDiv(z, CELL);
        for (int i = ci - 1; i <= ci + 1; i++) {
            for (int j = cj - 1; j <= cj + 1; j++) {
                long hs = hash(i, j);
                if ((hs & 127L) >= 44L) {
                    continue;
                }
                double cx = i * CELL + 24 + ((hs >>> 8) & 0xFFL) * (CELL - 48) / 255.0D;
                double cz = j * CELL + 24 + ((hs >>> 16) & 0xFFL) * (CELL - 48) / 255.0D;
                if (cx * cx + cz * cz < 170.0D * 170.0D) {
                    continue;
                }
                double r = 12 + ((hs >>> 24) & 31L);
                double peak = 3 + ((hs >>> 32) & 7L) * 1.5D;
                h = Math.max(h, islandHeight(x, z, cx, cz, r, peak));
            }
        }

        if (d > 1880.0D) {
            double ramp = -40.0D + (d - 1900.0D) * 0.7D;
            double land = 72.0D + n(x * 0.006D, z * 0.006D) * 12.0D + n(x * 0.03D, z * 0.03D) * 4.0D;
            h = Math.max(h, Math.min(ramp, land));
        }
        return Mth_clamp((int) Math.floor(h), -60, 200);
    }

    private static int Mth_clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** First beach column along +X at the edge of the spawn island. */
    public BlockPos findBeachSpawn() {
        int x = 0;
        while (x < 600 && heightAt(x, 0) >= 64) {
            x++;
        }
        int sx = Math.max(0, x - 3);
        return new BlockPos(sx, heightAt(sx, 0) + 1, 0);
    }

    private BlockState topBlock(int h, int wx, int wz) {
        if (h >= SEA_LEVEL) {
            return h <= 65 ? SAND : GRASS;
        }
        if (h > 45) {
            return SAND;
        }
        if (h > 20) {
            return GRAVEL;
        }
        double s = n(wx * 0.05D, wz * 0.05D);
        if (s > 0.55D) {
            return SCULK;
        }
        if (s < -0.2D) {
            return TUFF;
        }
        return DEEPSLATE;
    }

    private BlockState underBlock(int h, BlockState top) {
        if (top == GRASS) {
            return DIRT;
        }
        if (top == SAND) {
            return SAND;
        }
        return top == SCULK ? DEEPSLATE : top;
    }

    // ---------------------------------------------------------------- generation

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState randomState,
                                                        StructureManager structures, ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        int[][] hs = new int[16][16];
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = cp.getMinBlockX() + lx;
                int wz = cp.getMinBlockZ() + lz;
                int h = heightAt(wx, wz);
                hs[lx][lz] = h;
                BlockState top = topBlock(h, wx, wz);
                BlockState under = underBlock(h, top);
                chunk.setBlockState(m.set(lx, MIN_Y, lz), BEDROCK, false);
                for (int y = MIN_Y + 1; y <= h; y++) {
                    BlockState s;
                    if (y == h) {
                        s = top;
                    } else if (y > h - 4) {
                        s = under;
                    } else {
                        s = y < 0 ? DEEPSLATE : STONE;
                    }
                    chunk.setBlockState(m.set(lx, y, lz), s, false);
                }
                for (int y = h + 1; y < SEA_LEVEL; y++) {
                    chunk.setBlockState(m.set(lx, y, lz), WATER, false);
                }
                oceanFloor.update(lx, h, lz, top);
                surface.update(lx, Math.max(h, SEA_LEVEL - 1), lz, h >= SEA_LEVEL ? top : WATER);
            }
        }
        decorate(chunk, cp, hs);
        return CompletableFuture.completedFuture(chunk);
    }

    private static void put(ChunkAccess c, int lx, int y, int lz, BlockState s) {
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || y < MIN_Y || y >= MIN_Y + GEN_DEPTH) {
            return;
        }
        c.setBlockState(new BlockPos(lx, y, lz), s, false);
        c.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG).update(lx, y, lz, s);
        c.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG).update(lx, y, lz, s);
    }

    private void decorate(ChunkAccess c, ChunkPos cp, int[][] hs) {
        RandomSource r = RandomSource.create(cp.x * 4987142L + cp.z * 5947611L + 0xABCDEFL);

        BlockState frond = ModBlocks.ABYSS_FROND.get().defaultBlockState();
        BlockState blood = ModBlocks.BLOODWEED.get().defaultBlockState();
        BlockState anemone = ModBlocks.TUBE_ANEMONE.get().defaultBlockState();
        BlockState seagrass = Blocks.SEAGRASS.defaultBlockState();
        BlockState kelpBody = Blocks.KELP_PLANT.defaultBlockState();
        BlockState kelpTop = Blocks.KELP.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25);

        // sea vegetation
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int h = hs[lx][lz];
                if (h >= SEA_LEVEL - 2) {
                    continue;
                }
                int roll = r.nextInt(1000);
                if (roll < 30 && h < 55) {
                    int top = Math.min(60, h + 4 + r.nextInt(18));
                    for (int y = h + 1; y < top; y++) {
                        put(c, lx, y, lz, kelpBody);
                    }
                    put(c, lx, top, lz, kelpTop);
                } else if (roll < 80) {
                    put(c, lx, h + 1, lz, frond);
                } else if (roll < 105) {
                    put(c, lx, h + 1, lz, blood);
                } else if (roll < 120) {
                    put(c, lx, h + 1, lz, anemone);
                } else if (roll < 170 && h > 15) {
                    put(c, lx, h + 1, lz, seagrass);
                }
            }
        }

        // trees on land
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int a = 0; a < 3; a++) {
            int lx = 3 + r.nextInt(10);
            int lz = 3 + r.nextInt(10);
            int h = hs[lx][lz];
            if (h < 68 || r.nextInt(3) != 0) {
                continue;
            }
            int th = 4 + r.nextInt(3);
            for (int y = 1; y <= th; y++) {
                put(c, lx, h + y, lz, log);
            }
            for (int dy = -2; dy <= 1; dy++) {
                int rr = dy <= -1 ? 2 : 1;
                for (int dx = -rr; dx <= rr; dx++) {
                    for (int dz = -rr; dz <= rr; dz++) {
                        if (Math.abs(dx) == rr && Math.abs(dz) == rr && r.nextBoolean()) {
                            continue;
                        }
                        if (dx == 0 && dz == 0 && dy <= 0) {
                            continue;
                        }
                        put(c, lx + dx, h + th + dy, lz + dz, leaves);
                    }
                }
            }
        }

        // big set pieces (one per chunk at most)
        int roll = r.nextInt(100);
        int floor = hs[8][8];
        if (roll < 3 && floor < 20 && floor > -38) {
            submarine(c, r, hs);
        } else if (roll < 8 && floor < 10) {
            spire(c, r, hs);
        } else if (roll < 10 && floor < 5) {
            ribcage(c, hs);
        }
    }

    private static BlockState hull(RandomSource r) {
        int v = r.nextInt(100);
        if (v < 35) {
            return Blocks.IRON_BLOCK.defaultBlockState();
        }
        if (v < 65) {
            return Blocks.OXIDIZED_COPPER.defaultBlockState();
        }
        if (v < 85) {
            return Blocks.WEATHERED_COPPER.defaultBlockState();
        }
        return Blocks.RAW_IRON_BLOCK.defaultBlockState();
    }

    /** A wrecked submarine, half-buried, hull raked open by three huge claw slashes. */
    private void submarine(ChunkAccess c, RandomSource r, int[][] hs) {
        final int ox = 1;
        final int cz = 8;
        final int len = 14;
        int cy = hs[8][8] + 2;
        BlockState deck = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState glass = Blocks.BLACK_STAINED_GLASS.defaultBlockState();

        for (int i = 0; i < len; i++) {
            int x = ox + i;
            double radius = 3.5D;
            if (i == 0) {
                radius = 1.8D;
            } else if (i == 1) {
                radius = 2.6D;
            } else if (i >= len - 3) {
                radius = 3.5D - (i - (len - 4)) * 0.6D;
            }
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    double dist = Math.sqrt(dy * dy + dz * dz);
                    if (dist > radius) {
                        continue;
                    }
                    int y = cy + dy;
                    int z = cz + dz;
                    if (dist > radius - 1.1D) {
                        int k = 2 * i + 3 * dy;
                        boolean claw = (k == 13 || k == 16 || k == 19) && i >= 2 && i <= 11;
                        BlockState s;
                        if (claw || r.nextInt(16) == 0) {
                            s = WATER;
                        } else if (dy == 0 && Math.abs(dz) >= 3 && i % 3 == 1) {
                            s = r.nextInt(3) == 0 ? WATER : glass;
                        } else {
                            s = hull(r);
                        }
                        put(c, x, y, z, s);
                    } else {
                        put(c, x, y, z, dy == -2 ? deck : WATER);
                    }
                }
            }
        }
        // conning tower
        for (int i = 6; i <= 8; i++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 3; dy <= 5; dy++) {
                    boolean inner = i == 7 && dz == 0 && dy < 5;
                    BlockState s;
                    if (inner) {
                        s = WATER;
                    } else if (dy == 4 && i == 7 && Math.abs(dz) == 1) {
                        s = glass;
                    } else {
                        s = hull(r);
                    }
                    put(c, ox + i, cy + dy, cz + dz, s);
                }
            }
        }
        BlockState bars = Blocks.IRON_BARS.defaultBlockState();
        for (int dy = 6; dy <= 8; dy++) {
            put(c, ox + 7, cy + dy, cz, bars);
        }
        // propeller
        int px = ox + len;
        put(c, px, cy, cz, Blocks.IRON_BLOCK.defaultBlockState());
        put(c, px, cy + 1, cz, bars);
        put(c, px, cy - 1, cz, bars);
        put(c, px, cy, cz + 1, bars);
        put(c, px, cy, cz - 1, bars);
        // eerie light + loot
        put(c, ox + 3, cy - 1, cz + 1, Blocks.SOUL_LANTERN.defaultBlockState());
        put(c, ox + 10, cy - 1, cz - 1, Blocks.SOUL_LANTERN.defaultBlockState());
        int chestX = ox + 6;
        put(c, chestX, cy - 1, cz, Blocks.CHEST.defaultBlockState());
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "minecraft:chest");
        tag.putInt("x", c.getPos().getMinBlockX() + chestX);
        tag.putInt("y", cy - 1);
        tag.putInt("z", c.getPos().getMinBlockZ() + cz);
        tag.putString("LootTable", "minecraft:chests/underwater_ruin_big");
        tag.putLong("LootTableSeed", r.nextLong());
        c.setBlockEntityNbt(tag);
    }

    /** A tapering rock pillar rising out of the black. */
    private void spire(ChunkAccess c, RandomSource r, int[][] hs) {
        int h0 = hs[8][8];
        int top = Math.min(58, h0 + 30 + r.nextInt(30));
        for (int y = h0 - 3; y <= top; y++) {
            double t = Math.max(0, y - h0) / (double) Math.max(1, top - h0);
            int rad = (int) Math.round(4.4D * (1.0D - 0.8D * t));
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (dx * dx + dz * dz <= rad * rad + rad) {
                        put(c, 8 + dx, y, 8 + dz, r.nextInt(6) == 0 ? TUFF : DEEPSLATE);
                    }
                }
            }
        }
    }

    /** Bone arches: the ribcage of something that was bigger than the Leviathan. */
    private void ribcage(ChunkAccess c, int[][] hs) {
        for (int ax = 2; ax <= 14; ax += 3) {
            int base = hs[ax][8];
            for (int deg = 0; deg <= 180; deg += 5) {
                double rad = Math.toRadians(deg);
                int dz = (int) Math.round(Math.cos(rad) * 6.5D);
                int dy = (int) Math.round(Math.sin(rad) * 7.5D);
                put(c, ax, base + dy, 8 + dz, BONE);
            }
        }
        for (int x = 1; x <= 15; x++) {
            put(c, x, hs[x][8] + 7, 8, BONE);
        }
    }

    // ---------------------------------------------------------------- required overrides

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
                             StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState randomState, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return GEN_DEPTH;
    }

    @Override
    public int getSeaLevel() {
        return SEA_LEVEL;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState randomState) {
        int h = heightAt(x, z) + 1;
        if (type == Heightmap.Types.WORLD_SURFACE || type == Heightmap.Types.WORLD_SURFACE_WG
                || type == Heightmap.Types.MOTION_BLOCKING || type == Heightmap.Types.MOTION_BLOCKING_NO_LEAVES) {
            h = Math.max(h, SEA_LEVEL);
        }
        return h;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
        int h = heightAt(x, z);
        BlockState[] column = new BlockState[GEN_DEPTH];
        for (int i = 0; i < GEN_DEPTH; i++) {
            int y = MIN_Y + i;
            column[i] = y <= h ? STONE : (y < SEA_LEVEL ? WATER : Blocks.AIR.defaultBlockState());
        }
        return new NoiseColumn(MIN_Y, column);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {
        info.add("Abyssal Dread floor: " + heightAt(pos.getX(), pos.getZ()));
    }
}
